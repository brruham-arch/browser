#include <jni.h>
#include <dlfcn.h>
#include <stdio.h>
#include <stdlib.h>
#include <stdarg.h>
#include <string.h>
#include <android/log.h>

static char LOGF[256] = "";
static void L(const char* fmt, ...) {
    if (!LOGF[0]) {
        char pk[128] = "";
        FILE* c = fopen("/proc/self/cmdline", "r");
        if (c) { size_t n = fread(pk, 1, sizeof pk - 1, c); pk[n] = 0; fclose(c); }
        snprintf(LOGF, sizeof LOGF, "/data/data/%s/brw.log", pk);
    }
    char t[300];
    va_list ap; va_start(ap, fmt);
    vsnprintf(t, sizeof t, fmt, ap);
    va_end(ap);
    __android_log_print(ANDROID_LOG_INFO, "brw", "%s", t);
    FILE* f = fopen(LOGF, "a");
    if (f) { fprintf(f, "%s\n", t); fclose(f); }
}

static JavaVM* gvm = 0;
static jclass gcls = 0;

static JNIEnv* getEnv() {
    if (!gvm) {
        typedef jint (*Fn)(JavaVM**, jsize, jsize*);
        Fn f = (Fn)dlsym(RTLD_DEFAULT, "JNI_GetCreatedJavaVMs");
        L("default sym=%p", (void*)f);
        const char* libs[] = {"libnativehelper.so", "libart.so", "libandroid_runtime.so", 0};
        for (int i = 0; !f && libs[i]; i++) {
            void* h = dlopen(libs[i], RTLD_NOW);
            if (!h) { L("%s dlopen gagal", libs[i]); continue; }
            f = (Fn)dlsym(h, "JNI_GetCreatedJavaVMs");
            L("%s sym=%p", libs[i], (void*)f);
        }
        if (!f) { L("GetCreatedJavaVMs tidak ketemu"); return 0; }
        jsize n = 0;
        jint rc = f(&gvm, 1, &n);
        L("GetCreatedJavaVMs rc=%d n=%d", (int)rc, (int)n);
        if (n < 1) { gvm = 0; return 0; }
    }
    JNIEnv* env = 0;
    jint g = gvm->GetEnv((void**)&env, JNI_VERSION_1_6);
    if (g != JNI_OK) {
        jint r = gvm->AttachCurrentThread(&env, nullptr);
        L("Attach=%d", (int)r);
        if (r != JNI_OK) return 0;
    }
    return env;
}

static bool chk(JNIEnv* env, const char* step) {
    if (!env->ExceptionCheck()) return false;
    jthrowable t = env->ExceptionOccurred();
    env->ExceptionClear();
    jclass oc = env->FindClass("java/lang/Object");
    jmethodID ts = env->GetMethodID(oc, "toString", "()Ljava/lang/String;");
    jstring s = (jstring)env->CallObjectMethod(t, ts);
    if (env->ExceptionCheck()) env->ExceptionClear();
    const char* c = s ? env->GetStringUTFChars(s, 0) : "?";
    L("EXC %s: %s", step, c);
    if (s) env->ReleaseStringUTFChars(s, c);
    return true;
}

static jobject getApp(JNIEnv* env) {
    jclass at = env->FindClass("android/app/ActivityThread");
    if (chk(env, "find AT") || !at) return 0;
    jmethodID m = env->GetStaticMethodID(at, "currentApplication", "()Landroid/app/Application;");
    if (chk(env, "method app") || !m) return 0;
    jobject app = env->CallStaticObjectMethod(at, m);
    if (chk(env, "call app")) return 0;
    return app;
}

extern "C" int brw_probe() {
    remove(LOGF);
    JNIEnv* env = getEnv();
    if (!env) return -2;
    jobject app = getApp(env);
    L("probe app=%p", app);
    return app ? 1 : -3;
}

extern "C" int brw_start(const char* dexpath, const char* url) {
    JNIEnv* env = getEnv();
    if (!env) return -2;
    jobject app = getApp(env);
    if (!app) return -3;

    if (!gcls) {
        FILE* f = fopen(dexpath, "rb");
        if (!f) { L("dex tidak terbaca: %s", dexpath); return -7; }
        fseek(f, 0, SEEK_END); long sz = ftell(f); fseek(f, 0, SEEK_SET);
        char* buf = (char*)malloc(sz);
        size_t rd = fread(buf, 1, sz, f); fclose(f);
        L("dex %ld byte, terbaca %ld", sz, (long)rd);

        jobject bb = env->NewDirectByteBuffer(buf, sz);
        jclass ctxc = env->FindClass("android/content/Context");
        jmethodID gcl = env->GetMethodID(ctxc, "getClassLoader", "()Ljava/lang/ClassLoader;");
        jobject parent = env->CallObjectMethod(app, gcl);
        if (chk(env, "parent loader")) return -8;

        jclass imc = env->FindClass("dalvik/system/InMemoryDexClassLoader");
        if (chk(env, "find IMDCL") || !imc) return -8;
        jmethodID ic = env->GetMethodID(imc, "<init>", "(Ljava/nio/ByteBuffer;Ljava/lang/ClassLoader;)V");
        if (chk(env, "ctor IMDCL") || !ic) return -8;
        jobject ld = env->NewObject(imc, ic, bb, parent);
        if (chk(env, "new loader") || !ld) return -8;

        jclass lcc = env->FindClass("java/lang/ClassLoader");
        jmethodID lc = env->GetMethodID(lcc, "loadClass", "(Ljava/lang/String;)Ljava/lang/Class;");
        jstring nm = env->NewStringUTF("Brw");
        jclass c = (jclass)env->CallObjectMethod(ld, lc, nm);
        if (chk(env, "loadClass") || !c) return -9;
        gcls = (jclass)env->NewGlobalRef(c);
        L("class Brw ter-load");
    }

    jmethodID sm = env->GetStaticMethodID(gcls, "start", "(Landroid/content/Context;Ljava/lang/String;)V");
    if (chk(env, "start id") || !sm) return -10;
    jstring ju = env->NewStringUTF(url);
    env->CallStaticVoidMethod(gcls, sm, app, ju);
    if (chk(env, "start call")) return -11;
    L("start dipanggil");
    return 1;
}
