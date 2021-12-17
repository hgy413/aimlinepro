//
// VirtualApp Native Project
//
#pragma once


#include <jni/jni.h>
#include <unistd.h>
#include <substrate/CydiaSubstrate.h>
#include <cstring>
#include <jni.h>
#include <dlfcn.h>
#include <stddef.h>
#include <fcntl.h>
#include <sys/system_properties.h>
#include "jni/jni_helper.h"
#include "log.h"
#include "vfs.h"
#include "symbol.h"


enum METHODS {
    NATIVE_MES = 0,
    OPEN_DEX,
    CAMERA_SETUP,
    AUDIO_NATIVE_CHECK_PERMISSION,
    MEDIA_RECORDER_SETUP,
    AUDIO_RECORD_SETUP,
    NATIVE_LOAD
};

namespace FunctionDef {

    typedef jobject (*JNI_openDexNativeFunc)(JNIEnv *, jclass, jstring, jstring, jint);

    typedef jobject (*JNI_openDexNativeFunc_N)(JNIEnv *, jclass, jstring, jstring, jint, jobject,
                                               jobject);

    typedef jint (*JNI_cameraNativeSetupFunc)(JNIEnv *, jobject,
                                              jobject, jobject, jobject, jobject, jobject,
                                              jobject, jobject, jobject);

    typedef jint (*JNI_getCallingUid)();

    typedef jint (*JNI_audioRecordNativeCheckPermission)(JNIEnv *, jobject, jstring);

    typedef jstring (*JNI_nativeLoad)(JNIEnv *env, jclass, jstring, jobject, jobject);

    typedef void (*JNI_mediaRecorderNativeSetupFunc)(JNIEnv *, jobject,
                                                     jobject, jstring, jstring);

    typedef jint (*JNI_audioRecordNativeSetupFunc_M)(JNIEnv *, jobject,
                                                     jobject, jobject, jint, jint, jint,
                                                     jint, jint, jintArray, jstring);

    typedef jint (*JNI_audioRecordNativeSetupFunc_N)(JNIEnv *, jobject,
                                                     jobject, jobject, jintArray, jint, jint,
                                                     jint, jint, jintArray, jstring, jlong);

}


using namespace FunctionDef;

struct PatchEnv {
    int native_offset;
    char *host_packageName;
    char *app_packageName;
    jint api_level;
    jmethodID method_onGetCallingUid;
    jmethodID method_onOpenDexFileNative;
    jmethodID method_getArtMethod;

    void *art_work_around_app_jni_bugs;

    JNI_getCallingUid orig_getCallingUid;

    int cameraMethodType;
    int cameraMethodPkgIndex;
    JNI_cameraNativeSetupFunc orig_cameraNativeSetupFunc;

    union {
        JNI_openDexNativeFunc beforeN;
        JNI_openDexNativeFunc_N afterN;
    } orig_openDexNativeFunc_art;

    JNI_audioRecordNativeCheckPermission orig_audioRecordNativeCheckPermission;
    JNI_nativeLoad orig_nativeLoad;

    JNI_mediaRecorderNativeSetupFunc orig_mediaRecorderNativeSetupFunc;

    JNI_audioRecordNativeSetupFunc_M orig_audioRecordNativeSetupFunc_M;
    JNI_audioRecordNativeSetupFunc_N orig_audioRecordNativeSetupFunc_N;

};

extern PatchEnv patchEnv;

void hookAndroidVM(JNIEnv *env, jobjectArray javaMethods,
                   jstring hostPackageName, jstring appPackageName, jboolean isArt, jint apiLevel,
                   jint cameraMethodType,
                   jint audioRecordMethodType);
