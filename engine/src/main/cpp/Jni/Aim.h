//
// Created by hgy413 on 2020-09-17.
//

#ifndef EBALLAIMASSIST_AIM_H
#define EBALLAIMASSIST_AIM_H

#include <jni.h>
#include <stdlib.h>

#define JNI_VBOXHELPER_CLASS_NAME "com/lj/aimlinelz/engine/ALHelper"

jint AimInit(JNIEnv* env, void* reserved);

void AimHook(int apiLevel);
void AimCheck(JNIEnv *env, jobject context);
#endif //EBALLAIMASSIST_AIM_H
