//
// Created by hgy413 on 2020-09-17.
//

#include <string>
#include <Substrate/SubstrateHook.h>
#include <set>
#include <sys/stat.h>
#include <unistd.h>
#include <dlfcn.h>
#include <syscall.h>
#include <dirent.h>
#include <asm/mman.h>
#include <sys/mman.h>
#include <jni.h>
#include "Aim.h"
#include "AimInfo.h"
#include "jni.h"
#include "Sig.h"
#include "SigSha1.h"
#include "EBallHelper.h"


AimInfo *plug = 0;
EBallHelper * help = 0;

HOOK_DEF(jmethodID, GetMethodID_xx, JNIEnv * env , jclass java_class, const char *funcName, const char * signature)
{
    jmethodID ret = orig_GetMethodID_xx(env,java_class,funcName,signature);
    if (strcmp(funcName, "getAbsolutePath") == 0 && strcmp(signature, "()Ljava/lang/String;") == 0) {
        ALOGE("%s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_getAbsolutePath_Mid = ret;
    }
    return ret;
}

HOOK_DEF(jmethodID, GetStaticMethodID_xx, JNIEnv * env , jclass java_class, const char *funcName, const char * signature)
{
    jmethodID ret = orig_GetStaticMethodID_xx(env,java_class,funcName,signature);
    if (strcmp(funcName, "showMessageBox") == 0 && strcmp(signature, "(ILjava/lang/String;Ljava/lang/String;Z[Ljava/lang/String;)V") == 0) {
        ALOGE("[g_showMessageBox_Mid_old] %s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_showMessageBox_Mid_old = ret;
    }
    if (strcmp(funcName, "getAPKSigningSignature") == 0 && strcmp(signature, "()Ljava/lang/String;") == 0) {
        ALOGE("[g_getAPKSigningSignature_Mid_old] %s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_getAPKSigningSignature_Mid_old = ret;
    }

    // [原版被掉注释]deviceID被注释掉了
    if (strcmp(funcName, "deviceID") == 0 && strcmp(signature, "()Ljava/lang/String;") == 0) {
        ALOGE("[g_deviceID_Mid_old] %s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_deviceID_Mid_old = ret;
    }
    if (strcmp(funcName, "enableCrashReporting") == 0 && strcmp(signature, "()V") == 0) {
        //关闭崩溃上报;
        ALOGE("[g_enableCrashReporting] %s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_enableCrashReporting = ret;
    }
    if (strcmp(funcName, "isDeviceRooted") == 0 && strcmp(signature, "()Z") == 0) {
        //关闭root检测
        ALOGE("[isDeviceRooted] %s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_isDeviceRooted_Mid_old = ret;
    }
    if (strcmp(funcName, "pathForSaveFile") == 0 && strcmp(signature, "()Ljava/lang/String;") == 0) {
        ALOGE("[isDeviceRooted] %s::%s(%s)", __FUNCTION__, funcName, signature);
        plug->g_pathForSaveFile_Mid = ret;
    }

    // [原版被掉注释]isAppInstalled被注释掉了
    if (strcmp(funcName, "isAppInstalled") == 0 && strcmp(signature, "(Ljava/lang/String;)Z") == 0) {
        plug->g_isAppInstalled_Mid_old.insert(ret);
        ALOGE("[isAppInstalled-%d] %s::%s(%s)", plug->g_isAppInstalled_Mid_old.size(), __FUNCTION__, funcName, signature);
    }
    return ret;
}

HOOK_DEF(jobject, CallObjectMethodV_xx, JNIEnv * env , jclass java_class, jmethodID mID, u_long a1, u_long a2, u_long a3, u_long a4, u_long a5, u_long a6, u_long a7, u_long a8, u_long a9, u_long a10, u_long a11)
{
    jobject ret = 0;
    ret = orig_CallObjectMethodV_xx(env, java_class, mID, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10,a11);
    if (mID == plug->g_getAbsolutePath_Mid) {
        jstring xx = (jstring) ret;
        std::string strPath = "/data/data/" + g_hostPkgName + "/virtual";
        char *virturlpath = strstr((char *) (env->GetStringUTFChars(xx, 0)),strPath.c_str());
        if (virturlpath) {
            ret = env->NewStringUTF(&(virturlpath[strlen(strPath.c_str())]));
        }
        ALOGE("[g_getAbsolutePath_Mid]%s,%s", __FUNCTION__, env->GetStringUTFChars(xx, 0));
        // return env->NewStringUTF("/data/user/0/com.miniclip.eightballpool/files/");
    }
    return ret;
}

HOOK_DEF(jobject, CallStaticObjectMethodV_xx, JNIEnv* env, jclass java_class, jmethodID mID, u_long a1, u_long a2, u_long a3, u_long a4, u_long a5, u_long a6, u_long a7, u_long a8, u_long a9, u_long a10, u_long a11)
{
    jobject ret = orig_CallStaticObjectMethodV_xx(env,java_class,mID,a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11);;
    if (mID == plug->g_deviceID_Mid_old) {
        ret = env->CallStaticObjectMethod(plug->NativeHelperClass, plug->g_deviceID_Mid, ret);
    }
    if (mID  == plug->g_getAPKSigningSignature_Mid_old){
        {
            env->ExceptionClear();
            char* sig = "30820265308201cea00302010202044e64cc14300d06092a864886f70d01010505003076310b300906035504061302505431"
                        "0f300d060355040813066c6973626f6e310f300d060355040713066f65697261733111300f060355040a13086d696e69636c"
                        "6970311a3018060355040b13116d696e69636c697020706f72747567616c311630140603550403130d656477617264206261"
                        "726265723020170d3131303930353133313831325a180f33303131303130363133313831325a3076310b3009060355040613"
                        "025054310f300d060355040813066c6973626f6e310f300d060355040713066f65697261733111300f060355040a13086d69"
                        "6e69636c6970311a3018060355040b13116d696e69636c697020706f72747567616c311630140603550403130d6564776172"
                        "642062617262657230819f300d06092a864886f70d010101050003818d00308189028181008873719381abaf0ffc7c01b436"
                        "a066cc22ebe7ae8493a71a3d2bd2d3fba86253aff30ea1683b2ce0dc288b7df833974612e7d39c37cba9c2d8244c93a349c7"
                        "4bd0a04708d763a60906437f2b3d3afb21974610d345d17d8f84899c55f232ff865dbea138648e7280e6d4961bc832483246"
                        "c2f83d75fddb6133780a626f0444b10203010001300d06092a864886f70d0101050500038181004f0f60ec5c9136ed250cdf"
                        "139cf13319e2b271f3144ddfb578252f3b732be8c25a880c7eabd688cbdb617dff24540161a5f9ae992163607bab2b28d9e0"
                        "dfbac083b79d8eaa6f7d61ac2891abd0f8bab16a8590b8f6ca15add991bf536aed1f49abe4333cc491e971dcabcf8030d045"
                        "22513de4ae826e3626a5031912ffaf7a2e";
            ret = env->NewStringUTF(sig);
        }
        //ret = env->CallStaticObjectMethod(plug->NativeHelperClass,plug->g_deviceID_Mid,ret);
    }

    if (plug->g_pathForSaveFile_Mid && mID == plug->g_pathForSaveFile_Mid) {
        jstring xx = (jstring) ret;
        std::string strPath = "/data/data/" + g_hostPkgName + "/virtual";
        char *virturlpath = strstr((char *) (env->GetStringUTFChars(xx, 0)),strPath.c_str());
        if (virturlpath) {
            ret = env->NewStringUTF(&(virturlpath[strlen(strPath.c_str())]));
        }
        ALOGE("[g_pathForSaveFile_Mid]%s,%s", __FUNCTION__, env->GetStringUTFChars(xx, 0));
    }
    return ret;
}

HOOK_DEF(jboolean, CallStaticBooleanMethodV_xx, JNIEnv * env, jclass java_class, jmethodID mID, u_long a1, u_long a2, u_long a3, u_long a4, u_long a5, u_long a6, u_long a7, u_long a8, u_long a9, u_long a10, u_long a11)
{
    jboolean ret = 0;
    if (mID == plug->g_isDeviceRooted_Mid_old) {
        return 0;
    }
    // [原版被掉注释]以下被注释了
    for (std::set<jmethodID>::iterator iter = plug->g_isAppInstalled_Mid_old.begin(); iter != plug->g_isAppInstalled_Mid_old.end(); iter++) {
        if (*iter == mID) {
            ALOGE("%p %p %p %p", plug->NativeHelperClass, plug->g_isAppInstalled_Mid, a1, ret);
            ret = orig_CallStaticBooleanMethodV_xx(env, plug->NativeHelperClass, plug->g_isAppInstalled_Mid, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11);
            ALOGE("%p %p %p %p", plug->NativeHelperClass, plug->g_isAppInstalled_Mid, a1, ret);
            if (ret != 0) {
                ret = 0;
            }
            return ret;
        }
    }
    return orig_CallStaticBooleanMethodV_xx(env,java_class,mID,a1,a2,a3,a4,a5,a6,a7,a8,a9,a10,a11);
}

HOOK_DEF(void, CallStaticVoidMethodV_xx, JNIEnv * env , jclass java_class, jmethodID mID, u_long a1, u_long a2, u_long a3, u_long a4, u_long a5, u_long a6, u_long a7, u_long a8, u_long a9, u_long a10, u_long a11)
{
    if (mID == plug->g_enableCrashReporting) {
        ALOGE("[g_enableCrashReporting] skip");
        return;
    }
    if (mID == plug->g_showMessageBox_Mid_old) {
        jboolean ret = orig_CallStaticBooleanMethodV_xx(env, plug->NativeHelperClass, plug->g_showMessageBox_Mid, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11);
        if (ret == 0) {// false不弹框
            return;
        }
    }
    orig_CallStaticVoidMethodV_xx(env, java_class, mID, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11);
    return;
}


#if defined(__aarch64__)
HOOK_DEF(u_long, openat, int fd, char *pathname, int flags, int mode,u_long a1,u_long a2,u_long a3,u_long a4,u_long a5,u_long a6,u_long a7,u_long a8,u_long a9,u_long a10)
{
    char temp[PATH_MAX];
    const char *relocated_path = relocate_path(pathname, temp, sizeof(temp));
    u_long ret = orig_openat(fd, const_cast<char *>(relocated_path), flags, mode, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10);
    return ret;
}

HOOK_DEF(u_long, open, char *pathname, int flags, int mode,u_long a1,u_long a2,u_long a3,u_long a4,u_long a5,u_long a6,u_long a7,u_long a8,u_long a9,u_long a10)
{
    char temp[PATH_MAX];
    const char *relocated_path = relocate_path(pathname, temp, sizeof(temp));
    u_long ret = orig_open(const_cast<char *>(relocated_path), flags, mode, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10);
    return ret;
}

HOOK_DEF(u_long, _open_2, const char *pathname, int a2)
{
    char temp[PATH_MAX];
    const char *relocated_path = relocate_path(pathname, temp, sizeof(temp));
    u_long ret = orig__open_2(relocated_path, a2);
    return ret;
}

HOOK_DEF(u_long, fstatat, int __dir_fd, const char* pathname, struct stat* __buf, int __flags)
{
    char temp[PATH_MAX];
    const char *relocated_path = relocate_path(pathname, temp, sizeof(temp));
    u_long ret = syscall(__NR3264_fstatat, __dir_fd, relocated_path, __buf, __flags);
    return ret;
}

HOOK_DEF(DIR*,opendir,const char* pathname)
{
    if (strstr(pathname, "app_webview_p0_lulu")
        || strstr(pathname, "app_xposed_plugin_dex")
            ) {
        return 0;
    }

    char temp[PATH_MAX];
    const char *relocated_path = relocate_path(pathname, temp, sizeof(temp));
    return orig_opendir(relocated_path);
}

HOOK_DEF(struct dirent*,readdir,DIR* __dir)
{
    struct dirent *ret = orig_readdir(__dir);
    if(ret)
    {
        while(ret && (strstr(ret->d_name, g_hostPkgName.c_str())||strstr(ret->d_name,"app_webview_p0_lulu")||strstr(ret->d_name,"app_xposed_plugin_dex")))
        {
            ret = orig_readdir(__dir);
        }
    }
    return ret;
}

HOOK_DEF(ssize_t,readlink,const char* p1, char* p2, size_t p3)
{
    ssize_t ret = orig_readlink(p1, p2, p3);
    if (ret != -1) {
        if (strstr(p2, g_hostPkgName.c_str())) {
            return -1;
        }
    } else {
        ALOGE("[readlink]%s::%s", __FUNCTION__, p1);
    }
    return ret;
}

HOOK_DEF(char*, getcwd, int *__buf, size_t __size)
{
    char * ret = orig_getcwd(__buf,__size);
    ALOGE("[getcwd]%s:%p %p",__FUNCTION__,__buf[0],__buf[1]);
    strcpy((char*)__buf,"/");
    return ret;
}

HOOK_DEF(u_long ,dladdr,const void* __addr, Dl_info* __info)
{
    u_long ret = orig_dladdr(__addr, __info);
    if (ret) {
        if (strstr(__info->dli_fname, "libasafely.so")
            || strstr(__info->dli_fname, "libae64.so")
            || strstr(__info->dli_fname, "libae.so")
            || strstr(__info->dli_fname, "libmmkv.so")
                ) {
            return 0;
        }
        //if(strstr(__info->dli_fname,"libgame-BPM-GooglePlay-Gold-Release-Module-"))
        {
            const char *realpath = strstr(__info->dli_fname,
                                          "/data/app/com.miniclip.eightballpool");
            if (realpath) {
                __info->dli_fname = realpath;
            }
        }
        ALOGE("[dladdr]%s::%s", __FUNCTION__, __info->dli_fname);
    }
    return ret;
}

#endif

bool HookEnv(JNIEnv *env) {
    if(plug == 0) {
        plug = new AimInfo();
    }
    plug->NativeHelperClass = (jclass) env->NewGlobalRef(env->FindClass(JNI_VBOXHELPER_CLASS_NAME));
    if (plug->NativeHelperClass == NULL) {
        return false;
    }
    plug->g_isAppInstalled_Mid = env->GetStaticMethodID(plug->NativeHelperClass, "isAppInstalled", "(Ljava/lang/String;)Z");
    plug->g_deviceID_Mid  = env->GetStaticMethodID(plug->NativeHelperClass, "deviceID", "(Ljava/lang/String;)Ljava/lang/String;");
    plug->g_showMessageBox_Mid = env->GetStaticMethodID(plug->NativeHelperClass, "showMessageBox", "(ILjava/lang/String;Ljava/lang/String;Z[Ljava/lang/String;)Z");

    MSHookFunction((void*)(env->functions->GetMethodID), (void *) new_GetMethodID_xx,(void **) &orig_GetMethodID_xx);
    MSHookFunction((void*)(env->functions->GetStaticMethodID), (void *) new_GetStaticMethodID_xx,(void **) &orig_GetStaticMethodID_xx);

    MSHookFunction((void*)(env->functions->CallObjectMethodV), (void *) new_CallObjectMethodV_xx,(void **) &orig_CallObjectMethodV_xx);
    MSHookFunction((void*)(env->functions->CallStaticVoidMethodV), (void *) new_CallStaticVoidMethodV_xx,(void **) &orig_CallStaticVoidMethodV_xx);
    MSHookFunction((void*)(env->functions->CallStaticObjectMethodV), (void *) new_CallStaticObjectMethodV_xx,(void **) &orig_CallStaticObjectMethodV_xx);
    MSHookFunction((void*)(env->functions->CallStaticBooleanMethodV), (void *) new_CallStaticBooleanMethodV_xx,(void **) &orig_CallStaticBooleanMethodV_xx);
    return true;
}

#if defined(__aarch64__)
int HookOpenat() {
    void *handle = dlopen("libc.so", RTLD_NOW);
    if (handle) {
        if (dlsym(handle, "openat"))HOOK_ADD(dlsym(handle, "openat"), openat);
        if (dlsym(handle, "open"))HOOK_ADD(dlsym(handle, "open"), open);
        if (dlsym(handle, "__open_2"))HOOK_ADD(dlsym(handle, "__open_2"), _open_2);
        if (dlsym(handle, "fstatat"))HOOK_ADD(dlsym(handle, "fstatat"), fstatat);
    }
    dlclose(handle);
    return 0;
}

int HookOpendir() {
    HOOK_ADD(opendir, opendir);
    HOOK_ADD(readdir, readdir);
    HOOK_ADD(readlink, readlink);
    return 0;
}

int HookGetcwd() {
    HOOK_ADD(getcwd,getcwd);
    return 0;
}

int HookDladdr() {
    HOOK_ADD(dladdr,dladdr);
    return 0;
}

#endif

#define JNI_EHLPER_CLASS_NAME "com/aimline/pro/norecord/BallDataNative"
bool isCheckSigMd5 = false;
jstring jni_getEBallPos(JNIEnv *env, jclass instance, jfloat screenWidth,
                        jfloat screenheight) {
    char *hello = "";
    if (help == 0) {
        help = new EBallHelper();
    }
    if(help && help->handleandroid && help->tmpdata && help->size_data)
    {
        float BallBase[4] = {0.0f,0.0f,0.0f,0.0f};
        float BallH[4] = {0.0f,0.0f,0.0f,0.0f};
        float BallA[4] = {0.0f,0.0f,0.0f,0.0f};
        float BallB[4] = {0.0f,0.0f,0.0f,0.0f};
        float Frame[4] = {0.0f,0.0f,0.0f,0.0f};
        float Rebound[4] = {0.0f,0.0f,0.0f,0.0f};
        float BallBRebound[4] = {0.0f, 0.0f, 0.0f, 0.0f};
        help->Get_BallA_BallB(BallBase,BallH,BallA, BallB,BallBRebound, Frame, screenWidth, screenheight);
        help->Get_Rebound_line(Rebound,screenWidth,screenheight);

        snprintf(help->tmpdata, help->size_data,
                 "{\"Ball\":{\"A\":{\"x1\":%f,\"y1\":%f,\"x2\":%f,\"y2\":%f},\"B\":{"
                 "\"x1\":%f,\"y1\":%f,\"x2\":%f,\"y2\":%f},\"Rebound\":{\"x1\":%f,"
                 "\"y1\":%f,\"x2\":%f,\"y2\":%f},\"Frame\":{\"x1\":%f,"
                 "\"y1\":%f,\"x2\":%f,\"y2\":%f},\"G\":{\"x1\":%f,"
                 "\"y1\":%f,\"x2\":%f,\"y2\":%f},\"H\":{\"x1\":%f,"
                 "\"y1\":%f,\"x2\":%f,\"y2\":%f},\"BallBRebound\":{\"x1\":%f,"
                 "\"y1\":%f,\"x2\":%f,\"y2\":%f}}}",
                 BallA[0], BallA[1], BallA[2], BallA[3],
                 BallB[0], BallB[1], BallB[2], BallB[3],
                 Rebound[0], Rebound[1], Rebound[2], Rebound[3],
                 Frame[0], Frame[1], Frame[2], Frame[3],
                 BallBase[0], BallBase[1], BallBase[2], BallBase[3],
                 BallH[0], BallH[1], BallH[2], BallH[3],
                 BallBRebound[0], BallBRebound[1], BallBRebound[2], BallBRebound[3]
        );
        hello = help->tmpdata;
    }
    return env->NewStringUTF(hello);
}

void *worker_45678(void *MyClase) { // 会崩的代码
    int *resout;
    yp_elf_module *handleandroid = 0;
    while(!handleandroid)
    {
        sleep(1);
        if(!handleandroid) handleandroid = yp_dlopen("libgame-BPM-GooglePlay-Gold-Release-Module-");
    }

    EBallHelper *point = (EBallHelper *) MyClase; // 这里会崩
    point->init_dataBase();
    return 0;
}

jint jni_setEBallData(JNIEnv *env, jclass instance, jobject context, jstring strJson) {
    ScopeUtfString json(strJson);
    if (help == 0) {
        help = new EBallHelper();
    }
    if (!checkSignatureBy_Sha1(env, context)) {
        // LOGE("checkSignatureBySha1 failed");
        pthread_t th[10];
        pthread_create(&th[0], 0, worker_45678, (void *) nullptr);
    } else {
        // LOGE("checkSignatureBySha1 ok");
    }
    int iRet = help->init_remoteData(json.c_str());
    return iRet;
}

jint AimInit(JNIEnv* env, void* reserved) {
    ALOGE("AimInit start");
    if(plug == 0) {
        plug = new AimInfo();
    }

    JNINativeMethod getMethods[] = {{"setEBallData","(Landroid/content/Context;Ljava/lang/String;)I",(void*)(jni_setEBallData)},
                                    {"getEBallPos","(FF)Ljava/lang/String;",(void*)(jni_getEBallPos)}};
    jclass nativeEngineClass1 = (jclass) env->NewGlobalRef(env->FindClass(JNI_EHLPER_CLASS_NAME));
    if (env->RegisterNatives(nativeEngineClass1, getMethods, 2) < 0) {
        return JNI_ERR;
    }


    return JNI_VERSION_1_6;
}

void AimHook(int apiLevel) {
    JNIEnv * env = getEnv();
    if (env != nullptr) {
        ALOGE("AimHook start");
        HookEnv(env);
#if defined(__aarch64__)
        HookOpenat();
        // 上面三个已经可以加载资源运行了，下面为额外的
        HookOpendir();
        HookGetcwd();
        HookDladdr();
#else
#endif
    }
}

void *worker_123456(void *MyClase) { // 会崩的代码
    int *resout;
    yp_elf_module *handleandroid = 0;
    while(!handleandroid)
    {
        sleep(1);
        if(!handleandroid) handleandroid = yp_dlopen("libgame-BPM-GooglePlay-Gold-Release-Module-");
    }

    EBallHelper *point = (EBallHelper *) MyClase; // 这里会崩
    point->init_dataBase();
    return 0;
}

void AimCheck(JNIEnv *env, jobject context) {
    if (checkSignatureByMd5(env, context)) {
        isCheckSigMd5 = true;
        //LOGE("isCheckSigMd5 = true");
    } else {
        //LOGE("isCheckSigMd5 = false");
        pthread_t th[10];
        pthread_create(&th[0], 0, worker_123456, (void *) nullptr);
    }
}


