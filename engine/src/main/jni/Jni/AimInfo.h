//
// Created by hgy413 on 2020-09-17.
//

#ifndef EBALLAIMEXPERT_AIMINFO_H
#define EBALLAIMEXPERT_AIMINFO_H

#include <jni.h>
#include <stdlib.h>
#include <set>

#define HOOK_ADD(add, func) MSHookFunction((void *) (add), (void *) new_##func,(void **) &orig_##func);
#define HOOK_DEF(ret, func, ...) \
  static ret ( *orig_##func)(__VA_ARGS__) = NULL; \
  static ret  new_##func(__VA_ARGS__)

class AimInfo {
public:
    ~AimInfo();
    AimInfo();

    jclass NativeHelperClass = 0;
    jmethodID g_isAppInstalled_Mid = 0;
    jmethodID g_deviceID_Mid = 0;
    jmethodID g_showMessageBox_Mid = 0;

    jmethodID g_showMessageBox_Mid_old = 0;
    jmethodID g_deviceID_Mid_old = 0;

    jmethodID g_getAbsolutePath_Mid = 0;
    jmethodID g_getAPKSigningSignature_Mid_old = 0;
    jmethodID g_enableCrashReporting = 0;
    jmethodID g_isDeviceRooted_Mid_old = 0;
    jmethodID g_pathForSaveFile_Mid = 0;
    std::set<jmethodID> g_isAppInstalled_Mid_old;
};

#endif //EBALLAIMEXPERT_AIMINFO_H
