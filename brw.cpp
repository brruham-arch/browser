#include <jni.h>
#include <dlfcn.h>
#include <android/log.h>
#define LOG(...) __android_log_print(ANDROID_LOG_INFO,"brw",__VA_ARGS__)

extern "C" int brw_probe() {
    typedef jint (*Fn)(JavaVM**, jsize, jsize*);
    Fn f = (Fn)dlsym(RTLD_DEFAULT, "JNI_GetCreatedJavaVMs");
    if (!f) { LOG("sym tidak ada"); return -1; }
    JavaVM* vm; jsize n = 0;
    f(&vm, 1, &n);
    LOG("vm count=%d", n);
    if (n < 1) return -2;
    JNIEnv* env;
    int r = vm->AttachCurrentThread(&env, nullptr);
    LOG("attach=%d env=%p", r, env);
    jclass at = env->FindClass("android/app/ActivityThread");
    jmethodID m = env->GetStaticMethodID(at, "currentApplication", "()Landroid/app/Application;");
    jobject app = env->CallStaticObjectMethod(at, m);
    LOG("app=%p", app);
    return app ? 1 : -3;
}
