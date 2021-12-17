//
// VirtualApp Native Project
//
#include "java_hook.h"

PatchEnv patchEnv;

static int g_api_level;

static bool isIndexId(jmethodID mid) {
    return (reinterpret_cast<uintptr_t>(mid) % 2) != 0;
}

jmethodID getArtMethod(JNIEnv *env, jobject jmethod) {
    jmethodID methodId = env->FromReflectedMethod(jmethod);
    if (g_api_level >= ANDROID_R && isIndexId(methodId)) {
        methodId = reinterpret_cast<jmethodID>(env->CallStaticLongMethod(nativeEngineClass,
                                                                         patchEnv.method_getArtMethod,
                                                                         jmethod));
    }
    return methodId;
}

jint new_getCallingUid(JNIEnv *env, jclass clazz) {
    int uid = patchEnv.orig_getCallingUid();
    env = ensureEnvCreated();
    uid = env->CallStaticIntMethod(nativeEngineClass, patchEnv.method_onGetCallingUid, uid);
    return uid;
}


jstring new_nativeLoad(JNIEnv *env, jclass clazz, jstring _file, jobject classLoader, jobject _ld) {
    ScopeUtfString orig_path(_file);
    char buffer[PATH_MAX];
    const char *redirected_path = IOHook::query(orig_path.c_str(), buffer, sizeof(buffer));
    if (redirected_path != NULL) {
        env = ensureEnvCreated();
        _file = env->NewStringUTF(redirected_path);
    }
    return patchEnv.orig_nativeLoad(env, clazz, _file, classLoader, _ld);
}


static jobject new_native_openDexNativeFunc(JNIEnv *env, jclass jclazz, jstring javaSourceName,
                                            jstring javaOutputName, jint options) {
    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray array = env->NewObjectArray(2, stringClass, NULL);

    if (javaSourceName) {
        env->SetObjectArrayElement(array, 0, javaSourceName);
    }
    if (javaOutputName) {
        env->SetObjectArrayElement(array, 1, javaOutputName);
    }
    env->CallStaticVoidMethod(nativeEngineClass, patchEnv.method_onOpenDexFileNative, array);

    jstring newSource = (jstring) env->GetObjectArrayElement(array, 0);
    jstring newOutput = (jstring) env->GetObjectArrayElement(array, 1);

    return patchEnv.orig_openDexNativeFunc_art.beforeN(env, jclazz, newSource, newOutput,
                                                       options);
}

static jobject new_native_openDexNativeFunc_N(JNIEnv *env, jclass jclazz, jstring javaSourceName,
                                              jstring javaOutputName, jint options, jobject loader,
                                              jobject elements) {

    env = ensureEnvCreated();

    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray array = env->NewObjectArray(2, stringClass, NULL);

    if (javaSourceName) {
        env->SetObjectArrayElement(array, 0, javaSourceName);
    }
    if (javaOutputName) {
        env->SetObjectArrayElement(array, 1, javaOutputName);
    }
    env->CallStaticVoidMethod(nativeEngineClass, patchEnv.method_onOpenDexFileNative, array);

    auto newSource = (jstring) env->GetObjectArrayElement(array, 0);
    auto newOutput = (jstring) env->GetObjectArrayElement(array, 1);

    return patchEnv.orig_openDexNativeFunc_art.afterN(env, jclazz, newSource, newOutput, options,
                                                      loader, elements);
}

static jint new_native_cameraNativeSetupFunc_T(JNIEnv *env, jobject thiz,
                                               jobject o1, jobject o2, jobject o3, jobject o4,
                                               jobject o5,
                                               jobject o6, jobject o7, jobject o8) {

    env = ensureEnvCreated();

    jint index = patchEnv.cameraMethodPkgIndex;
    if (index >= 0) {
        jstring host = env->NewStringUTF(patchEnv.host_packageName);
        switch (index) {
            case 0:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, host, o2, o3, o4, o5, o6, o7,
                                                           o8);
            case 1:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, host, o3, o4, o5, o6, o7,
                                                           o8);
            case 2:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, host, o4, o5, o6, o7,
                                                           o8);
            case 3:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, o3, host, o5, o6, o7,
                                                           o8);
            case 4:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, o3, o4, host, o6, o7,
                                                           o8);
            case 5:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, o3, o4, o5, host, o7,
                                                           o8);
            case 6:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, o3, o4, o5, o6, host,
                                                           o8);
            case 7:
                return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, o3, o4, o5, o6, o7,
                                                           host);
        }
    }
    return patchEnv.orig_cameraNativeSetupFunc(env, thiz, o1, o2, o3, o4, o5, o6, o7, o8);
}

