#include <jni.h>
#include <dlfcn.h>
#include <stdio.h>
#include <stdarg.h>
#include <string.h>
#include <android/log.h>

static char G[2048]; static int GL = 0;
static void L(const char* fmt, ...) {
    char t[256];
    va_list ap; va_start(ap, fmt);
    vsnprintf(t, sizeof t, fmt, ap);
    va_end(ap);
    __android_log_print(ANDROID_LOG_INFO, "brw", "%s", t);
    int n = strlen(t);
    if (GL + n + 2 < (int)sizeof G) { memcpy(G + GL, t, n); GL += n; G[GL++] = ';'; G[GL] = 0; }
}
extern "C" const char* brw_log() { return G; }

extern "C" int brw_probe() {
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
    f(&vm, 1, &n);
    L("vm count=%d", (int)n);
    if (n < 1) return -2;
    JNIEnv* env = 0;
    int r = vm->AttachCurrentThread(&env, nullptr);
    L("attach=%d", r);
    jclass at = env->FindClass("android/app/ActivityThread");
    jmethodID m = env->GetStaticMethodID(at, "currentApplication", "()Landroid/app/Application;");
    jobject app = env->CallStaticObjectMethod(at, m);
    L("app=%s", app ? "ok" : "null");
    return app ? 1 : -3;
}
