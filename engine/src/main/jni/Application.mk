APP_ABI := arm64-v8a,armeabi-v7a
APP_PLATFORM := android-23
APP_STL := c++_static
APP_OPTIM := release

APP_CPPFLAGS += -fno-rtti -fvisibility=hidden
APP_CFLAGS   += -fno-rtti -fvisibility=hidden

VA_ROOT          := $(call my-dir)
NDK_MODULE_PATH  := $(NDK_MODULE_PATH):$(VA_ROOT)