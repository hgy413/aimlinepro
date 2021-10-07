cmake_minimum_required(VERSION 3.4.1)


if (${CMAKE_ANDROID_ARCH_ABI} STREQUAL "arm64-v8a")
    set(LIBRARY_NAME "alpro64")
else ()
    set(LIBRARY_NAME "alpro")
endif ()

add_definitions("-DCORE_SO_NAME=\"lib${LIBRARY_NAME}.so\"")


include_directories(.)
include_directories(hashlibrary)
set(CMAKE_ANDROID_STL_TYPE c++_static)
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -std=c++11")
set(CMAKE_C_VISIBILITY_PRESET hidden)
set(CMAKE_CXX_VISIBILITY_PRESET hidden)

add_library(
        ${LIBRARY_NAME}
        SHARED
        Jni/VAJni.cpp
        Jni/Sig.cpp
        Jni/SigSha1.cpp
        Jni/Helper.cpp
        Jni/Aim.cpp
        Jni/AimInfo.cpp
        Jni/cJSON.cpp
        Jni/memInfo.cpp
        Jni/yp_dlfunc.cpp
        Jni/EBallHelper.cpp
        Foundation/syscall/BinarySyscallFinder.cpp
        Foundation/fake_dlfcn.cpp
        Foundation/canonicalize_md.c
        Foundation/MapsRedirector.cpp
        Foundation/IORelocator.cpp
        Foundation/VMHook.cpp
        Foundation/Symbol.cpp
        Foundation/SandboxFs.cpp
        Substrate/hde64.c
        Substrate/SubstrateDebug.cpp
        Substrate/SubstrateHook.cpp
        Substrate/SubstratePosixMemory.cpp
        Substrate/And64InlineHook.cpp
        hashlibrary/crc32.cpp
        hashlibrary/digest.cpp
        hashlibrary/keccak.cpp
        hashlibrary/md5.cpp
        hashlibrary/sha1.cpp
        hashlibrary/sha3.cpp
        hashlibrary/sha256.cpp
        aes/aes256.cpp
        aes/crypt.cpp
)

find_library(log-lib log)

target_link_libraries(${LIBRARY_NAME} ${log-lib})