static jint
new_native_audioRecordNativeCheckPermission(JNIEnv *env, jobject thiz, jstring _packagename) {
    env = ensureEnvCreated();
    jstring host = env->NewStringUTF(patchEnv.host_packageName);
    return patchEnv.orig_audioRecordNativeCheckPermission(env, thiz, host);
}

static void new_native_mediaRecorderNativeSetupFunc(JNIEnv *env, jobject thiz,
                                                    jobject o1, jstring o2, jstring o3) {
    jstring host = env->NewStringUTF(patchEnv.host_packageName);
    patchEnv.orig_mediaRecorderNativeSetupFunc(env, thiz, o1, host, host);
}


//hookAudioRecordNativeSetup
static jint new_native_audioRecordNativeSetupFunc_M(JNIEnv *env, jobject thiz,
                                                    jobject o1, jobject o2, jint o3, jint o4,
                                                    jint o5,
                                                    jint o6, jint o7, jintArray o8, jobject o9) {
    env = ensureEnvCreated();
    jstring host = env->NewStringUTF(patchEnv.host_packageName);
    return patchEnv.orig_audioRecordNativeSetupFunc_M(env, thiz, o1, o2, o3, o4, o5, o6, o7, o8,
                                                      host);
}

static jint new_native_audioRecordNativeSetupFunc_N(JNIEnv *env, jobject thiz,
                                                    jobject o1, jobject o2, jintArray o3, jint o4,
                                                    jint o5,
                                                    jint o6, jint o7, jintArray o8, jobject o9,
                                                    jlong o10) {
    env = ensureEnvCreated();
    jstring host = env->NewStringUTF(patchEnv.host_packageName);
    return patchEnv.orig_audioRecordNativeSetupFunc_N(env, thiz, o1, o2, o3, o4, o5, o6, o7, o8,
                                                      host, o10);
}

void mark() {
    // Do nothing
};


void measureNativeOffset(JNIEnv *env, jobject nativeMark, bool isArt) {

    jmethodID markMethod = getArtMethod(env, nativeMark);

    auto start = (size_t) markMethod;
    auto target = (size_t) mark;

    if (isArt && patchEnv.art_work_around_app_jni_bugs) {
        target = (size_t) patchEnv.art_work_around_app_jni_bugs;
    }

    int offset = 0;
    bool found = false;
    while (true) {
        if (*((size_t *) (start + offset)) == target) {
            found = true;
            break;
        }
        offset += 4;
        if (offset >= 100) {
            ALOGE("Error: Cannot find the jni function offset.");
            break;
        }
    }
    if (found) {
        patchEnv.native_offset = offset;
        if (!isArt) {
            patchEnv.native_offset += (sizeof(int) + sizeof(void *));
        }
    }
}

void artSetJNIFunction(jmethodID method, void *jniFunction) {
    void **funPtr = (void **) (reinterpret_cast<size_t>(method) + patchEnv.native_offset);
    *funPtr = jniFunction;
}

void *artGetJNIFunction(jmethodID method) {
    void **funPtr = (void **) (reinterpret_cast<size_t>(method) + patchEnv.native_offset);
    return *funPtr;
}


void hookJNIMethod(jmethodID method, void *new_jni_func, void **orig_jni_func) {
    *orig_jni_func = artGetJNIFunction(method);
    artSetJNIFunction(method, new_jni_func);
}


