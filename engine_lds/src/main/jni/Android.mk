LOCAL_PATH := $(call my-dir)
MAIN_LOCAL_PATH := $(call my-dir)
include $(CLEAR_VARS)

ifeq ($(TARGET_ARCH_ABI),arm64-v8a)
LOCAL_MODULE := aepro64
LOCAL_CFLAGS := -DCORE_SO_NAME=\"libalpro64.so\"
else
LOCAL_MODULE := aepro
LOCAL_CFLAGS := -DCORE_SO_NAME=\"libalpro.so\"
endif

LOCAL_CFLAGS += -Wno-error=format-security -fpermissive -O2
LOCAL_CFLAGS += -DLOG_TAG=\"VA++\"
LOCAL_CFLAGS += -fno-rtti -fno-exceptions
LOCAL_CPPFLAGS += -std=c++11

APP_CPPFLAGS += -fno-rtti -fvisibility=hidden
APP_CFLAGS   += -fno-rtti -fvisibility=hidden

LOCAL_C_INCLUDES += $(MAIN_LOCAL_PATH)
LOCAL_C_INCLUDES += $(MAIN_LOCAL_PATH)/Foundation
LOCAL_C_INCLUDES += $(MAIN_LOCAL_PATH)/Jni

LOCAL_SRC_FILES := Jni/VAJni.cpp \
                   Jni/cJSON.cpp \
                   Jni/memInfo.cpp \
                   Jni/yp_dlfunc.cpp \
                   Jni/EBallHelper.cpp \
                   Jni/Aim.cpp \
                   Jni/AimInfo.cpp \
				   Jni/Helper.cpp \
				   Foundation/syscall/BinarySyscallFinder.cpp \
				   Foundation/fake_dlfcn.cpp \
				   Foundation/canonicalize_md.c \
				   Foundation/MapsRedirector.cpp \
				   Foundation/IORelocator.cpp \
				   Foundation/VMHook.cpp \
				   Foundation/Symbol.cpp \
				   Foundation/SandboxFs.cpp \
				   Substrate/hde64.c \
                   Substrate/SubstrateDebug.cpp \
                   Substrate/SubstrateHook.cpp \
                   Substrate/SubstratePosixMemory.cpp \
                   Substrate/And64InlineHook.cpp

LOCAL_LDLIBS := -llog -latomic

include $(BUILD_SHARED_LIBRARY)