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
        jni/jni_helper.cpp
        jni/jni.cpp
        core/syscall/syscall_search.cpp
        core/fake_dlfcn.cpp
        core/path_utils.c
        core/fake_maps.cpp
        core/syscall_hook.cpp
        core/java_hook.cpp
        core/symbol.cpp
        core/vfs.cpp
        substrate/hde64.c
        substrate/SubstrateDebug.cpp
        substrate/SubstrateHook.cpp
        substrate/SubstratePosixMemory.cpp
        substrate/And64InlineHook.cpp

        Jni/Aim.cpp
        Jni/AimInfo.cpp
        Jni/Sig.cpp
        Jni/SigSha1.cpp

        Jni/EBallHelper.cpp

        Jni/cJSON.cpp
        Jni/memInfo.cpp
        Jni/yp_dlfunc.cpp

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

find_library(liblog log)

target_link_libraries(${LIBRARY_NAME} ${liblog})