#include <Foundation/Log.h>
#include "SigSha1.h"

std::string getSigSha1() {
    int n = 0;
    char s[41];//"78B9AAE3 7FB100F5 7F20623A C4CA5195 1A1A2C76"
    s[n++] = '7';
    s[n++] = '8';
    s[n++] = 'B';
    s[n++] = '9';
    s[n++] = 'A';
    s[n++] = 'A';
    s[n++] = 'E';
    s[n++] = '3';

    s[n++] = '7';
    s[n++] = 'F';
    s[n++] = 'B';
    s[n++] = '1';
    s[n++] = '0';
    s[n++] = '0';
    s[n++] = 'F';
    s[n++] = '5';

    s[n++] = '7';//"78B9AAE3 7FB100F5 7F20623A C4CA5195 1A1A2C76"
    s[n++] = 'F';
    s[n++] = '2';
    s[n++] = '0';
    s[n++] = '6';
    s[n++] = '2';
    s[n++] = '3';
    s[n++] = 'A';

    s[n++] = 'C';
    s[n++] = '4';
    s[n++] = 'C';
    s[n++] = 'A';
    s[n++] = '5';
    s[n++] = '1';
    s[n++] = '9';
    s[n++] = '5';

    s[n++] = '1';
    s[n++] = 'A';
    s[n++] = '1';
    s[n++] = 'A';
    s[n++] = '2';
    s[n++] = 'C';
    s[n++] = '7';
    s[n++] = '6';
    s[n++] = '\0';
    std::string str = s;
    return str;
}

bool checkSignatureBy_Sha1(JNIEnv *env, jobject context) {
    jbyteArray cert_byteArray = getSignatureByte_Sha1(env, context);
    jsize size = env->GetArrayLength(cert_byteArray);
    jbyte *jbyteArray = new jbyte[size];
    env->GetByteArrayRegion(cert_byteArray, 0, size, jbyteArray);

    char certMD5[128] = {0};
    hashByteArray_Sha1(HASH_SHA1, jbyteArray, size, certMD5);

    int cmpResult = strcmp(certMD5, getSigSha1().c_str());
    return 0 == cmpResult;
}

// Native 从 Context 中获取签名
jbyteArray getSignatureByte_Sha1(JNIEnv *env, jobject context) {
    // Context 的类
    jclass context_clazz = env->GetObjectClass(context);

    // 得到 getPackageManager 方法的 ID
    jmethodID methodID_getPackageManager = env->GetMethodID(context_clazz, "getPackageManager",
                                                            "()Landroid/content/pm/PackageManager;");

    // 获得 PackageManager 对象
    jobject packageManager = env->CallObjectMethod(context, methodID_getPackageManager);

    // 获得 PackageManager 类
    jclass packageManager_clazz = env->GetObjectClass(packageManager);

    // 得到 getPackageInfo 方法的 ID
    jmethodID methodID_getPackageInfo = env->GetMethodID(packageManager_clazz, "getPackageInfo",
                                                         "(Ljava/lang/String;I)Landroid/content/pm/PackageInfo;");

    // 得到 getPackageName 方法的 ID
    jmethodID methodID_getPackageName = env->GetMethodID(context_clazz, "getPackageName",
                                                         "()Ljava/lang/String;");

    // 获得当前应用的包名
    jobject application_package_obj = env->CallObjectMethod(context, methodID_getPackageName);
    jstring application_package = static_cast<jstring>(application_package_obj);
    const char *package_name = env->GetStringUTFChars(application_package, 0);

    // 获得 PackageInfo
    jobject packageInfo = env->CallObjectMethod(packageManager, methodID_getPackageInfo,
                                                application_package, 64);
    jclass packageinfo_clazz = env->GetObjectClass(packageInfo);

    // 获取签名
    jfieldID fieldID_signatures = env->GetFieldID(packageinfo_clazz, "signatures",
                                                  "[Landroid/content/pm/Signature;");
    jobjectArray signature_arr = (jobjectArray) env->GetObjectField(packageInfo,
                                                                    fieldID_signatures);

    // Signature 数组中取出第一个元素
    jobject signature = env->GetObjectArrayElement(signature_arr, 0);

    // 读 signature 的 ByteArray
    jclass signature_clazz = env->GetObjectClass(signature);
    jmethodID methodID_byteArray = env->GetMethodID(signature_clazz, "toByteArray", "()[B");
    jobject cert_obj = env->CallObjectMethod(signature, methodID_byteArray);
    jbyteArray cert_byteArray = static_cast<jbyteArray>(cert_obj);

    return cert_byteArray;
}

// 获得签名的 MD5 SHA1 SHA256
void hashByteArray_Sha1(HASH type, const void *data, size_t numBytes, char *resultData) {
    if (type == HASH_MD5) {
        MD5 md5;
        std::string md5String = md5(data, numBytes);
        char *tabStr = new char[md5String.length() + 1];
        strcpy(tabStr, md5String.c_str());
        formatSignature_Sha1(tabStr, resultData);
    } else if (type == HASH_SHA1) {
        SHA1 sha1;
        std::string sha1String = sha1(data, numBytes);
        char *tabStr = new char[sha1String.length() + 1];
        strcpy(tabStr, sha1String.c_str());
        formatSignature_Sha1(tabStr, resultData);
    } else if (type == HASH_SHA256) {
        SHA256 sha256;
        std::string sha256String = sha256(data, numBytes);
        char *tabStr = new char[sha256String.length() + 1];
        strcpy(tabStr, sha256String.c_str());
        formatSignature_Sha1(tabStr, resultData);
    }
}

// 格式化输出
void formatSignature_Sha1(char *data, char *resultData) {
    int resultIndex = 0;
    int length = strlen(data);
    for (int i = 0; i < length; i++) {
        resultData[resultIndex] = static_cast<char>(toupper(data[i]));
        if (i % 2 == 1 && i != length - 1) {
            //resultData[resultIndex + 1] = ':';
            resultIndex += 1;
        } else {
            resultIndex++;
        }
    }
}
