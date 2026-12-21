#include <jni.h>
#include <dlfcn.h>
#include <stdio.h>
#include <stdarg.h>
#include <string.h>
#include <android/log.h>

#define LOGF "/data/data/com.nezukosamp.game/brw.log"
static void L(const char* fmt, ...) {
    char t[256];
    va_list ap; va_start(ap, fmt);
    vsnprintf(t, sizeof t, fmt, ap);
    va_end(ap);
    __android_log_print(ANDROID_LOG_INFO, "brw", "%s", t);
    FILE* f = fopen(LOGF, "a");
    if (f) { fprintf(f, "%s\n", t); fclose(f); }
}

extern "C" int brw_probe() {
    remove(LOGF);
    typedef jint (*Fn)(JavaVM**, jsize, jsize*);
    Fn f = (Fn)dlsym(RTLD_DEFAULT, "JNI_GetCreatedJavaVMs");
    L("default=%s", f ? "ada" : "null");
    const char* libs[] = {"libnativehelper.so", "libart.so", "libandroid_runtime.so", 0};
    for (int i = 0; !f && libs[i]; i++) {
        void* h = dlopen(libs[i], RTLD_NOW);
        if (!h) { L("%s dlopen gagal", libs[i]); continue; }
        f = (Fn)dlsym(h, "JNI_GetCreatedJavaVMs");
        L("%s sym=%s", libs[i], f ? "ada" : "null");
    }
    if (!f) return -1;

    JavaVM* vm = 0; jsize n = 0;
    jint rc = f(&vm, 1, &n);
    L("GetCreatedJavaVMs rc=%d n=%d vm=%p", (int)rc, (int)n, vm);
    if (n < 1 || !vm) return -2;

    JNIEnv* env = 0;
    jint g = vm->GetEnv((void**)&env, JNI_VERSION_1_6);
    L("GetEnv=%d env=%p", (int)g, env);
    if (g != JNI_OK || !env) {
        jint r = vm->AttachCurrentThread(&env, nullptr);
        L("Attach=%d env=%p", (int)r, env);
        if (r != JNI_OK || !env) return -4;
    }

    jclass at = env->FindClass("android/app/ActivityThread");
    L("class=%p", at);
    if (env->ExceptionCheck()) { env->ExceptionClear(); L("exception FindClass"); }
    if (!at) return -5;

    jmethodID m = env->GetStaticMethodID(at, "currentApplication", "()Landroid/app/Application;");
    L("method=%p", m);
    if (env->ExceptionCheck()) { env->ExceptionClear(); L("exception GetMethod"); }
    if (!m) return -6;

    jobject app = env->CallStaticObjectMethod(at, m);
    if (env->ExceptionCheck()) { env->ExceptionClear(); L("exception Call"); }
    L("app=%p", app);
    return app ? 1 : -3;
}
