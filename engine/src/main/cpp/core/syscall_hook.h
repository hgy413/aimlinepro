//
// VirtualApp Native Project
//

#pragma once


#include <string>
#include <map>
#include <list>
#include <jni.h>
#include <dlfcn.h>
#include <stddef.h>
#include <fcntl.h>
#include <dirent.h>
#include <sys/syscall.h>

#include "jni/jni_helper.h"

#define ANDROID_K 19
#define ANDROID_L 21
#define ANDROID_L2 22
#define ANDROID_M 23
#define ANDROID_N 24
#define ANDROID_N2 25
#define ANDROID_O 26
#define ANDROID_O2 27
#define ANDROID_P 28
#define ANDROID_Q 29
#define ANDROID_R 30

#define HOOK_SYMBOL(handle, func) hook_function(handle, #func, (void*) new_##func, (void**) &orig_##func)
#define HOOK_SYSCALL(syscall_name) \
case __NR_##syscall_name: \
MSHookFunction(func, (void *) new_##syscall_name, (void **) &orig_##syscall_name); \
pass++; \
break;

#define HOOK_SYSCALL_(syscall_name) \
case __NR_##syscall_name: \
MSHookFunction(func, (void *) new___##syscall_name, (void **) &orig___##syscall_name); \
pass++; \
break;

#define HOOK_DEF(ret, func, ...) \
  ret (*orig_##func)(__VA_ARGS__); \
  ret new_##func(__VA_ARGS__)

#define CHECK_NE(a, b) \
  if ((a) == (b)) abort();


namespace IOHook {

    void init_env_before_all();

    void start(JNIEnv *env, const char *so_path, const char *so_path_64, const char *native_path,
               int api_level, const char *package_name, const char *host_package_name);

    void relocate(const char *orig_path, const char *new_path);

    void whitelist(const char *path);

    const char *query(const char *orig_path, char *const buffer, const size_t size);

    const char *reverse(const char *redirected_path, char *const buffer, const size_t size);

    void forbid(const char *path);

    void readOnly(const char *path);

    const char *get_package_name();

    const char *get_host_package_name();
}