void hookGetCallingUid(JNIEnv *env) {
    jclass binderClass = env->FindClass("android/os/Binder");
    jmethodID getCallingUid = env->GetStaticMethodID(binderClass, "getCallingUid", "()I");
    patchEnv.orig_getCallingUid = (JNI_getCallingUid) artGetJNIFunction(getCallingUid);
    hookJNIMethod(getCallingUid,
                  (void *) new_getCallingUid,
                  (void **) &patchEnv.orig_getCallingUid
    );
}

void hookOpenDexFileNative(JNIEnv *env, jobject javaMethod, jboolean isArt, int apiLevel) {
    jmethodID method = getArtMethod(env, javaMethod);
    void *jniFunc = artGetJNIFunction(method);
    if (apiLevel < 24) {
        patchEnv.orig_openDexNativeFunc_art.beforeN = (JNI_openDexNativeFunc) (jniFunc);
        artSetJNIFunction(method, (void *) new_native_openDexNativeFunc);
    } else {
        patchEnv.orig_openDexNativeFunc_art.afterN = (JNI_openDexNativeFunc_N) (jniFunc);
        artSetJNIFunction(method, (void *) new_native_openDexNativeFunc_N);
    }
}

void hookRuntimeNativeLoad(JNIEnv *env, jobject jmethod) {
    jclass runtimeClass = env->FindClass("java/lang/Runtime");
    jmethodID nativeLoad = env->GetStaticMethodID(runtimeClass, "nativeLoad",
                                                  "(Ljava/lang/String;Ljava/lang/ClassLoader;Ljava/lang/String;)Ljava/lang/String;");
    env->ExceptionClear();
    if (g_api_level >= ANDROID_R) {
        nativeLoad = getArtMethod(env, jmethod);
    }
    if (!nativeLoad) {
        //for Android Q
        nativeLoad = env->GetStaticMethodID(runtimeClass, "nativeLoad",
                                            "(Ljava/lang/String;Ljava/lang/ClassLoader;Ljava/lang/Class;)Ljava/lang/String;");
        env->ExceptionClear();
    }
    if (!nativeLoad) {
        nativeLoad = env->GetStaticMethodID(runtimeClass, "nativeLoad",
                                            "(Ljava/lang/String;Ljava/lang/ClassLoader;)Ljava/lang/String;");
        env->ExceptionClear();
    }
    if (nativeLoad) {
        hookJNIMethod(nativeLoad, (void *) new_nativeLoad,
                      (void **) &patchEnv.orig_nativeLoad);
    } else {
        ALOGE("Error: cannot find nativeLoad method.");
    }
}

inline void
hookCameraNativeSetup(JNIEnv *env, jobject javaMethod, jboolean isArt, int apiLevel) {
    if (!javaMethod) {
        return;
    }
    jmethodID method = getArtMethod(env, javaMethod);
    hookJNIMethod(method,
                  (void *) new_native_cameraNativeSetupFunc_T,
                  (void **) &patchEnv.orig_cameraNativeSetupFunc
    );
}

void
hookAudioRecordNativeCheckPermission(JNIEnv *env, jobject javaMethod, jboolean isArt, int api) {
    if (!javaMethod) {
        return;
    }
    jmethodID method = getArtMethod(env, javaMethod);
    hookJNIMethod(method,
                  (void *) new_native_audioRecordNativeCheckPermission,
                  (void **) &patchEnv.orig_audioRecordNativeCheckPermission
    );
}


inline void
hookMediaRecorderNativeSetup(JNIEnv *env, jobject javaMethod, jboolean isArt, int apiLevel) {
    if (!javaMethod) {
        return;
    }
    jmethodID method = getArtMethod(env, javaMethod);
    hookJNIMethod(method,
                  (void *) new_native_mediaRecorderNativeSetupFunc,
                  (void **) &patchEnv.orig_mediaRecorderNativeSetupFunc
    );
}

