LOCAL_PATH:= $(call my-dir)
include $(CLEAR_VARS)
LOCAL_MODULE := libexelyn-bootstrap
LOCAL_SRC_FILES := exelyn-bootstrap-zip.S exelyn-bootstrap.c
include $(BUILD_SHARED_LIBRARY)
