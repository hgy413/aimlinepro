
// VirtualApp Native Project
//
#include <Foundation/IORelocator.h>
#include <Foundation/Log.h>
#include <aes/crypt.h>
#include <sys/ptrace.h>
#include <unistd.h>
#include "VAJni.h"
#include "Aim.h"
#include "Sig.h"

std::string g_hostPkgName;
std::string g_appPkgName;
static void jni_nativeLaunchEngine(JNIEnv *env, jclass clazz, jobjectArray javaMethods,
                                   jobject context, jstring hostPackageName, jstring appPackageName,
                                   jboolean isArt, jint apiLevel, jint cameraMethodType,
                                   jint audioRecordMethodType) {
    g_hostPkgName = env->GetStringUTFChars(hostPackageName,NULL);
    g_appPkgName = env->GetStringUTFChars(appPackageName,NULL);
    if (!g_hostPkgName.empty()) {
        ALOGE("g_hostPkgName:%s", g_hostPkgName.c_str());
    }
    if (!g_appPkgName.empty()) {
        ALOGE("g_appPkgName:%s", g_appPkgName.c_str());
        if (std::string::npos != g_appPkgName.find("eightballpool")) {
            AimHook(); // 仅在8球时做hook
            AimCheck(env, context); // 仅在冰球时做hook
        }

    }
//    hookAndroidVM(env, javaMethods, hostPackageName, appPackageName, isArt, apiLevel, cameraMethodType,
//                  audioRecordMethodType);
}


static void
jni_nativeEnableIORedirect(JNIEnv *env, jclass, jstring soPath, jstring soPath64,
                           jstring nativePath, jint apiLevel,
                           jint preview_api_level, jboolean hook_dlopen,
                           jboolean skip_kill) {
    ScopeUtfString so_path(soPath);
    ScopeUtfString so_path_64(soPath64);
    ScopeUtfString native_path(nativePath);
    IOUniformer::startUniformer(so_path.c_str(), so_path_64.c_str(), native_path.c_str(), apiLevel,
                                preview_api_level, hook_dlopen, skip_kill);
}

static void jni_nativeIOWhitelist(JNIEnv *env, jclass jclazz, jstring _path) {
    ScopeUtfString path(_path);
    IOUniformer::whitelist(path.c_str());
}

static void jni_nativeIOForbid(JNIEnv *env, jclass jclazz, jstring _path) {
    ScopeUtfString path(_path);
    IOUniformer::forbid(path.c_str());
}

static void jni_nativeIOReadOnly(JNIEnv *env, jclass jclazz, jstring _path) {
    ScopeUtfString path(_path);
    IOUniformer::readOnly(path.c_str());
}


static void jni_nativeIORedirect(JNIEnv *env, jclass jclazz, jstring origPath, jstring newPath) {
    ScopeUtfString orig_path(origPath);
    ScopeUtfString new_path(newPath);
    IOUniformer::relocate(orig_path.c_str(), new_path.c_str());

}

static jstring jni_nativeGetRedirectedPath(JNIEnv *env, jclass jclazz, jstring origPath) {
    ScopeUtfString orig_path(origPath);
    char buffer[PATH_MAX];
    const char *redirected_path = IOUniformer::query(orig_path.c_str(), buffer, sizeof(buffer));
    if (redirected_path != NULL) {
        return env->NewStringUTF(redirected_path);
    }
    return NULL;
}

static jstring jni_nativeReverseRedirectedPath(JNIEnv *env, jclass jclazz, jstring redirectedPath) {
    ScopeUtfString redirected_path(redirectedPath);
    char buffer[PATH_MAX];
    const char *orig_path = IOUniformer::reverse(redirected_path.c_str(), buffer, sizeof(buffer));
    return env->NewStringUTF(orig_path);
}

jclass nativeEngineClass;
JavaVM *vm;

JNIEXPORT jstring JNICALL decode(JNIEnv* env, jclass instance, jstring str_) {
    crypt *cryptObj = new crypt((unsigned char *) getSigMd5().c_str(), getSigMd5().length());
    const char *in = env->GetStringUTFChars(str_, JNI_FALSE);
    std::string out = cryptObj->decrypt((uint8_t *) in, strlen(in));
    env->ReleaseStringUTFChars(str_, in);
    jstring result = env->NewStringUTF(out.c_str());
    delete cryptObj;
    // LOGE("decode:%s", out.c_str());
    return result;
}

JNIEXPORT jstring JNICALL encode(JNIEnv *env, jclass instance, jstring str_) {
    crypt *cryptObj = new crypt((unsigned char *) getSigMd5().c_str(), getSigMd5().length());
    const char *in = env->GetStringUTFChars(str_, JNI_FALSE);
    std::string out = cryptObj->encrypt((uint8_t *) in, strlen(in));
    env->ReleaseStringUTFChars(str_, in);
    jstring result = env->NewStringUTF(out.c_str());
    delete cryptObj;
    // LOGE("ecode:%s", out.c_str());
    return result;
}

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *_vm, void *reserved) {
    vm = _vm;
    JNIEnv *env;
    _vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6);
    ptrace(PTRACE_TRACEME, 0, 0, 0);//反调试
    nativeEngineClass = (jclass) env->NewGlobalRef(env->FindClass(JNI_CLASS_NAME));
    static JNINativeMethod methods[] = {
            {"nativeLaunchEngine",                     "([Ljava/lang/Object;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;ZIII)V",  (void *) jni_nativeLaunchEngine},
            {"nativeReverseRedirectedPath",            "(Ljava/lang/String;)Ljava/lang/String;",                                        (void *) jni_nativeReverseRedirectedPath},
            {"nativeGetRedirectedPath",                "(Ljava/lang/String;)Ljava/lang/String;",                                        (void *) jni_nativeGetRedirectedPath},
            {"nativeIORedirect",                       "(Ljava/lang/String;Ljava/lang/String;)V",                                       (void *) jni_nativeIORedirect},
            {"nativeIOWhitelist",                      "(Ljava/lang/String;)V",                                                         (void *) jni_nativeIOWhitelist},
            {"nativeIOForbid",                         "(Ljava/lang/String;)V",                                                         (void *) jni_nativeIOForbid},
            {"nativeIOReadOnly",                       "(Ljava/lang/String;)V",                                                         (void *) jni_nativeIOReadOnly},
            {"nativeEnableIORedirect",                 "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IIZZ)V",                 (void *) jni_nativeEnableIORedirect},
            {"abc", "(Ljava/lang/String;)Ljava/lang/String;", (void *) decode},
           // {"cba", "(Ljava/lang/String;)Ljava/lang/String;", (void *) encode},
    };
    if (env->RegisterNatives(nativeEngineClass, methods, sizeof(methods) / sizeof(methods[0])) < 0) {
        return JNI_ERR;
    }
    return AimInit(env, reserved);
}

JNIEnv *getEnv() {
    JNIEnv *env;
    vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6);
    return env;
}

JNIEnv *ensureEnvCreated() {
    JNIEnv *env = getEnv();
    if (env == NULL) {
        vm->AttachCurrentThread(&env, NULL);
    }
    return env;
}

extern "C" __attribute__((constructor)) void _init(void) {
    IOUniformer::init_env_before_all();
}