inline void
hookAudioRecordNativeSetup(JNIEnv *env, jobject javaMethod, jboolean isArt, jint apiLevel,
                           jint audioRecordMethodType) {
    if (!javaMethod || !isArt) {
        return;
    }
    jmethodID method = getArtMethod(env, javaMethod);
    if (audioRecordMethodType == 2) {
        hookJNIMethod(method,
                      (void *) new_native_audioRecordNativeSetupFunc_N,
                      (void **) &patchEnv.orig_audioRecordNativeSetupFunc_N
        );
    } else {
        hookJNIMethod(method,
                      (void *) new_native_audioRecordNativeSetupFunc_M,
                      (void **) &patchEnv.orig_audioRecordNativeSetupFunc_M
        );
    }
}

void *getDalvikSOHandle() {
    char so_name[25] = {0};
    __system_property_get("persist.sys.dalvik.vm.lib.2", so_name);
    if (strlen(so_name) == 0) {
        __system_property_get("persist.sys.dalvik.vm.lib", so_name);
    }
    void *soInfo = dlopen(so_name, 0);
    if (!soInfo) {
        soInfo = RTLD_DEFAULT;
    }
    return soInfo;
}


/**
 * Only called once.
 * @param javaMethod Method from Java
 * @param isArt Dalvik or Art
 * @param apiLevel Api level from Java
 */
void hookAndroidVM(JNIEnv *env, jobjectArray javaMethods,
                   jstring hostPackageName, jstring appPackageName, jboolean isArt, jint apiLevel,
                   jint cameraMethodType, jint audioRecordMethodType) {

    g_api_level = apiLevel;

    JNINativeMethod methods[] = {
            {"nativeMark", "()V", (void *) mark},
    };
    if (env->RegisterNatives(nativeEngineClass, methods, 1) < 0) {
        return;
    }
    patchEnv.cameraMethodType = cameraMethodType;
    if (cameraMethodType >= 0x10) {
        patchEnv.cameraMethodPkgIndex = cameraMethodType - 0x10;
    } else {
        if (patchEnv.cameraMethodType == 2 || patchEnv.cameraMethodType == 3) {
            patchEnv.cameraMethodPkgIndex = 3;
        } else {
            patchEnv.cameraMethodPkgIndex = 2;
        }
    }

    patchEnv.host_packageName = (char *) env->GetStringUTFChars(hostPackageName,
                                                                nullptr);
    patchEnv.app_packageName = (char *) env->GetStringUTFChars(appPackageName,
                                                               nullptr);

    patchEnv.api_level = apiLevel;
    patchEnv.method_onGetCallingUid = env->GetStaticMethodID(nativeEngineClass,
                                                             "onGetCallingUid",
                                                             "(I)I");
    patchEnv.method_onOpenDexFileNative = env->GetStaticMethodID(nativeEngineClass,
                                                                 "onOpenDexFileNative",
                                                                 "([Ljava/lang/String;)V");
    patchEnv.method_getArtMethod = env->GetStaticMethodID(nativeEngineClass,
                                                          "getArtMethod",
                                                          "(Ljava/lang/reflect/Member;)J");

    measureNativeOffset(env, env->GetObjectArrayElement(javaMethods, NATIVE_MES), isArt);
    hookGetCallingUid(env);
    hookOpenDexFileNative(env, env->GetObjectArrayElement(javaMethods, OPEN_DEX), isArt,
                          apiLevel);
    hookCameraNativeSetup(env, env->GetObjectArrayElement(javaMethods, CAMERA_SETUP), isArt,
                          apiLevel);
    hookAudioRecordNativeCheckPermission(
            env, env->GetObjectArrayElement(javaMethods, AUDIO_NATIVE_CHECK_PERMISSION), isArt,
            apiLevel);
    hookMediaRecorderNativeSetup(env,
                                 env->GetObjectArrayElement(javaMethods, MEDIA_RECORDER_SETUP),
                                 isArt,
                                 apiLevel);
    hookAudioRecordNativeSetup(env, env->GetObjectArrayElement(javaMethods, AUDIO_RECORD_SETUP),
                               isArt, apiLevel,
                               audioRecordMethodType);
    hookRuntimeNativeLoad(env, env->GetObjectArrayElement(javaMethods, NATIVE_LOAD));

}
