#ifndef NDK_SIGSHA1_H
#define NDK_SIGSHA1_H

#include <jni.h>
#include <string>
#include <android/log.h>
#include <iostream>
#include "md5.h"
#include "sha1.h"
#include "sha256.h"
#include "Sig.h"

// 参考文章： https://segmentfault.com/a/1190000022092937


// #define APK_SIGN_MD5 "BE15422CB6C0CFD107961FC519775921"

// 使用到的 HASH 算法代码
// https://github.com/stbrumme/hash-library

// HASH 算法枚举
jbyteArray getSignatureByte_Sha1(JNIEnv *env, jobject context);
void hashByteArray_Sha1(HASH type, const void* data, size_t numBytes, char* resultData);
void formatSignature_Sha1(char* data, char* resultData);
bool checkSignatureBy_Sha1(JNIEnv *env, jobject context);

#endif //NDK_SIGSHA1_H