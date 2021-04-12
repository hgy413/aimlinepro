cmake_minimum_required(VERSION 3.4.1)


if (${CMAKE_ANDROID_ARCH_ABI} STREQUAL "arm64-v8a")
    set(LIBRARY_NAME "alpro64")
else ()
    set(LIBRARY_NAME "alpro")
endif ()

add_definitions("-DCORE_SO_NAME=\"lib${LIBRARY_NAME}.so\"")


include_directories(.
                    ./Foundation
                    ./Jni
                    ./Substrate)
set(CMAKE_ANDROID_STL_TYPE c++_static)
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -std=c++11")

add_library(
        ${LIBRARY_NAME}
        SHARED
        Jni/VAJni.cpp
        Jni/Helper.cpp
        Jni/cJSON.cpp
        Jni/memInfo.cpp
        Jni/yp_dlfunc.cpp
        Jni/EBallHelper.cpp
        Jni/Aim.cpp
        Jni/AimInfo.cpp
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
)

find_library(log-lib log)

target_link_libraries(${LIBRARY_NAME} ${log-lib})