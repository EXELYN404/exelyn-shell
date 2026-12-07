LOCAL_PATH:= $(call my-dir)
include $(CLEAR_VARS)
LOCAL_MODULE:= libexelyn
LOCAL_SRC_FILES:= exelyn.c
include $(BUILD_SHARED_LIBRARY)
