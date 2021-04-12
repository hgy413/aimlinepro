//
// VirtualApp Native Project
//

#ifndef VIRTUALAPP_LOG_H
#define VIRTUALAPP_LOG_H

#include <android/log.h>

#define LOGOPEN 0
#define TAG "AimAssist_Lib"

#if LOGOPEN == 1
#define ALOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG ,__VA_ARGS__)
#define ALOGD(...) __android_log_print(ANDROID_LOG_DEBUG, TAG ,__VA_ARGS__)
#define ALOGW(...) __android_log_print(ANDROID_LOG_WARN, TAG ,__VA_ARGS__)
#define ALOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG ,__VA_ARGS__)
#else
#define ALOGI(...) NULL
#define ALOGD(...) NULL
#define ALOGW(...) NULL
#define ALOGE(...) NULL
#endif

// 总是显示
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG ,__VA_ARGS__)

#endif //VIRTUALAPP_LOG_H
