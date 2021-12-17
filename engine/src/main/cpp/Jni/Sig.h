#ifndef NDK_SIG_H
#define NDK_SIG_H

#include <jni.h>
#include <string>
#include <android/log.h>
#include <iostream>
#include "md5.h"
#include "sha1.h"
#include "sha256.h"

// 参考文章： https://segmentfault.com/a/1190000022092937


// #define APK_SIGN_MD5 "BE15422CB6C0CFD107961FC519775921"

// 使用到的 HASH 算法代码
// https://github.com/stbrumme/hash-library

// HASH 算法枚举
enum HASH {
    HASH_MD5, HASH_SHA1, HASH_SHA256
};
std::string getSigMd5();
jbyteArray getSignatureByte(JNIEnv *env, jobject context);
void hashByteArray(HASH type, const void* data, size_t numBytes, char* resultData);
void formatSignature(char* data, char* resultData);
bool checkSignatureByMd5(JNIEnv *env, jobject context);

#endif //NDK_SIG_H