package com.exelyn.shell.shared.exelyn;

import android.annotation.SuppressLint;
import android.content.Intent;

import com.exelyn.shell.shared.shell.command.ExecutionCommand;
import com.exelyn.shell.shared.shell.command.ExecutionCommand.Runner;

import java.io.File;
import java.util.Arrays;
import java.util.Formatter;
import java.util.List;

/*
 * Version: v0.53.0
 * SPDX-License-Identifier: MIT
 *
 * Changelog
 *
 * - 0.1.0 (2021-03-08)
 *      - Initial Release.
 *
 * - 0.2.0 (2021-03-11)
 *      - Added `_DIR` and `_FILE` substrings to paths.
 *      - Added `INTERNAL_PRIVATE_APP_DATA_DIR*`, `EXELYN_CACHE_DIR*`, `EXELYN_DATABASES_DIR*`,
 *          `EXELYN_SHARED_PREFERENCES_DIR*`, `EXELYN_BIN_PREFIX_DIR*`, `EXELYN_ETC_DIR*`,
 *          `EXELYN_INCLUDE_DIR*`, `EXELYN_LIB_DIR*`, `EXELYN_LIBEXEC_DIR*`, `EXELYN_SHARE_DIR*`,
 *          `EXELYN_TMP_DIR*`, `EXELYN_VAR_DIR*`, `EXELYN_STAGING_PREFIX_DIR*`,
 *          `EXELYN_STORAGE_HOME_DIR*`, `EXELYN_DEFAULT_PREFERENCES_FILE_BASENAME*`,
 *          `EXELYN_DEFAULT_PREFERENCES_FILE`.
 *      - Renamed `DATA_HOME_PATH` to `EXELYN_DATA_HOME_DIR_PATH`.
 *      - Renamed `CONFIG_HOME_PATH` to `EXELYN_CONFIG_HOME_DIR_PATH`.
 *      - Updated javadocs and spacing.
 *
 * - 0.3.0 (2021-03-12)
 *      - Remove `EXELYN_CACHE_DIR_PATH*`, `EXELYN_DATABASES_DIR_PATH*`,
 *          `EXELYN_SHARED_PREFERENCES_DIR_PATH*` since they may not be consistent on all devices.
 *      - Renamed `EXELYN_DEFAULT_PREFERENCES_FILE_BASENAME` to
 *          `EXELYN_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`. This should be used for
 *           accessing shared preferences between Exelyn app and its plugins if ever needed by first
 *           getting shared package context with {@link Context.createPackageContext(String,int}).
 *
 * - 0.4.0 (2021-03-16)
 *      - Added `BROADCAST_EXELYN_OPENED`,
 *          `EXELYN_API_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`
 *          `EXELYN_BOOT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`,
 *          `EXELYN_FLOAT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`,
 *          `EXELYN_STYLING_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`,
 *          `EXELYN_TASKER_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`,
 *          `EXELYN_WIDGET_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION`.
 *
 * - 0.5.0 (2021-03-16)
 *      - Renamed "Exelyn Plugin app" labels to "Exelyn:Tasker app".
 *
 * - 0.6.0 (2021-03-16)
 *      - Added `EXELYN_FILE_SHARE_URI_AUTHORITY`.
 *
 * - 0.7.0 (2021-03-17)
 *      - Fixed javadocs.
 *
 * - 0.8.0 (2021-03-18)
 *      - Fixed Intent extra types javadocs.
 *      - Added following to `EXELYN_SERVICE`:
 *          `EXTRA_PENDING_INTENT`, `EXTRA_RESULT_BUNDLE`,
 *          `EXTRA_STDOUT`, `EXTRA_STDERR`, `EXTRA_EXIT_CODE`,
 *          `EXTRA_ERR`, `EXTRA_ERRMSG`.
 *
 * - 0.9.0 (2021-03-18)
 *      - Fixed javadocs.
 *
 * - 0.10.0 (2021-03-19)
 *      - Added following to `EXELYN_SERVICE`:
 *          `EXTRA_SESSION_ACTION`,
 *          `VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_OPEN_ACTIVITY`,
 *          `VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_OPEN_ACTIVITY`,
 *          `VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_DONT_OPEN_ACTIVITY`
 *          `VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_DONT_OPEN_ACTIVITY`.
 *      - Added following to `RUN_COMMAND_SERVICE`:
 *          `EXTRA_SESSION_ACTION`.
 *
 * - 0.11.0 (2021-03-24)
 *      - Added following to `EXELYN_SERVICE`:
 *          `EXTRA_COMMAND_LABEL`, `EXTRA_COMMAND_DESCRIPTION`, `EXTRA_COMMAND_HELP`, `EXTRA_PLUGIN_API_HELP`.
 *      - Added following to `RUN_COMMAND_SERVICE`:
 *          `EXTRA_COMMAND_LABEL`, `EXTRA_COMMAND_DESCRIPTION`, `EXTRA_COMMAND_HELP`.
 *      - Updated `RESULT_BUNDLE` related extras with `PLUGIN_RESULT_BUNDLE` prefixes.
 *
 * - 0.12.0 (2021-03-25)
 *      - Added following to `EXELYN_SERVICE`:
 *          `EXTRA_PLUGIN_RESULT_BUNDLE_STDOUT_ORIGINAL_LENGTH`,
 *          `EXTRA_PLUGIN_RESULT_BUNDLE_STDERR_ORIGINAL_LENGTH`.
 *
 * - 0.13.0 (2021-03-25)
 *      - Added following to `RUN_COMMAND_SERVICE`:
 *          `EXTRA_PENDING_INTENT`.
 *
 * - 0.14.0 (2021-03-25)
 *      - Added `FDROID_PACKAGES_BASE_URL`,
 *          `EXELYN_GITHUB_ORGANIZATION_NAME`, `EXELYN_GITHUB_ORGANIZATION_URL`,
 *          `EXELYN_GITHUB_REPO_NAME`, `EXELYN_GITHUB_REPO_URL`, `EXELYN_FDROID_PACKAGE_URL`,
 *          `EXELYN_API_GITHUB_REPO_NAME`,`EXELYN_API_GITHUB_REPO_URL`, `EXELYN_API_FDROID_PACKAGE_URL`,
 *          `EXELYN_BOOT_GITHUB_REPO_NAME`, `EXELYN_BOOT_GITHUB_REPO_URL`, `EXELYN_BOOT_FDROID_PACKAGE_URL`,
 *          `EXELYN_FLOAT_GITHUB_REPO_NAME`, `EXELYN_FLOAT_GITHUB_REPO_URL`, `EXELYN_FLOAT_FDROID_PACKAGE_URL`,
 *          `EXELYN_STYLING_GITHUB_REPO_NAME`, `EXELYN_STYLING_GITHUB_REPO_URL`, `EXELYN_STYLING_FDROID_PACKAGE_URL`,
 *          `EXELYN_TASKER_GITHUB_REPO_NAME`, `EXELYN_TASKER_GITHUB_REPO_URL`, `EXELYN_TASKER_FDROID_PACKAGE_URL`,
 *          `EXELYN_WIDGET_GITHUB_REPO_NAME`, `EXELYN_WIDGET_GITHUB_REPO_URL` `EXELYN_WIDGET_FDROID_PACKAGE_URL`.
 *
 * - 0.15.0 (2021-04-06)
 *      - Fixed some variables that had `PREFIX_` substring missing in their name.
 *      - Added `EXELYN_CRASH_LOG_FILE_PATH`, `EXELYN_CRASH_LOG_BACKUP_FILE_PATH`,
 *          `EXELYN_GITHUB_ISSUES_REPO_URL`, `EXELYN_API_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_BOOT_GITHUB_ISSUES_REPO_URL`, `EXELYN_FLOAT_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_STYLING_GITHUB_ISSUES_REPO_URL`, `EXELYN_TASKER_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_WIDGET_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_GITHUB_WIKI_REPO_URL`, `EXELYN_PACKAGES_GITHUB_WIKI_REPO_URL`,
 *          `EXELYN_PACKAGES_GITHUB_REPO_NAME`, `EXELYN_PACKAGES_GITHUB_REPO_URL`, `EXELYN_PACKAGES_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_GAME_PACKAGES_GITHUB_REPO_NAME`, `EXELYN_GAME_PACKAGES_GITHUB_REPO_URL`, `EXELYN_GAME_PACKAGES_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_SCIENCE_PACKAGES_GITHUB_REPO_NAME`, `EXELYN_SCIENCE_PACKAGES_GITHUB_REPO_URL`, `EXELYN_SCIENCE_PACKAGES_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_ROOT_PACKAGES_GITHUB_REPO_NAME`, `EXELYN_ROOT_PACKAGES_GITHUB_REPO_URL`, `EXELYN_ROOT_PACKAGES_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_UNSTABLE_PACKAGES_GITHUB_REPO_NAME`, `EXELYN_UNSTABLE_PACKAGES_GITHUB_REPO_URL`, `EXELYN_UNSTABLE_PACKAGES_GITHUB_ISSUES_REPO_URL`,
 *          `EXELYN_X11_PACKAGES_GITHUB_REPO_NAME`, `EXELYN_X11_PACKAGES_GITHUB_REPO_URL`, `EXELYN_X11_PACKAGES_GITHUB_ISSUES_REPO_URL`.
 *      - Added following to `RUN_COMMAND_SERVICE`:
 *          `RUN_COMMAND_API_HELP_URL`.
 *
 * - 0.16.0 (2021-04-06)
 *      - Added `EXELYN_SUPPORT_EMAIL`, `EXELYN_SUPPORT_EMAIL_URL`, `EXELYN_SUPPORT_EMAIL_MAILTO_URL`,
 *          `EXELYN_REDDIT_SUBREDDIT`, `EXELYN_REDDIT_SUBREDDIT_URL`.
 *      - The `EXELYN_SUPPORT_EMAIL_URL` value must be fixed later when email has been set up.
 *
 * - 0.17.0 (2021-04-07)
 *      - Added `EXELYN_APP_NOTIFICATION_CHANNEL_ID`, `EXELYN_APP_NOTIFICATION_CHANNEL_NAME`, `EXELYN_APP_NOTIFICATION_ID`,
 *          `EXELYN_RUN_COMMAND_NOTIFICATION_CHANNEL_ID`, `EXELYN_RUN_COMMAND_NOTIFICATION_CHANNEL_NAME`, `EXELYN_RUN_COMMAND_NOTIFICATION_ID`,
 *          `EXELYN_PLUGIN_COMMAND_ERRORS_NOTIFICATION_CHANNEL_ID`, `EXELYN_PLUGIN_COMMAND_ERRORS_NOTIFICATION_CHANNEL_NAME`,
 *          `EXELYN_CRASH_REPORTS_NOTIFICATION_CHANNEL_ID`, `EXELYN_CRASH_REPORTS_NOTIFICATION_CHANNEL_NAME`.
 *      - Updated javadocs.
 *
 * - 0.18.0 (2021-04-11)
 *      - Updated `EXELYN_SUPPORT_EMAIL_URL` to a valid email.
 *      - Removed `EXELYN_SUPPORT_EMAIL`.
 *
 * - 0.19.0 (2021-04-12)
 *      - Added `EXELYN_ACTIVITY.ACTION_REQUEST_PERMISSIONS`.
 *      - Added `EXELYN_SERVICE.EXTRA_STDIN`.
 *      - Added `RUN_COMMAND_SERVICE.EXTRA_STDIN`.
 *      - Deprecated `EXELYN_ACTIVITY.EXTRA_RELOAD_STYLE`.
 *
 * - 0.20.0 (2021-05-13)
 *      - Added `EXELYN_WIKI`, `EXELYN_WIKI_URL`, `EXELYN_PLUGIN_APP_NAMES_LIST`, `EXELYN_PLUGIN_APP_PACKAGE_NAMES_LIST`.
 *      - Added `EXELYN_SETTINGS_ACTIVITY_NAME`.
 *
 * - 0.21.0 (2021-05-13)
 *      - Added `APK_RELEASE_FDROID`, `APK_RELEASE_FDROID_SIGNING_CERTIFICATE_SHA256_DIGEST`,
 *          `APK_RELEASE_GITHUB_DEBUG_BUILD`, `APK_RELEASE_GITHUB_DEBUG_BUILD_SIGNING_CERTIFICATE_SHA256_DIGEST`,
 *          `APK_RELEASE_GOOGLE_PLAYSTORE`, `APK_RELEASE_GOOGLE_PLAYSTORE_SIGNING_CERTIFICATE_SHA256_DIGEST`.
 *
 * - 0.22.0 (2021-05-13)
 *      - Added `EXELYN_DONATE_URL`.
 *
 * - 0.23.0 (2021-06-12)
 *      - Rename `INTERNAL_PRIVATE_APP_DATA_DIR_PATH` to `EXELYN_INTERNAL_PRIVATE_APP_DATA_DIR_PATH`.
 *
 * - 0.24.0 (2021-06-27)
 *      - Add `COMMA_NORMAL`, `COMMA_ALTERNATIVE`.
 *      - Added following to `EXELYN_APP.EXELYN_SERVICE`:
 *          `EXTRA_RESULT_DIRECTORY`, `EXTRA_RESULT_SINGLE_FILE`, `EXTRA_RESULT_FILE_BASENAME`,
 *          `EXTRA_RESULT_FILE_OUTPUT_FORMAT`, `EXTRA_RESULT_FILE_ERROR_FORMAT`, `EXTRA_RESULT_FILES_SUFFIX`.
 *      - Added following to `EXELYN_APP.RUN_COMMAND_SERVICE`:
 *          `EXTRA_RESULT_DIRECTORY`, `EXTRA_RESULT_SINGLE_FILE`, `EXTRA_RESULT_FILE_BASENAME`,
 *          `EXTRA_RESULT_FILE_OUTPUT_FORMAT`, `EXTRA_RESULT_FILE_ERROR_FORMAT`, `EXTRA_RESULT_FILES_SUFFIX`,
 *          `EXTRA_REPLACE_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS`, `EXTRA_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS`.
 *      - Added following to `RESULT_SENDER`:
 *           `FORMAT_SUCCESS_STDOUT`, `FORMAT_SUCCESS_STDOUT__EXIT_CODE`, `FORMAT_SUCCESS_STDOUT__STDERR__EXIT_CODE`
 *           `FORMAT_FAILED_ERR__ERRMSG__STDOUT__STDERR__EXIT_CODE`,
 *           `RESULT_FILE_ERR_PREFIX`, `RESULT_FILE_ERRMSG_PREFIX` `RESULT_FILE_STDOUT_PREFIX`,
 *           `RESULT_FILE_STDERR_PREFIX`, `RESULT_FILE_EXIT_CODE_PREFIX`.
 *
 * - 0.25.0 (2021-08-19)
 *      - Added following to `EXELYN_APP.EXELYN_SERVICE`:
 *          `EXTRA_BACKGROUND_CUSTOM_LOG_LEVEL`.
 *      - Added following to `EXELYN_APP.RUN_COMMAND_SERVICE`:
 *          `EXTRA_BACKGROUND_CUSTOM_LOG_LEVEL`.
 *
 * - 0.26.0 (2021-08-25)
 *      - Changed `EXELYN_ACTIVITY.ACTION_FAILSAFE_SESSION` to `EXELYN_ACTIVITY.EXTRA_FAILSAFE_SESSION`.
 *
 * - 0.27.0 (2021-09-02)
 *      - Added `EXELYN_FLOAT_APP_NOTIFICATION_CHANNEL_ID`, `EXELYN_FLOAT_APP_NOTIFICATION_CHANNEL_NAME`,
 *          `EXELYN_FLOAT_APP.EXELYN_FLOAT_SERVICE_NAME`.
 *      - Added following to `EXELYN_FLOAT_APP.EXELYN_FLOAT_SERVICE`:
 *          `ACTION_STOP_SERVICE`, `ACTION_SHOW`, `ACTION_HIDE`.
 *
 * - 0.28.0 (2021-09-02)
 *      - Added `EXELYN_FLOAT_PROPERTIES_PRIMARY_FILE*` and `EXELYN_FLOAT_PROPERTIES_SECONDARY_FILE*`.
 *
 * - 0.29.0 (2021-09-04)
 *      - Added `EXELYN_SHORTCUT_TASKS_SCRIPTS_DIR_BASENAME`, `EXELYN_SHORTCUT_SCRIPT_ICONS_DIR_BASENAME`,
 *          `EXELYN_SHORTCUT_SCRIPT_ICONS_DIR_PATH`, `EXELYN_SHORTCUT_SCRIPT_ICONS_DIR`.
 *      - Added following to `EXELYN_WIDGET.EXELYN_WIDGET_PROVIDER`:
 *          `ACTION_WIDGET_ITEM_CLICKED`, `ACTION_REFRESH_WIDGET`, `EXTRA_FILE_CLICKED`.
 *      - Changed naming convention of `EXELYN_FLOAT_APP.EXELYN_FLOAT_SERVICE.ACTION_*`.
 *      - Fixed wrong path set for `EXELYN_SHORTCUT_SCRIPTS_DIR_PATH`.
 *
 * - 0.30.0 (2021-09-08)
 *      - Changed `APK_RELEASE_GITHUB_DEBUG_BUILD`to `APK_RELEASE_GITHUB` and
 *          `APK_RELEASE_GITHUB_DEBUG_BUILD_SIGNING_CERTIFICATE_SHA256_DIGEST` to
 *          `APK_RELEASE_GITHUB_SIGNING_CERTIFICATE_SHA256_DIGEST`.
 *
 * - 0.31.0 (2021-09-09)
 *      - Added following to `EXELYN_APP.EXELYN_SERVICE`:
 *          `MIN_VALUE_EXTRA_SESSION_ACTION` and `MAX_VALUE_EXTRA_SESSION_ACTION`.
 *
 * - 0.32.0 (2021-09-23)
 *      - Added `EXELYN_API.EXELYN_API_ACTIVITY_NAME`, `EXELYN_TASKER.EXELYN_TASKER_ACTIVITY_NAME`
 *          and `EXELYN_WIDGET.EXELYN_WIDGET_ACTIVITY_NAME`.
 *
 * - 0.33.0 (2021-10-08)
 *      - Added `EXELYN_PROPERTIES_FILE_PATHS_LIST` and `EXELYN_FLOAT_PROPERTIES_FILE_PATHS_LIST`.
 *
 * - 0.34.0 (2021-10-26)
 *      - Move `RESULT_SENDER` to `com.exelyn.shell.shared.shell.command.ShellCommandConstants`.
 *
 * - 0.35.0 (2022-01-28)
 *      - Add `EXELYN_APP.EXELYN_ACTIVITY.EXTRA_RECREATE_ACTIVITY`.
 *
 * - 0.36.0 (2022-03-10)
 *      - Added `EXELYN_APP.EXELYN_SERVICE.EXTRA_RUNNER` and `EXELYN_APP.RUN_COMMAND_SERVICE.EXTRA_RUNNER`
 *
 * - 0.37.0 (2022-03-15)
 *  - Added `EXELYN_API_APT_*`.
 *
 * - 0.38.0 (2022-03-16)
 *      - Added `EXELYN_APP.EXELYN_ACTIVITY.ACTION_NOTIFY_APP_CRASH`.
 *
 * - 0.39.0 (2022-03-18)
 *      - Added `EXELYN_APP.EXELYN_SERVICE.EXTRA_SESSION_NAME`, `EXELYN_APP.RUN_COMMAND_SERVICE.EXTRA_SESSION_NAME`,
 *          `EXELYN_APP.EXELYN_SERVICE.EXTRA_SESSION_CREATE_MODE` and `EXELYN_APP.RUN_COMMAND_SERVICE.EXTRA_SESSION_CREATE_MODE`.
 *
 * - 0.40.0 (2022-04-17)
 *      - Added `EXELYN_APPS_DIR_PATH` and `EXELYN_APP.APPS_DIR_PATH`.
 *
 * - 0.41.0 (2022-04-17)
 *      - Added `EXELYN_APP.EXELYN_AM_SOCKET_FILE_PATH`.
 *
 * - 0.42.0 (2022-04-29)
 *      - Added `APK_RELEASE_EXELYN_DEVS` and `APK_RELEASE_EXELYN_DEVS_SIGNING_CERTIFICATE_SHA256_DIGEST`.
 *
 * - 0.43.0 (2022-05-29)
 *      - Changed `EXELYN_SUPPORT_EMAIL_URL` to support@exelyn.dev.
 *
 * - 0.44.0 (2022-05-29)
 *      - Changed `EXELYN_APP.APPS_DIR_PATH` basename from `exelyn-app` to `com.exelyn.shell`.
 *
 * - 0.45.0 (2022-06-01)
 *      - Added `EXELYN_APP.BUILD_CONFIG_CLASS_NAME`.
 *
 * - 0.46.0 (2022-06-03)
 *      - Rename `EXELYN_APP.EXELYN_SERVICE.EXTRA_SESSION_NAME` to `*.EXTRA_SHELL_NAME`,
 *          `EXELYN_APP.RUN_COMMAND_SERVICE.EXTRA_SESSION_NAME` to `*.EXTRA_SHELL_NAME`,
 *          `EXELYN_APP.EXELYN_SERVICE.EXTRA_SESSION_CREATE_MODE` to `*.EXTRA_SHELL_CREATE_MODE` and
 *          `EXELYN_APP.RUN_COMMAND_SERVICE.EXTRA_SESSION_CREATE_MODE` to `*.EXTRA_SHELL_CREATE_MODE`.
 *
 * - 0.47.0 (2022-06-04)
 *      - Added `EXELYN_SITE` and `EXELYN_SITE_URL`.
 *      - Changed `EXELYN_DONATE_URL`.
 *
 * - 0.48.0 (2022-06-04)
 *      - Removed `EXELYN_GAME_PACKAGES_GITHUB_*`, `EXELYN_SCIENCE_PACKAGES_GITHUB_*`,
 *          `EXELYN_ROOT_PACKAGES_GITHUB_*`, `EXELYN_UNSTABLE_PACKAGES_GITHUB_*`
 *
 * - 0.49.0 (2022-06-11)
 *      - Added `EXELYN_ENV_PREFIX_ROOT`.
 *
 * - 0.50.0 (2022-06-11)
 *      - Added `EXELYN_CONFIG_PREFIX_DIR_PATH`, `EXELYN_ENV_FILE_PATH` and `EXELYN_ENV_TEMP_FILE_PATH`.
 *
 * - 0.51.0 (2022-06-13)
 *      - Added `EXELYN_APP.FILE_SHARE_RECEIVER_ACTIVITY_CLASS_NAME` and `EXELYN_APP.FILE_VIEW_RECEIVER_ACTIVITY_CLASS_NAME`.
 *
 * - 0.52.0 (2022-06-18)
 *      - Added `EXELYN_PREFIX_DIR_IGNORED_SUB_FILES_PATHS_TO_CONSIDER_AS_EMPTY`.
 *
 * - 0.53.0 (2025-01-12)
 *      - Renamed `EXELYN_API`, `EXELYN_STYLING`, `EXELYN_TASKER`, `EXELYN_WIDGET` classes with `_APP` suffix added.
 *      - Added `EXELYN_*_MAIN_ACTIVITY_NAME` and `EXELYN_*_LAUNCHER_ACTIVITY_NAME` constants to each app class.
 */

/**
 * A class that defines shared constants of the Exelyn app and its plugins.
 * This class will be hosted by exelyn-shared lib and should be imported by other exelyn plugin
 * apps as is instead of copying constants to random classes. The 3rd party apps can also import
 * it for interacting with exelyn apps. If changes are made to this file, increment the version number
 * and add an entry in the Changelog section above.
 *
 * Exelyn app default package name is "com.exelyn.shell" and is used in {@link #EXELYN_PREFIX_DIR_PATH}.
 * The binaries compiled for exelyn have {@link #EXELYN_PREFIX_DIR_PATH} hardcoded in them but it
 * can be changed during compilation.
 *
 * The {@link #EXELYN_PACKAGE_NAME} must be the same as the applicationId of exelyn-app build.gradle
 * since its also used by {@link #EXELYN_FILES_DIR_PATH}.
 * If {@link #EXELYN_PACKAGE_NAME} is changed, then binaries, specially used in bootstrap need to be
 * compiled appropriately. Check https://github.com/exelyn/shell/exelyn-packages/wiki/Building-packages
 * for more info.
 *
 * Ideally the only places where changes should be required if changing package name are the following:
 * - The {@link #EXELYN_PACKAGE_NAME} in {@link ExelynConstants}.
 * - The "applicationId" in "build.gradle" of exelyn-app. This is package name that android and app
 *      stores will use and is also the final package name stored in "AndroidManifest.xml".
 * - The "manifestPlaceholders" values for {@link #EXELYN_PACKAGE_NAME} and *_APP_NAME in
 *      "build.gradle" of exelyn-app.
 * - The "ENTITY" values for {@link #EXELYN_PACKAGE_NAME} and *_APP_NAME in "strings.xml" of
 *      exelyn-app and of exelyn-shared.
 * - The "shortcut.xml" and "*_preferences.xml" files of exelyn-app since dynamic variables don't
 *      work in it.
 * - Optionally the "package" in "AndroidManifest.xml" if modifying project structure of exelyn-app.
 *      This is package name for java classes project structure and is prefixed if activity and service
 *      names use dot (.) notation. This is currently not advisable since this will break lot of
 *      stuff, including exelyn-* packages.
 * - Optionally the *_PATH variables in {@link ExelynConstants} containing the string "exelyn".
 *
 * Check https://developer.android.com/studio/build/application-id for info on "package" in
 * "AndroidManifest.xml" and "applicationId" in "build.gradle".
 *
 * The {@link #EXELYN_PACKAGE_NAME} must be used in source code of Exelyn app and its plugins instead
 * of hardcoded "com.exelyn.shell" paths.
 */
public final class ExelynConstants {


    /*
     * Exelyn organization variables.
     */

    /** Exelyn GitHub organization name */
    public static final String EXELYN_GITHUB_ORGANIZATION_NAME = "EXELYN404"; // Default: "EXELYN404"
    /** Exelyn GitHub organization url */
    public static final String EXELYN_GITHUB_ORGANIZATION_URL = "https://github.com" + "/" + EXELYN_GITHUB_ORGANIZATION_NAME; // Default: "https://github.com/EXELYN404"

    /** F-Droid packages base url */
    public static final String FDROID_PACKAGES_BASE_URL = "https://f-droid.org/en/packages"; // Default: "https://f-droid.org/en/packages"





    /*
     * Exelyn and its plugin app and package names and urls.
     */

    /** Exelyn app name */
    public static final String EXELYN_APP_NAME = "Exelyn Shell"; // Default: "Exelyn"
    /** Exelyn package name */
    public static final String EXELYN_PACKAGE_NAME = "com.exelyn.shell"; // Default: "com.exelyn.shell"
    /** Exelyn GitHub repo name */
    public static final String EXELYN_GITHUB_REPO_NAME = "exelyn-shell"; // Default: "exelyn-shell"
    /** Exelyn GitHub repo url */
    public static final String EXELYN_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_GITHUB_REPO_NAME; // Default: "https://github.com/EXELYN404/exelyn-shell"
    /** Exelyn GitHub issues repo url */
    public static final String EXELYN_GITHUB_ISSUES_REPO_URL = EXELYN_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/EXELYN404/exelyn-shell/issues"
    /** Exelyn F-Droid package url */
    public static final String EXELYN_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell"


    /** Exelyn:API app name */
    public static final String EXELYN_API_APP_NAME = "Exelyn:API"; // Default: "Exelyn:API"
    /** Exelyn:API app package name */
    public static final String EXELYN_API_PACKAGE_NAME = EXELYN_PACKAGE_NAME + ".api"; // Default: "com.exelyn.shell.api"
    /** Exelyn:API GitHub repo name */
    public static final String EXELYN_API_GITHUB_REPO_NAME = "exelyn-api"; // Default: "exelyn-api"
    /** Exelyn:API GitHub repo url */
    public static final String EXELYN_API_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_API_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-api"
    /** Exelyn:API GitHub issues repo url */
    public static final String EXELYN_API_GITHUB_ISSUES_REPO_URL = EXELYN_API_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-api/issues"
    /** Exelyn:API F-Droid package url */
    public static final String EXELYN_API_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_API_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell.api"


    /** Exelyn:Boot app name */
    public static final String EXELYN_BOOT_APP_NAME = "Exelyn:Boot"; // Default: "Exelyn:Boot"
    /** Exelyn:Boot app package name */
    public static final String EXELYN_BOOT_PACKAGE_NAME = EXELYN_PACKAGE_NAME + ".boot"; // Default: "com.exelyn.shell.boot"
    /** Exelyn:Boot GitHub repo name */
    public static final String EXELYN_BOOT_GITHUB_REPO_NAME = "exelyn-boot"; // Default: "exelyn-boot"
    /** Exelyn:Boot GitHub repo url */
    public static final String EXELYN_BOOT_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_BOOT_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-boot"
    /** Exelyn:Boot GitHub issues repo url */
    public static final String EXELYN_BOOT_GITHUB_ISSUES_REPO_URL = EXELYN_BOOT_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-boot/issues"
    /** Exelyn:Boot F-Droid package url */
    public static final String EXELYN_BOOT_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_BOOT_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell.boot"


    /** Exelyn:Float app name */
    public static final String EXELYN_FLOAT_APP_NAME = "Exelyn:Float"; // Default: "Exelyn:Float"
    /** Exelyn:Float app package name */
    public static final String EXELYN_FLOAT_PACKAGE_NAME = EXELYN_PACKAGE_NAME + ".window"; // Default: "com.exelyn.shell.window"
    /** Exelyn:Float GitHub repo name */
    public static final String EXELYN_FLOAT_GITHUB_REPO_NAME = "exelyn-float"; // Default: "exelyn-float"
    /** Exelyn:Float GitHub repo url */
    public static final String EXELYN_FLOAT_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_FLOAT_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-float"
    /** Exelyn:Float GitHub issues repo url */
    public static final String EXELYN_FLOAT_GITHUB_ISSUES_REPO_URL = EXELYN_FLOAT_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-float/issues"
    /** Exelyn:Float F-Droid package url */
    public static final String EXELYN_FLOAT_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_FLOAT_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell.window"


    /** Exelyn:Styling app name */
    public static final String EXELYN_STYLING_APP_NAME = "Exelyn:Styling"; // Default: "Exelyn:Styling"
    /** Exelyn:Styling app package name */
    public static final String EXELYN_STYLING_PACKAGE_NAME = EXELYN_PACKAGE_NAME + ".styling"; // Default: "com.exelyn.shell.styling"
    /** Exelyn:Styling GitHub repo name */
    public static final String EXELYN_STYLING_GITHUB_REPO_NAME = "exelyn-styling"; // Default: "exelyn-styling"
    /** Exelyn:Styling GitHub repo url */
    public static final String EXELYN_STYLING_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_STYLING_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-styling"
    /** Exelyn:Styling GitHub issues repo url */
    public static final String EXELYN_STYLING_GITHUB_ISSUES_REPO_URL = EXELYN_STYLING_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-styling/issues"
    /** Exelyn:Styling F-Droid package url */
    public static final String EXELYN_STYLING_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_STYLING_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell.styling"


    /** Exelyn:Tasker app name */
    public static final String EXELYN_TASKER_APP_NAME = "Exelyn:Tasker"; // Default: "Exelyn:Tasker"
    /** Exelyn:Tasker app package name */
    public static final String EXELYN_TASKER_PACKAGE_NAME = EXELYN_PACKAGE_NAME + ".tasker"; // Default: "com.exelyn.shell.tasker"
    /** Exelyn:Tasker GitHub repo name */
    public static final String EXELYN_TASKER_GITHUB_REPO_NAME = "exelyn-tasker"; // Default: "exelyn-tasker"
    /** Exelyn:Tasker GitHub repo url */
    public static final String EXELYN_TASKER_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_TASKER_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-tasker"
    /** Exelyn:Tasker GitHub issues repo url */
    public static final String EXELYN_TASKER_GITHUB_ISSUES_REPO_URL = EXELYN_TASKER_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-tasker/issues"
    /** Exelyn:Tasker F-Droid package url */
    public static final String EXELYN_TASKER_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_TASKER_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell.tasker"


    /** Exelyn:Widget app name */
    public static final String EXELYN_WIDGET_APP_NAME = "Exelyn:Widget"; // Default: "Exelyn:Widget"
    /** Exelyn:Widget app package name */
    public static final String EXELYN_WIDGET_PACKAGE_NAME = EXELYN_PACKAGE_NAME + ".widget"; // Default: "com.exelyn.shell.widget"
    /** Exelyn:Widget GitHub repo name */
    public static final String EXELYN_WIDGET_GITHUB_REPO_NAME = "exelyn-widget"; // Default: "exelyn-widget"
    /** Exelyn:Widget GitHub repo url */
    public static final String EXELYN_WIDGET_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_WIDGET_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-widget"
    /** Exelyn:Widget GitHub issues repo url */
    public static final String EXELYN_WIDGET_GITHUB_ISSUES_REPO_URL = EXELYN_WIDGET_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-widget/issues"
    /** Exelyn:Widget F-Droid package url */
    public static final String EXELYN_WIDGET_FDROID_PACKAGE_URL = FDROID_PACKAGES_BASE_URL + "/" + EXELYN_WIDGET_PACKAGE_NAME; // Default: "https://f-droid.org/en/packages/com.exelyn.shell.widget"





    /*
     * Exelyn plugin apps lists.
     */

    public static final List<String> EXELYN_PLUGIN_APP_NAMES_LIST = Arrays.asList(
        EXELYN_API_APP_NAME,
        EXELYN_BOOT_APP_NAME,
        EXELYN_FLOAT_APP_NAME,
        EXELYN_STYLING_APP_NAME,
        EXELYN_TASKER_APP_NAME,
        EXELYN_WIDGET_APP_NAME);

    public static final List<String> EXELYN_PLUGIN_APP_PACKAGE_NAMES_LIST = Arrays.asList(
        EXELYN_API_PACKAGE_NAME,
        EXELYN_BOOT_PACKAGE_NAME,
        EXELYN_FLOAT_PACKAGE_NAME,
        EXELYN_STYLING_PACKAGE_NAME,
        EXELYN_TASKER_PACKAGE_NAME,
        EXELYN_WIDGET_PACKAGE_NAME);





    /*
     * Exelyn APK releases.
     */

    /** F-Droid APK release */
    public static final String APK_RELEASE_FDROID = "F-Droid"; // Default: "F-Droid"

    /** F-Droid APK release signing certificate SHA-256 digest */
    public static final String APK_RELEASE_FDROID_SIGNING_CERTIFICATE_SHA256_DIGEST = "228FB2CFE90831C1499EC3CCAF61E96E8E1CE70766B9474672CE427334D41C42"; // Default: "228FB2CFE90831C1499EC3CCAF61E96E8E1CE70766B9474672CE427334D41C42"

    /** GitHub APK release */
    public static final String APK_RELEASE_GITHUB = "Github"; // Default: "Github"

    /** GitHub APK release signing certificate SHA-256 digest */
    public static final String APK_RELEASE_GITHUB_SIGNING_CERTIFICATE_SHA256_DIGEST = "B6DA01480EEFD5FBF2CD3771B8D1021EC791304BDD6C4BF41D3FAABAD48EE5E1"; // Default: "B6DA01480EEFD5FBF2CD3771B8D1021EC791304BDD6C4BF41D3FAABAD48EE5E1"

    /** Google Play Store APK release */
    public static final String APK_RELEASE_GOOGLE_PLAYSTORE = "Google Play Store"; // Default: "Google Play Store"

    /** Google Play Store APK release signing certificate SHA-256 digest */
    public static final String APK_RELEASE_GOOGLE_PLAYSTORE_SIGNING_CERTIFICATE_SHA256_DIGEST = "738F0A30A04D3C8A1BE304AF18D0779BCF3EA88FB60808F657A3521861C2EBF9"; // Default: "738F0A30A04D3C8A1BE304AF18D0779BCF3EA88FB60808F657A3521861C2EBF9"

    /** Exelyn Devs APK release */
    public static final String APK_RELEASE_EXELYN_DEVS = "Exelyn Devs"; // Default: "Exelyn Devs"

    /** Exelyn Devs APK release signing certificate SHA-256 digest */
    public static final String APK_RELEASE_EXELYN_DEVS_SIGNING_CERTIFICATE_SHA256_DIGEST = "F7A038EB551F1BE8FDF388686B784ABAB4552A5D82DF423E3D8F1B5CBE1C69AE"; // Default: "F7A038EB551F1BE8FDF388686B784ABAB4552A5D82DF423E3D8F1B5CBE1C69AE"





    /*
     * Exelyn packages urls.
     */

    /** Exelyn Packages GitHub repo name */
    public static final String EXELYN_PACKAGES_GITHUB_REPO_NAME = "exelyn-packages"; // Default: "exelyn-packages"
    /** Exelyn Packages GitHub repo url */
    public static final String EXELYN_PACKAGES_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_PACKAGES_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-packages"
    /** Exelyn Packages GitHub issues repo url */
    public static final String EXELYN_PACKAGES_GITHUB_ISSUES_REPO_URL = EXELYN_PACKAGES_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-packages/issues"


    /** Exelyn API apt package name */
    public static final String EXELYN_API_APT_PACKAGE_NAME = "exelyn-api"; // Default: "exelyn-api"
    /** Exelyn API apt GitHub repo name */
    public static final String EXELYN_API_APT_GITHUB_REPO_NAME = "exelyn-api-package"; // Default: "exelyn-api-package"
    /** Exelyn API apt GitHub repo url */
    public static final String EXELYN_API_APT_GITHUB_REPO_URL = EXELYN_GITHUB_ORGANIZATION_URL + "/" + EXELYN_API_APT_GITHUB_REPO_NAME; // Default: "https://github.com/exelyn/shell/exelyn-api-package"
    /** Exelyn API apt GitHub issues repo url */
    public static final String EXELYN_API_APT_GITHUB_ISSUES_REPO_URL = EXELYN_API_APT_GITHUB_REPO_URL + "/issues"; // Default: "https://github.com/exelyn/shell/exelyn-api-package/issues"





    /*
     * Exelyn miscellaneous urls.
     */

    /** Exelyn Site */
    public static final String EXELYN_SITE = EXELYN_APP_NAME + " Site"; // Default: "Exelyn Site"

    /** Exelyn Site url */
    public static final String EXELYN_SITE_URL = "https://exelyn.dev"; // Default: "https://exelyn.dev"

    /** Exelyn Wiki */
    public static final String EXELYN_WIKI = EXELYN_APP_NAME + " Wiki"; // Default: "Exelyn Wiki"

    /** Exelyn Wiki url */
    public static final String EXELYN_WIKI_URL = "https://wiki.exelyn.com"; // Default: "https://wiki.exelyn.com"

    /** Exelyn GitHub wiki repo url */
    public static final String EXELYN_GITHUB_WIKI_REPO_URL = EXELYN_GITHUB_REPO_URL + "/wiki"; // Default: "https://github.com/exelyn/shell/exelyn-app/wiki"

    /** Exelyn Packages wiki repo url */
    public static final String EXELYN_PACKAGES_GITHUB_WIKI_REPO_URL = EXELYN_PACKAGES_GITHUB_REPO_URL + "/wiki"; // Default: "https://github.com/exelyn/shell/exelyn-packages/wiki"


    /** Exelyn support email url */
    public static final String EXELYN_SUPPORT_EMAIL_URL = "support@exelyn.dev"; // Default: "support@exelyn.dev"

    /** Exelyn support email mailto url */
    public static final String EXELYN_SUPPORT_EMAIL_MAILTO_URL = "mailto:" + EXELYN_SUPPORT_EMAIL_URL; // Default: "mailto:support@exelyn.dev"


    /** Exelyn Reddit subreddit */
    public static final String EXELYN_REDDIT_SUBREDDIT = "r/exelyn"; // Default: "r/exelyn"

    /** Exelyn Reddit subreddit url */
    public static final String EXELYN_REDDIT_SUBREDDIT_URL = "https://www.reddit.com/r/exelyn"; // Default: "https://www.reddit.com/r/exelyn"


    /** Exelyn donate url */
    public static final String EXELYN_DONATE_URL = EXELYN_SITE_URL + "/donate"; // Default: "https://exelyn.dev/donate"





    /*
     * Exelyn app core directory paths.
     */

    /** Exelyn app internal private app data directory path */
    @SuppressLint("SdCardPath")
    public static final String EXELYN_INTERNAL_PRIVATE_APP_DATA_DIR_PATH = "/data/data/" + EXELYN_PACKAGE_NAME; // Default: "/data/data/com.exelyn.shell"
    /** Exelyn app internal private app data directory */
    public static final File EXELYN_INTERNAL_PRIVATE_APP_DATA_DIR = new File(EXELYN_INTERNAL_PRIVATE_APP_DATA_DIR_PATH);



    /** Exelyn app Files directory path */
    public static final String EXELYN_FILES_DIR_PATH = EXELYN_INTERNAL_PRIVATE_APP_DATA_DIR_PATH + "/files"; // Default: "/data/data/com.exelyn.shell/files"
    /** Exelyn app Files directory */
    public static final File EXELYN_FILES_DIR = new File(EXELYN_FILES_DIR_PATH);



    /** Exelyn app $PREFIX directory path */
    public static final String EXELYN_PREFIX_DIR_PATH = EXELYN_FILES_DIR_PATH + "/usr"; // Default: "/data/data/com.exelyn.shell/files/usr"
    /** Exelyn app $PREFIX directory */
    public static final File EXELYN_PREFIX_DIR = new File(EXELYN_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/bin directory path */
    public static final String EXELYN_BIN_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/bin"; // Default: "/data/data/com.exelyn.shell/files/usr/bin"
    /** Exelyn app $PREFIX/bin directory */
    public static final File EXELYN_BIN_PREFIX_DIR = new File(EXELYN_BIN_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/etc directory path */
    public static final String EXELYN_ETC_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/etc"; // Default: "/data/data/com.exelyn.shell/files/usr/etc"
    /** Exelyn app $PREFIX/etc directory */
    public static final File EXELYN_ETC_PREFIX_DIR = new File(EXELYN_ETC_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/include directory path */
    public static final String EXELYN_INCLUDE_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/include"; // Default: "/data/data/com.exelyn.shell/files/usr/include"
    /** Exelyn app $PREFIX/include directory */
    public static final File EXELYN_INCLUDE_PREFIX_DIR = new File(EXELYN_INCLUDE_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/lib directory path */
    public static final String EXELYN_LIB_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/lib"; // Default: "/data/data/com.exelyn.shell/files/usr/lib"
    /** Exelyn app $PREFIX/lib directory */
    public static final File EXELYN_LIB_PREFIX_DIR = new File(EXELYN_LIB_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/libexec directory path */
    public static final String EXELYN_LIBEXEC_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/libexec"; // Default: "/data/data/com.exelyn.shell/files/usr/libexec"
    /** Exelyn app $PREFIX/libexec directory */
    public static final File EXELYN_LIBEXEC_PREFIX_DIR = new File(EXELYN_LIBEXEC_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/share directory path */
    public static final String EXELYN_SHARE_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/share"; // Default: "/data/data/com.exelyn.shell/files/usr/share"
    /** Exelyn app $PREFIX/share directory */
    public static final File EXELYN_SHARE_PREFIX_DIR = new File(EXELYN_SHARE_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/tmp and $TMPDIR directory path */
    public static final String EXELYN_TMP_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/tmp"; // Default: "/data/data/com.exelyn.shell/files/usr/tmp"
    /** Exelyn app $PREFIX/tmp and $TMPDIR directory */
    public static final File EXELYN_TMP_PREFIX_DIR = new File(EXELYN_TMP_PREFIX_DIR_PATH);


    /** Exelyn app $PREFIX/var directory path */
    public static final String EXELYN_VAR_PREFIX_DIR_PATH = EXELYN_PREFIX_DIR_PATH + "/var"; // Default: "/data/data/com.exelyn.shell/files/usr/var"
    /** Exelyn app $PREFIX/var directory */
    public static final File EXELYN_VAR_PREFIX_DIR = new File(EXELYN_VAR_PREFIX_DIR_PATH);



    /** Exelyn app usr-staging directory path */
    public static final String EXELYN_STAGING_PREFIX_DIR_PATH = EXELYN_FILES_DIR_PATH + "/usr-staging"; // Default: "/data/data/com.exelyn.shell/files/usr-staging"
    /** Exelyn app usr-staging directory */
    public static final File EXELYN_STAGING_PREFIX_DIR = new File(EXELYN_STAGING_PREFIX_DIR_PATH);



    /** Exelyn app $HOME directory path */
    public static final String EXELYN_HOME_DIR_PATH = EXELYN_FILES_DIR_PATH + "/home"; // Default: "/data/data/com.exelyn.shell/files/home"
    /** Exelyn app $HOME directory */
    public static final File EXELYN_HOME_DIR = new File(EXELYN_HOME_DIR_PATH);


    /** Exelyn app config home directory path */
    public static final String EXELYN_CONFIG_HOME_DIR_PATH = EXELYN_HOME_DIR_PATH + "/.config/exelyn"; // Default: "/data/data/com.exelyn.shell/files/home/.config/exelyn"
    /** Exelyn app config home directory */
    public static final File EXELYN_CONFIG_HOME_DIR = new File(EXELYN_CONFIG_HOME_DIR_PATH);

    /** Exelyn app config $PREFIX directory path */
    public static final String EXELYN_CONFIG_PREFIX_DIR_PATH = EXELYN_ETC_PREFIX_DIR_PATH + "/exelyn"; // Default: "/data/data/com.exelyn.shell/files/usr/etc/exelyn"
    /** Exelyn app config $PREFIX directory */
    public static final File EXELYN_CONFIG_PREFIX_DIR = new File(EXELYN_CONFIG_PREFIX_DIR_PATH);


    /** Exelyn app data home directory path */
    public static final String EXELYN_DATA_HOME_DIR_PATH = EXELYN_HOME_DIR_PATH + "/.exelyn"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn"
    /** Exelyn app data home directory */
    public static final File EXELYN_DATA_HOME_DIR = new File(EXELYN_DATA_HOME_DIR_PATH);


    /** Exelyn app storage home directory path */
    public static final String EXELYN_STORAGE_HOME_DIR_PATH = EXELYN_HOME_DIR_PATH + "/storage"; // Default: "/data/data/com.exelyn.shell/files/home/storage"
    /** Exelyn app storage home directory */
    public static final File EXELYN_STORAGE_HOME_DIR = new File(EXELYN_STORAGE_HOME_DIR_PATH);



    /** Exelyn and plugin apps directory path */
    public static final String EXELYN_APPS_DIR_PATH = EXELYN_FILES_DIR_PATH + "/apps"; // Default: "/data/data/com.exelyn.shell/files/apps"
    /** Exelyn and plugin apps directory */
    public static final File EXELYN_APPS_DIR = new File(EXELYN_APPS_DIR_PATH);


    /** Exelyn app $PREFIX directory path ignored sub file paths to consider it empty */
    public static final List<String> EXELYN_PREFIX_DIR_IGNORED_SUB_FILES_PATHS_TO_CONSIDER_AS_EMPTY = Arrays.asList(
        ExelynConstants.EXELYN_TMP_PREFIX_DIR_PATH, ExelynConstants.EXELYN_ENV_TEMP_FILE_PATH, ExelynConstants.EXELYN_ENV_FILE_PATH);



    /*
     * Exelyn app and plugin preferences and properties file paths.
     */

    /** Exelyn app default SharedPreferences file basename without extension */
    public static final String EXELYN_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell_preferences"

    /** Exelyn:API app default SharedPreferences file basename without extension */
    public static final String EXELYN_API_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_API_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell.api_preferences"

    /** Exelyn:Boot app default SharedPreferences file basename without extension */
    public static final String EXELYN_BOOT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_BOOT_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell.boot_preferences"

    /** Exelyn:Float app default SharedPreferences file basename without extension */
    public static final String EXELYN_FLOAT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_FLOAT_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell.window_preferences"

    /** Exelyn:Styling app default SharedPreferences file basename without extension */
    public static final String EXELYN_STYLING_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_STYLING_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell.styling_preferences"

    /** Exelyn:Tasker app default SharedPreferences file basename without extension */
    public static final String EXELYN_TASKER_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_TASKER_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell.tasker_preferences"

    /** Exelyn:Widget app default SharedPreferences file basename without extension */
    public static final String EXELYN_WIDGET_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION = EXELYN_WIDGET_PACKAGE_NAME + "_preferences"; // Default: "com.exelyn.shell.widget_preferences"



    /** Exelyn app properties primary file path */
    public static final String EXELYN_PROPERTIES_PRIMARY_FILE_PATH = EXELYN_DATA_HOME_DIR_PATH + "/exelyn.properties"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn/exelyn.properties"
    /** Exelyn app properties primary file */
    public static final File EXELYN_PROPERTIES_PRIMARY_FILE = new File(EXELYN_PROPERTIES_PRIMARY_FILE_PATH);

    /** Exelyn app properties secondary file path */
    public static final String EXELYN_PROPERTIES_SECONDARY_FILE_PATH = EXELYN_CONFIG_HOME_DIR_PATH + "/exelyn.properties"; // Default: "/data/data/com.exelyn.shell/files/home/.config/exelyn/exelyn.properties"
    /** Exelyn app properties secondary file */
    public static final File EXELYN_PROPERTIES_SECONDARY_FILE = new File(EXELYN_PROPERTIES_SECONDARY_FILE_PATH);

    /** Exelyn app properties file paths list. **DO NOT** allow these files to be modified by
     * {@link android.content.ContentProvider} exposed to external apps, since they may silently
     * modify the values for security properties like {@link #PROP_ALLOW_EXTERNAL_APPS} set by users
     * without their explicit consent. */
    public static final List<String> EXELYN_PROPERTIES_FILE_PATHS_LIST = Arrays.asList(
        EXELYN_PROPERTIES_PRIMARY_FILE_PATH,
        EXELYN_PROPERTIES_SECONDARY_FILE_PATH);



    /** Exelyn:Float app properties primary file path */
    public static final String EXELYN_FLOAT_PROPERTIES_PRIMARY_FILE_PATH = EXELYN_DATA_HOME_DIR_PATH + "/exelyn.float.properties"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn/exelyn.float.properties"
    /** Exelyn:Float app properties primary file */
    public static final File EXELYN_FLOAT_PROPERTIES_PRIMARY_FILE = new File(EXELYN_FLOAT_PROPERTIES_PRIMARY_FILE_PATH);

    /** Exelyn:Float app properties secondary file path */
    public static final String EXELYN_FLOAT_PROPERTIES_SECONDARY_FILE_PATH = EXELYN_CONFIG_HOME_DIR_PATH + "/exelyn.float.properties"; // Default: "/data/data/com.exelyn.shell/files/home/.config/exelyn/exelyn.float.properties"
    /** Exelyn:Float app properties secondary file */
    public static final File EXELYN_FLOAT_PROPERTIES_SECONDARY_FILE = new File(EXELYN_FLOAT_PROPERTIES_SECONDARY_FILE_PATH);

    /** Exelyn:Float app properties file paths list. **DO NOT** allow these files to be modified by
     * {@link android.content.ContentProvider} exposed to external apps, since they may silently
     * modify the values for security properties like {@link #PROP_ALLOW_EXTERNAL_APPS} set by users
     * without their explicit consent. */
    public static final List<String> EXELYN_FLOAT_PROPERTIES_FILE_PATHS_LIST = Arrays.asList(
        EXELYN_FLOAT_PROPERTIES_PRIMARY_FILE_PATH,
        EXELYN_FLOAT_PROPERTIES_SECONDARY_FILE_PATH);



    /** Exelyn app and Exelyn:Styling colors.properties file path */
    public static final String EXELYN_COLOR_PROPERTIES_FILE_PATH = EXELYN_DATA_HOME_DIR_PATH + "/colors.properties"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn/colors.properties"
    /** Exelyn app and Exelyn:Styling colors.properties file */
    public static final File EXELYN_COLOR_PROPERTIES_FILE = new File(EXELYN_COLOR_PROPERTIES_FILE_PATH);

    /** Exelyn app and Exelyn:Styling font.ttf file path */
    public static final String EXELYN_FONT_FILE_PATH = EXELYN_DATA_HOME_DIR_PATH + "/font.ttf"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn/font.ttf"
    /** Exelyn app and Exelyn:Styling font.ttf file */
    public static final File EXELYN_FONT_FILE = new File(EXELYN_FONT_FILE_PATH);


    /** Exelyn app and plugins crash log file path */
    public static final String EXELYN_CRASH_LOG_FILE_PATH = EXELYN_HOME_DIR_PATH + "/crash_log.md"; // Default: "/data/data/com.exelyn.shell/files/home/crash_log.md"

    /** Exelyn app and plugins crash log backup file path */
    public static final String EXELYN_CRASH_LOG_BACKUP_FILE_PATH = EXELYN_HOME_DIR_PATH + "/crash_log_backup.md"; // Default: "/data/data/com.exelyn.shell/files/home/crash_log_backup.md"


    /** Exelyn app environment file path */
    public static final String EXELYN_ENV_FILE_PATH = EXELYN_CONFIG_PREFIX_DIR_PATH + "/exelyn.env"; // Default: "/data/data/com.exelyn.shell/files/usr/etc/exelyn/exelyn.env"

    /** Exelyn app environment temp file path */
    public static final String EXELYN_ENV_TEMP_FILE_PATH = EXELYN_CONFIG_PREFIX_DIR_PATH + "/exelyn.env.tmp"; // Default: "/data/data/com.exelyn.shell/files/usr/etc/exelyn/exelyn.env.tmp"




    /*
     * Exelyn app plugin specific paths.
     */

    /** Exelyn app directory path to store scripts to be run at boot by Exelyn:Boot */
    public static final String EXELYN_BOOT_SCRIPTS_DIR_PATH = EXELYN_DATA_HOME_DIR_PATH + "/boot"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn/boot"
    /** Exelyn app directory to store scripts to be run at boot by Exelyn:Boot */
    public static final File EXELYN_BOOT_SCRIPTS_DIR = new File(EXELYN_BOOT_SCRIPTS_DIR_PATH);


    /** Exelyn app directory path to store foreground scripts that can be run by the exelyn launcher
     * widget provided by Exelyn:Widget */
    public static final String EXELYN_SHORTCUT_SCRIPTS_DIR_PATH = EXELYN_HOME_DIR_PATH + "/.shortcuts"; // Default: "/data/data/com.exelyn.shell/files/home/.shortcuts"
    /** Exelyn app directory to store foreground scripts that can be run by the exelyn launcher widget provided by Exelyn:Widget */
    public static final File EXELYN_SHORTCUT_SCRIPTS_DIR = new File(EXELYN_SHORTCUT_SCRIPTS_DIR_PATH);


    /** Exelyn app directory basename that stores background scripts that can be run by the exelyn
     * launcher widget provided by Exelyn:Widget */
    public static final String EXELYN_SHORTCUT_TASKS_SCRIPTS_DIR_BASENAME =  "tasks"; // Default: "tasks"
    /** Exelyn app directory path to store background scripts that can be run by the exelyn launcher
     * widget provided by Exelyn:Widget */
    public static final String EXELYN_SHORTCUT_TASKS_SCRIPTS_DIR_PATH = EXELYN_SHORTCUT_SCRIPTS_DIR_PATH + "/" + EXELYN_SHORTCUT_TASKS_SCRIPTS_DIR_BASENAME; // Default: "/data/data/com.exelyn.shell/files/home/.shortcuts/tasks"
    /** Exelyn app directory to store background scripts that can be run by the exelyn launcher widget provided by Exelyn:Widget */
    public static final File EXELYN_SHORTCUT_TASKS_SCRIPTS_DIR = new File(EXELYN_SHORTCUT_TASKS_SCRIPTS_DIR_PATH);


    /** Exelyn app directory basename that stores icons for the foreground and background scripts
     * that can be run by the exelyn launcher widget provided by Exelyn:Widget */
    public static final String EXELYN_SHORTCUT_SCRIPT_ICONS_DIR_BASENAME =  "icons"; // Default: "icons"
    /** Exelyn app directory path to store icons for the foreground and background scripts that can
     * be run by the exelyn launcher widget provided by Exelyn:Widget */
    public static final String EXELYN_SHORTCUT_SCRIPT_ICONS_DIR_PATH = EXELYN_SHORTCUT_SCRIPTS_DIR_PATH + "/" + EXELYN_SHORTCUT_SCRIPT_ICONS_DIR_BASENAME; // Default: "/data/data/com.exelyn.shell/files/home/.shortcuts/icons"
    /** Exelyn app directory to store icons for the foreground and background scripts that can be
     * run by the exelyn launcher widget provided by Exelyn:Widget */
    public static final File EXELYN_SHORTCUT_SCRIPT_ICONS_DIR = new File(EXELYN_SHORTCUT_SCRIPT_ICONS_DIR_PATH);


    /** Exelyn app directory path to store scripts to be run by 3rd party twofortyfouram locale plugin
     * host apps like Tasker app via the Exelyn:Tasker plugin client */
    public static final String EXELYN_TASKER_SCRIPTS_DIR_PATH = EXELYN_DATA_HOME_DIR_PATH + "/tasker"; // Default: "/data/data/com.exelyn.shell/files/home/.exelyn/tasker"
    /** Exelyn app directory to store scripts to be run by 3rd party twofortyfouram locale plugin host apps like Tasker app via the Exelyn:Tasker plugin client */
    public static final File EXELYN_TASKER_SCRIPTS_DIR = new File(EXELYN_TASKER_SCRIPTS_DIR_PATH);





    /*
     * Exelyn app and plugins notification variables.
     */

    /** Exelyn app notification channel id used by {@link EXELYN_APP.EXELYN_SERVICE} */
    public static final String EXELYN_APP_NOTIFICATION_CHANNEL_ID = "exelyn_notification_channel";
    /** Exelyn app notification channel name used by {@link EXELYN_APP.EXELYN_SERVICE} */
    public static final String EXELYN_APP_NOTIFICATION_CHANNEL_NAME = ExelynConstants.EXELYN_APP_NAME + " App";
    /** Exelyn app unique notification id used by {@link EXELYN_APP.EXELYN_SERVICE} */
    public static final int EXELYN_APP_NOTIFICATION_ID = 1337;

    /** Exelyn app notification channel id used by {@link EXELYN_APP.RUN_COMMAND_SERVICE} */
    public static final String EXELYN_RUN_COMMAND_NOTIFICATION_CHANNEL_ID = "exelyn_run_command_notification_channel";
    /** Exelyn app notification channel name used by {@link EXELYN_APP.RUN_COMMAND_SERVICE} */
    public static final String EXELYN_RUN_COMMAND_NOTIFICATION_CHANNEL_NAME = ExelynConstants.EXELYN_APP_NAME + " RunCommandService";
    /** Exelyn app unique notification id used by {@link EXELYN_APP.RUN_COMMAND_SERVICE} */
    public static final int EXELYN_RUN_COMMAND_NOTIFICATION_ID = 1338;

    /** Exelyn app notification channel id used for plugin command errors */
    public static final String EXELYN_PLUGIN_COMMAND_ERRORS_NOTIFICATION_CHANNEL_ID = "exelyn_plugin_command_errors_notification_channel";
    /** Exelyn app notification channel name used for plugin command errors */
    public static final String EXELYN_PLUGIN_COMMAND_ERRORS_NOTIFICATION_CHANNEL_NAME = ExelynConstants.EXELYN_APP_NAME + " Plugin Commands Errors";

    /** Exelyn app notification channel id used for crash reports */
    public static final String EXELYN_CRASH_REPORTS_NOTIFICATION_CHANNEL_ID = "exelyn_crash_reports_notification_channel";
    /** Exelyn app notification channel name used for crash reports */
    public static final String EXELYN_CRASH_REPORTS_NOTIFICATION_CHANNEL_NAME = ExelynConstants.EXELYN_APP_NAME + " Crash Reports";


    /** Exelyn app notification channel id used by {@link EXELYN_FLOAT_APP.EXELYN_FLOAT_SERVICE} */
    public static final String EXELYN_FLOAT_APP_NOTIFICATION_CHANNEL_ID = "exelyn_float_notification_channel";
    /** Exelyn app notification channel name used by {@link EXELYN_FLOAT_APP.EXELYN_FLOAT_SERVICE} */
    public static final String EXELYN_FLOAT_APP_NOTIFICATION_CHANNEL_NAME = ExelynConstants.EXELYN_FLOAT_APP_NAME + " App";
    /** Exelyn app unique notification id used by {@link EXELYN_APP.EXELYN_SERVICE} */
    public static final int EXELYN_FLOAT_APP_NOTIFICATION_ID = 1339;





    /*
     * Exelyn app and plugins miscellaneous variables.
     */

    /** Android OS permission declared by Exelyn app in AndroidManifest.xml which can be requested by
     * 3rd party apps to run various commands in Exelyn app context */
    public static final String PERMISSION_RUN_COMMAND = EXELYN_PACKAGE_NAME + ".permission.RUN_COMMAND"; // Default: "com.exelyn.shell.permission.RUN_COMMAND"

    /** Exelyn property defined in exelyn.properties file as a secondary check to PERMISSION_RUN_COMMAND
     * to allow 3rd party apps to run various commands in Exelyn app context */
    public static final String PROP_ALLOW_EXTERNAL_APPS = "allow-external-apps"; // Default: "allow-external-apps"
    /** Default value for {@link #PROP_ALLOW_EXTERNAL_APPS} */
    public static final String PROP_DEFAULT_VALUE_ALLOW_EXTERNAL_APPS = "false"; // Default: "false"

    /** The broadcast action sent when Exelyn App opens */
    public static final String BROADCAST_EXELYN_OPENED = EXELYN_PACKAGE_NAME + ".app.OPENED";

    /** The Uri authority for Exelyn app file shares */
    public static final String EXELYN_FILE_SHARE_URI_AUTHORITY = EXELYN_PACKAGE_NAME + ".files"; // Default: "com.exelyn.shell.files"

    /** The normal comma character (U+002C, &comma;, &#44;, comma) */
    public static final String COMMA_NORMAL = ","; // Default: ","

    /** The alternate comma character (U+201A, &sbquo;, &#8218;, single low-9 quotation mark) that
     * may be used instead of {@link #COMMA_NORMAL} */
    public static final String COMMA_ALTERNATIVE = "‚"; // Default: "‚"

    /** Environment variable prefix root for the Exelyn app. */
    public static final String EXELYN_ENV_PREFIX_ROOT = "EXELYN";






    /**
     * Exelyn app constants.
     */
    public static final class EXELYN_APP {

        /** Exelyn apps directory path */
        public static final String APPS_DIR_PATH = EXELYN_APPS_DIR_PATH + "/" + EXELYN_PACKAGE_NAME; // Default: "/data/data/com.exelyn.shell/files/apps/com.exelyn.shell"

        /** exelyn-am socket file path */
        public static final String EXELYN_AM_SOCKET_FILE_PATH = APPS_DIR_PATH + "/exelyn-am/am.sock"; // Default: "/data/data/com.exelyn.shell/files/apps/com.exelyn.shell/exelyn-am/am.sock"


        /** Exelyn app BuildConfig class name */
        public static final String BUILD_CONFIG_CLASS_NAME = EXELYN_PACKAGE_NAME + ".BuildConfig"; // Default: "com.exelyn.shell.BuildConfig"

        /** Exelyn app FileShareReceiverActivity class name */
        public static final String FILE_SHARE_RECEIVER_ACTIVITY_CLASS_NAME = EXELYN_PACKAGE_NAME + ".app.api.file.FileShareReceiverActivity"; // Default: "com.exelyn.shell.app.api.file.FileShareReceiverActivity"

        /** Exelyn app FileViewReceiverActivity class name */
        public static final String FILE_VIEW_RECEIVER_ACTIVITY_CLASS_NAME = EXELYN_PACKAGE_NAME + ".app.api.file.FileViewReceiverActivity"; // Default: "com.exelyn.shell.app.api.file.FileViewReceiverActivity"


        /** Exelyn app core activity name. */
        public static final String EXELYN_ACTIVITY_NAME = EXELYN_PACKAGE_NAME + ".app.ExelynActivity"; // Default: "com.exelyn.shell.app.ExelynActivity"

        /**
         * Exelyn app core activity.
         */
        public static final class EXELYN_ACTIVITY {

            /** Intent extra for if exelyn failsafe session needs to be started and is used by {@link EXELYN_ACTIVITY} and {@link EXELYN_SERVICE#ACTION_STOP_SERVICE} */
            public static final String EXTRA_FAILSAFE_SESSION = ExelynConstants.EXELYN_PACKAGE_NAME + ".app.failsafe_session"; // Default: "com.exelyn.shell.app.failsafe_session"


            /** Intent action to make exelyn app notify user that a crash happened. */
            public static final String ACTION_NOTIFY_APP_CRASH = ExelynConstants.EXELYN_PACKAGE_NAME + ".app.notify_app_crash"; // Default: "com.exelyn.shell.app.notify_app_crash"


            /** Intent action to make exelyn reload its exelyn session styling */
            public static final String ACTION_RELOAD_STYLE = ExelynConstants.EXELYN_PACKAGE_NAME + ".app.reload_style"; // Default: "com.exelyn.shell.app.reload_style"
            /** Intent {@code String} extra for what to reload for the EXELYN_ACTIVITY.ACTION_RELOAD_STYLE intent. This has been deperecated. */
            @Deprecated
            public static final String EXTRA_RELOAD_STYLE = ExelynConstants.EXELYN_PACKAGE_NAME + ".app.reload_style"; // Default: "com.exelyn.shell.app.reload_style"

            /**  Intent {@code boolean} extra for whether to recreate activity for the EXELYN_ACTIVITY.ACTION_RELOAD_STYLE intent. */
            public static final String EXTRA_RECREATE_ACTIVITY = EXELYN_APP.EXELYN_ACTIVITY_NAME + ".EXTRA_RECREATE_ACTIVITY"; // Default: "com.exelyn.shell.app.ExelynActivity.EXTRA_RECREATE_ACTIVITY"


            /** Intent action to make exelyn request storage permissions */
            public static final String ACTION_REQUEST_PERMISSIONS = ExelynConstants.EXELYN_PACKAGE_NAME + ".app.request_storage_permissions"; // Default: "com.exelyn.shell.app.request_storage_permissions"
        }





        /** Exelyn app settings activity name. */
        public static final String EXELYN_SETTINGS_ACTIVITY_NAME = EXELYN_PACKAGE_NAME + ".app.activities.SettingsActivity"; // Default: "com.exelyn.shell.app.activities.SettingsActivity"





        /** Exelyn app core service name. */
        public static final String EXELYN_SERVICE_NAME = EXELYN_PACKAGE_NAME + ".app.ExelynService"; // Default: "com.exelyn.shell.app.ExelynService"

        /**
         * Exelyn app core service.
         */
        public static final class EXELYN_SERVICE {

            /** Intent action to stop EXELYN_SERVICE */
            public static final String ACTION_STOP_SERVICE = EXELYN_PACKAGE_NAME + ".service_stop"; // Default: "com.exelyn.shell.service_stop"


            /** Intent action to make EXELYN_SERVICE acquire a wakelock */
            public static final String ACTION_WAKE_LOCK = EXELYN_PACKAGE_NAME + ".service_wake_lock"; // Default: "com.exelyn.shell.service_wake_lock"


            /** Intent action to make EXELYN_SERVICE release wakelock */
            public static final String ACTION_WAKE_UNLOCK = EXELYN_PACKAGE_NAME + ".service_wake_unlock"; // Default: "com.exelyn.shell.service_wake_unlock"


            /** Intent action to execute command with EXELYN_SERVICE */
            public static final String ACTION_SERVICE_EXECUTE = EXELYN_PACKAGE_NAME + ".service_execute"; // Default: "com.exelyn.shell.service_execute"

            /** Uri scheme for paths sent via intent to EXELYN_SERVICE */
            public static final String URI_SCHEME_SERVICE_EXECUTE = EXELYN_PACKAGE_NAME + ".file"; // Default: "com.exelyn.shell.file"
            /** Intent {@code String[]} extra for arguments to the executable of the command for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_ARGUMENTS = EXELYN_PACKAGE_NAME + ".execute.arguments"; // Default: "com.exelyn.shell.execute.arguments"
            /** Intent {@code String} extra for stdin of the command for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_STDIN = EXELYN_PACKAGE_NAME + ".execute.stdin"; // Default: "com.exelyn.shell.execute.stdin"
            /** Intent {@code String} extra for command current working directory for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_WORKDIR = EXELYN_PACKAGE_NAME + ".execute.cwd"; // Default: "com.exelyn.shell.execute.cwd"
            /** Intent {@code boolean} extra for whether to run command in background {@link Runner#APP_SHELL} or foreground {@link Runner#TERMINAL_SESSION} for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            @Deprecated
            public static final String EXTRA_BACKGROUND = EXELYN_PACKAGE_NAME + ".execute.background"; // Default: "com.exelyn.shell.execute.background"
            /** Intent {@code String} extra for command the {@link Runner} for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RUNNER = EXELYN_PACKAGE_NAME + ".execute.runner"; // Default: "com.exelyn.shell.execute.runner"
            /** Intent {@code String} extra for custom log level for background commands defined by {@link com.exelyn.shell.shared.logger.Logger} for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_BACKGROUND_CUSTOM_LOG_LEVEL = EXELYN_PACKAGE_NAME + ".execute.background_custom_log_level"; // Default: "com.exelyn.shell.execute.background_custom_log_level"
            /** Intent {@code String} extra for session action for {@link Runner#TERMINAL_SESSION} commands for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_SESSION_ACTION = EXELYN_PACKAGE_NAME + ".execute.session_action"; // Default: "com.exelyn.shell.execute.session_action"
            /** Intent {@code String} extra for shell name for commands for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_SHELL_NAME = EXELYN_PACKAGE_NAME + ".execute.shell_name"; // Default: "com.exelyn.shell.execute.shell_name"
            /** Intent {@code String} extra for the {@link ExecutionCommand.ShellCreateMode}  for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent. */
            public static final String EXTRA_SHELL_CREATE_MODE = EXELYN_PACKAGE_NAME + ".execute.shell_create_mode"; // Default: "com.exelyn.shell.execute.shell_create_mode"
            /** Intent {@code String} extra for label of the command for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_COMMAND_LABEL = EXELYN_PACKAGE_NAME + ".execute.command_label"; // Default: "com.exelyn.shell.execute.command_label"
            /** Intent markdown {@code String} extra for description of the command for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_COMMAND_DESCRIPTION = EXELYN_PACKAGE_NAME + ".execute.command_description"; // Default: "com.exelyn.shell.execute.command_description"
            /** Intent markdown {@code String} extra for help of the command for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_COMMAND_HELP = EXELYN_PACKAGE_NAME + ".execute.command_help"; // Default: "com.exelyn.shell.execute.command_help"
            /** Intent markdown {@code String} extra for help of the plugin API for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent (Internal Use Only) */
            public static final String EXTRA_PLUGIN_API_HELP = EXELYN_PACKAGE_NAME + ".execute.plugin_api_help"; // Default: "com.exelyn.shell.execute.plugin_help"
            /** Intent {@code Parcelable} extra for the pending intent that should be sent with the
             * result of the execution command to the execute command caller for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_PENDING_INTENT = "pendingIntent"; // Default: "pendingIntent"
            /** Intent {@code String} extra for the directory path in which to write the result of the
             * execution command for the execute command caller for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RESULT_DIRECTORY = EXELYN_PACKAGE_NAME + ".execute.result_directory"; // Default: "com.exelyn.shell.execute.result_directory"
            /** Intent {@code boolean} extra for whether the result should be written to a single file
             * or multiple files (err, errmsg, stdout, stderr, exit_code) in
             * {@link #EXTRA_RESULT_DIRECTORY} for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RESULT_SINGLE_FILE = EXELYN_PACKAGE_NAME + ".execute.result_single_file"; // Default: "com.exelyn.shell.execute.result_single_file"
            /** Intent {@code String} extra for the basename of the result file that should be created
             * in {@link #EXTRA_RESULT_DIRECTORY} if {@link #EXTRA_RESULT_SINGLE_FILE} is {@code true}
             * for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RESULT_FILE_BASENAME = EXELYN_PACKAGE_NAME + ".execute.result_file_basename"; // Default: "com.exelyn.shell.execute.result_file_basename"
            /** Intent {@code String} extra for the output {@link Formatter} format of the
             * {@link #EXTRA_RESULT_FILE_BASENAME} result file for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RESULT_FILE_OUTPUT_FORMAT = EXELYN_PACKAGE_NAME + ".execute.result_file_output_format"; // Default: "com.exelyn.shell.execute.result_file_output_format"
            /** Intent {@code String} extra for the error {@link Formatter} format of the
             * {@link #EXTRA_RESULT_FILE_BASENAME} result file for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RESULT_FILE_ERROR_FORMAT = EXELYN_PACKAGE_NAME + ".execute.result_file_error_format"; // Default: "com.exelyn.shell.execute.result_file_error_format"
            /** Intent {@code String} extra for the optional suffix of the result files that should
             * be created in {@link #EXTRA_RESULT_DIRECTORY} if {@link #EXTRA_RESULT_SINGLE_FILE} is
             * {@code false} for the EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent */
            public static final String EXTRA_RESULT_FILES_SUFFIX = EXELYN_PACKAGE_NAME + ".execute.result_files_suffix"; // Default: "com.exelyn.shell.execute.result_files_suffix"



            /**
             * The value for {@link #EXTRA_SESSION_ACTION} extra that will set the new session as
             * the current session and will start {@link EXELYN_ACTIVITY} if its not running to bring
             * the new session to foreground.
             */
            public static final int VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_OPEN_ACTIVITY = 0;

            /**
             * The value for {@link #EXTRA_SESSION_ACTION} extra that will keep any existing session
             * as the current session and will start {@link EXELYN_ACTIVITY} if its not running to
             * bring the existing session to foreground. The new session will be added to the left
             * sidebar in the sessions list.
             */
            public static final int VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_OPEN_ACTIVITY = 1;

            /**
             * The value for {@link #EXTRA_SESSION_ACTION} extra that will set the new session as
             * the current session but will not start {@link EXELYN_ACTIVITY} if its not running
             * and session(s) will be seen in Exelyn notification and can be clicked to bring new
             * session to foreground. If the {@link EXELYN_ACTIVITY} is already running, then this
             * will behave like {@link #VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_OPEN_ACTIVITY}.
             */
            public static final int VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_DONT_OPEN_ACTIVITY = 2;

            /**
             * The value for {@link #EXTRA_SESSION_ACTION} extra that will keep any existing session
             * as the current session but will not start {@link EXELYN_ACTIVITY} if its not running
             * and session(s) will be seen in Exelyn notification and can be clicked to bring
             * existing session to foreground. If the {@link EXELYN_ACTIVITY} is already running,
             * then this will behave like {@link #VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_OPEN_ACTIVITY}.
             */
            public static final int VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_DONT_OPEN_ACTIVITY = 3;

            /** The minimum allowed value for {@link #EXTRA_SESSION_ACTION}. */
            public static final int MIN_VALUE_EXTRA_SESSION_ACTION = VALUE_EXTRA_SESSION_ACTION_SWITCH_TO_NEW_SESSION_AND_OPEN_ACTIVITY;

            /** The maximum allowed value for {@link #EXTRA_SESSION_ACTION}. */
            public static final int MAX_VALUE_EXTRA_SESSION_ACTION = VALUE_EXTRA_SESSION_ACTION_KEEP_CURRENT_SESSION_AND_DONT_OPEN_ACTIVITY;


            /** Intent {@code Bundle} extra to store result of execute command that is sent back for the
             * EXELYN_SERVICE.ACTION_SERVICE_EXECUTE intent if the {@link #EXTRA_PENDING_INTENT} is not
             * {@code null} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE = "result"; // Default: "result"
            /** Intent {@code String} extra for stdout value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_STDOUT = "stdout"; // Default: "stdout"
            /** Intent {@code String} extra for original length of stdout value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_STDOUT_ORIGINAL_LENGTH = "stdout_original_length"; // Default: "stdout_original_length"
            /** Intent {@code String} extra for stderr value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_STDERR = "stderr"; // Default: "stderr"
            /** Intent {@code String} extra for original length of stderr value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_STDERR_ORIGINAL_LENGTH = "stderr_original_length"; // Default: "stderr_original_length"
            /** Intent {@code int} extra for exit code value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_EXIT_CODE = "exitCode"; // Default: "exitCode"
            /** Intent {@code int} extra for err value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_ERR = "err"; // Default: "err"
            /** Intent {@code String} extra for errmsg value of execute command of the {@link #EXTRA_PLUGIN_RESULT_BUNDLE} */
            public static final String EXTRA_PLUGIN_RESULT_BUNDLE_ERRMSG = "errmsg"; // Default: "errmsg"

        }





        /** Exelyn app run command service name. */
        public static final String RUN_COMMAND_SERVICE_NAME = EXELYN_PACKAGE_NAME + ".app.RunCommandService"; // Exelyn app service to receive commands from 3rd party apps "com.exelyn.shell.app.RunCommandService"

        /**
         * Exelyn app run command service to receive commands sent by 3rd party apps.
         */
        public static final class RUN_COMMAND_SERVICE {

            /** Exelyn RUN_COMMAND Intent help url */
            public static final String RUN_COMMAND_API_HELP_URL = EXELYN_GITHUB_WIKI_REPO_URL + "/RUN_COMMAND-Intent"; // Default: "https://github.com/exelyn/shell/exelyn-app/wiki/RUN_COMMAND-Intent"


            /** Intent action to execute command with RUN_COMMAND_SERVICE */
            public static final String ACTION_RUN_COMMAND = EXELYN_PACKAGE_NAME + ".RUN_COMMAND"; // Default: "com.exelyn.shell.RUN_COMMAND"

            /** Intent {@code String} extra for absolute path of command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_COMMAND_PATH = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_PATH"; // Default: "com.exelyn.shell.RUN_COMMAND_PATH"
            /** Intent {@code String[]} extra for arguments to the executable of the command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_ARGUMENTS = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_ARGUMENTS"; // Default: "com.exelyn.shell.RUN_COMMAND_ARGUMENTS"
            /** Intent {@code boolean} extra for whether to replace comma alternative characters in arguments with comma characters for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_REPLACE_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_REPLACE_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS"; // Default: "com.exelyn.shell.RUN_COMMAND_REPLACE_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS"
            /** Intent {@code String} extra for the comma alternative characters in arguments that should be replaced instead of the default {@link #COMMA_ALTERNATIVE} for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS"; // Default: "com.exelyn.shell.RUN_COMMAND_COMMA_ALTERNATIVE_CHARS_IN_ARGUMENTS"

            /** Intent {@code String} extra for stdin of the command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_STDIN = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_STDIN"; // Default: "com.exelyn.shell.RUN_COMMAND_STDIN"
            /** Intent {@code String} extra for current working directory of command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_WORKDIR = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_WORKDIR"; // Default: "com.exelyn.shell.RUN_COMMAND_WORKDIR"
            /** Intent {@code boolean} extra for whether to run command in background {@link Runner#APP_SHELL} or foreground {@link Runner#TERMINAL_SESSION} for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            @Deprecated
            public static final String EXTRA_BACKGROUND = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_BACKGROUND"; // Default: "com.exelyn.shell.RUN_COMMAND_BACKGROUND"
            /** Intent {@code String} extra for command the {@link Runner} for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RUNNER = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RUNNER"; // Default: "com.exelyn.shell.RUN_COMMAND_RUNNER"
            /** Intent {@code String} extra for custom log level for background commands defined by {@link com.exelyn.shell.shared.logger.Logger} for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_BACKGROUND_CUSTOM_LOG_LEVEL = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_BACKGROUND_CUSTOM_LOG_LEVEL"; // Default: "com.exelyn.shell.RUN_COMMAND_BACKGROUND_CUSTOM_LOG_LEVEL"
            /** Intent {@code String} extra for session action of {@link Runner#TERMINAL_SESSION} commands for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_SESSION_ACTION = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_SESSION_ACTION"; // Default: "com.exelyn.shell.RUN_COMMAND_SESSION_ACTION"
            /** Intent {@code String} extra for shell name of commands for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_SHELL_NAME = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_SHELL_NAME"; // Default: "com.exelyn.shell.RUN_COMMAND_SHELL_NAME"
            /** Intent {@code String} extra for the {@link ExecutionCommand.ShellCreateMode}  for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent. */
            public static final String EXTRA_SHELL_CREATE_MODE = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_SHELL_CREATE_MODE"; // Default: "com.exelyn.shell.RUN_COMMAND_SHELL_CREATE_MODE"
            /** Intent {@code String} extra for label of the command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_COMMAND_LABEL = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_COMMAND_LABEL"; // Default: "com.exelyn.shell.RUN_COMMAND_COMMAND_LABEL"
            /** Intent markdown {@code String} extra for description of the command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_COMMAND_DESCRIPTION = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_COMMAND_DESCRIPTION"; // Default: "com.exelyn.shell.RUN_COMMAND_COMMAND_DESCRIPTION"
            /** Intent markdown {@code String} extra for help of the command for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_COMMAND_HELP = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_COMMAND_HELP"; // Default: "com.exelyn.shell.RUN_COMMAND_COMMAND_HELP"
            /** Intent {@code Parcelable} extra for the pending intent that should be sent with the result of the execution command to the execute command caller for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_PENDING_INTENT = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_PENDING_INTENT"; // Default: "com.exelyn.shell.RUN_COMMAND_PENDING_INTENT"
            /** Intent {@code String} extra for the directory path in which to write the result of
             * the execution command for the execute command caller for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RESULT_DIRECTORY = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RESULT_DIRECTORY"; // Default: "com.exelyn.shell.RUN_COMMAND_RESULT_DIRECTORY"
            /** Intent {@code boolean} extra for whether the result should be written to a single file
             * or multiple files (err, errmsg, stdout, stderr, exit_code) in
             * {@link #EXTRA_RESULT_DIRECTORY} for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RESULT_SINGLE_FILE = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RESULT_SINGLE_FILE"; // Default: "com.exelyn.shell.RUN_COMMAND_RESULT_SINGLE_FILE"
            /** Intent {@code String} extra for the basename of the result file that should be created
             * in {@link #EXTRA_RESULT_DIRECTORY} if {@link #EXTRA_RESULT_SINGLE_FILE} is {@code true}
             * for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RESULT_FILE_BASENAME = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RESULT_FILE_BASENAME"; // Default: "com.exelyn.shell.RUN_COMMAND_RESULT_FILE_BASENAME"
            /** Intent {@code String} extra for the output {@link Formatter} format of the
             * {@link #EXTRA_RESULT_FILE_BASENAME} result file for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RESULT_FILE_OUTPUT_FORMAT = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RESULT_FILE_OUTPUT_FORMAT"; // Default: "com.exelyn.shell.RUN_COMMAND_RESULT_FILE_OUTPUT_FORMAT"
            /** Intent {@code String} extra for the error {@link Formatter} format of the
             * {@link #EXTRA_RESULT_FILE_BASENAME} result file for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RESULT_FILE_ERROR_FORMAT = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RESULT_FILE_ERROR_FORMAT"; // Default: "com.exelyn.shell.RUN_COMMAND_RESULT_FILE_ERROR_FORMAT"
            /** Intent {@code String} extra for the optional suffix of the result files that should be
             * created in {@link #EXTRA_RESULT_DIRECTORY} if {@link #EXTRA_RESULT_SINGLE_FILE} is
             * {@code false} for the RUN_COMMAND_SERVICE.ACTION_RUN_COMMAND intent */
            public static final String EXTRA_RESULT_FILES_SUFFIX = EXELYN_PACKAGE_NAME + ".RUN_COMMAND_RESULT_FILES_SUFFIX"; // Default: "com.exelyn.shell.RUN_COMMAND_RESULT_FILES_SUFFIX"

        }
    }


    /**
     * Exelyn:API app constants.
     */
    public static final class EXELYN_API_APP {

        /** Exelyn:API app main activity name. */
        public static final String EXELYN_API_MAIN_ACTIVITY_NAME = EXELYN_API_PACKAGE_NAME + ".activities.ExelynAPIMainActivity"; // Default: "com.exelyn.shell.api.activities.ExelynAPIMainActivity"

        /** Exelyn:API app launcher activity name. This is an `activity-alias` for {@link #EXELYN_API_MAIN_ACTIVITY_NAME} used for launchers with {@link Intent#CATEGORY_LAUNCHER}. */
        public static final String EXELYN_API_LAUNCHER_ACTIVITY_NAME = EXELYN_API_PACKAGE_NAME + ".activities.ExelynAPILauncherActivity"; // Default: "com.exelyn.shell.api.activities.ExelynAPILauncherActivity"

    }





    /**
     * Exelyn:Boot app constants.
     */
    public static final class EXELYN_BOOT_APP {

        /** Exelyn:Boot app main activity name. */
        public static final String EXELYN_BOOT_MAIN_ACTIVITY_NAME = EXELYN_BOOT_PACKAGE_NAME + ".activities.ExelynBootMainActivity"; // Default: "com.exelyn.shell.boot.activities.ExelynBootMainActivity"

        /** Exelyn:Boot app launcher activity name. This is an `activity-alias` for {@link #EXELYN_BOOT_MAIN_ACTIVITY_NAME} used for launchers with {@link Intent#CATEGORY_LAUNCHER}. */
        public static final String EXELYN_BOOT_LAUNCHER_ACTIVITY_NAME = EXELYN_BOOT_PACKAGE_NAME + ".activities.ExelynBootLauncherActivity"; // Default: "com.exelyn.shell.boot.activities.ExelynBootLauncherActivity"

    }





    /**
     * Exelyn:Float app constants.
     */
    public static final class EXELYN_FLOAT_APP {

        /** Exelyn:Float app core activity name. */
        public static final String EXELYN_FLOAT_ACTIVITY_NAME = EXELYN_FLOAT_PACKAGE_NAME + ".ExelynFloatActivity"; // Default: "com.exelyn.shell.window.ExelynFloatActivity"

        /** Exelyn:Float app core service name. */
        public static final String EXELYN_FLOAT_SERVICE_NAME = EXELYN_FLOAT_PACKAGE_NAME + ".ExelynFloatService"; // Default: "com.exelyn.shell.window.ExelynFloatService"

        /**
         * Exelyn:Float app core service.
         */
        public static final class EXELYN_FLOAT_SERVICE {

            /** Intent action to stop EXELYN_FLOAT_SERVICE. */
            public static final String ACTION_STOP_SERVICE = EXELYN_FLOAT_PACKAGE_NAME + ".ACTION_STOP_SERVICE"; // Default: "com.exelyn.shell.float.ACTION_STOP_SERVICE"

            /** Intent action to show float window. */
            public static final String ACTION_SHOW = EXELYN_FLOAT_PACKAGE_NAME + ".ACTION_SHOW"; // Default: "com.exelyn.shell.float.ACTION_SHOW"

            /** Intent action to hide float window. */
            public static final String ACTION_HIDE = EXELYN_FLOAT_PACKAGE_NAME + ".ACTION_HIDE"; // Default: "com.exelyn.shell.float.ACTION_HIDE"

        }

    }





    /**
     * Exelyn:Styling app constants.
     */
    public static final class EXELYN_STYLING_APP {

        /** Exelyn:Styling app core activity name. */
        public static final String EXELYN_STYLING_ACTIVITY_NAME = EXELYN_STYLING_PACKAGE_NAME + ".ExelynStyleActivity"; // Default: "com.exelyn.shell.styling.ExelynStyleActivity"


        /** Exelyn:Styling app main activity name. */
        public static final String EXELYN_STYLING_MAIN_ACTIVITY_NAME = EXELYN_STYLING_PACKAGE_NAME + ".activities.ExelynStylingMainActivity"; // Default: "com.exelyn.shell.styling.activities.ExelynStylingMainActivity"

        /** Exelyn:Styling app launcher activity name. This is an `activity-alias` for {@link #EXELYN_STYLING_MAIN_ACTIVITY_NAME} used for launchers with {@link Intent#CATEGORY_LAUNCHER}. */
        public static final String EXELYN_STYLING_LAUNCHER_ACTIVITY_NAME = EXELYN_STYLING_PACKAGE_NAME + ".activities.ExelynStylingLauncherActivity"; // Default: "com.exelyn.shell.styling.activities.ExelynStylingLauncherActivity"

    }





    /**
     * Exelyn:Tasker app constants.
     */
    public static final class EXELYN_TASKER_APP {

        /** Exelyn:Tasker app main activity name. */
        public static final String EXELYN_TASKER_MAIN_ACTIVITY_NAME = EXELYN_TASKER_PACKAGE_NAME + ".activities.ExelynTaskerMainActivity"; // Default: "com.exelyn.shell.tasker.activities.ExelynTaskerMainActivity"

        /** Exelyn:Tasker app launcher activity name. This is an `activity-alias` for {@link #EXELYN_TASKER_MAIN_ACTIVITY_NAME} used for launchers with {@link Intent#CATEGORY_LAUNCHER}. */
        public static final String EXELYN_TASKER_LAUNCHER_ACTIVITY_NAME = EXELYN_TASKER_PACKAGE_NAME + ".activities.ExelynTaskerLauncherActivity"; // Default: "com.exelyn.shell.tasker.activities.ExelynTaskerLauncherActivity"

    }





    /**
     * Exelyn:Widget app constants.
     */
    public static final class EXELYN_WIDGET_APP {

        /** Exelyn:Widget app main activity name. */
        public static final String EXELYN_WIDGET_MAIN_ACTIVITY_NAME = EXELYN_WIDGET_PACKAGE_NAME + ".activities.ExelynWidgetMainActivity"; // Default: "com.exelyn.shell.widget.activities.ExelynWidgetMainActivity"

        /** Exelyn:Widget app launcher activity name. This is an `activity-alias` for {@link #EXELYN_WIDGET_MAIN_ACTIVITY_NAME} used for launchers with {@link Intent#CATEGORY_LAUNCHER}. */
        public static final String EXELYN_WIDGET_LAUNCHER_ACTIVITY_NAME = EXELYN_WIDGET_PACKAGE_NAME + ".activities.ExelynWidgetLauncherActivity"; // Default: "com.exelyn.shell.widget.activities.ExelynWidgetLauncherActivity"


        /**  Intent {@code String} extra for the token of the Exelyn:Widget app shortcuts. */
        public static final String EXTRA_TOKEN_NAME = EXELYN_PACKAGE_NAME + ".shortcut.token"; // Default: "com.exelyn.shell.shortcut.token"


        /**
         * Exelyn:Widget app {@link android.appwidget.AppWidgetProvider} class.
         */
        public static final class EXELYN_WIDGET_PROVIDER {

            /** Intent action for if an item is clicked in the widget. */
            public static final String ACTION_WIDGET_ITEM_CLICKED = EXELYN_WIDGET_PACKAGE_NAME + ".ACTION_WIDGET_ITEM_CLICKED"; // Default: "com.exelyn.shell.widget.ACTION_WIDGET_ITEM_CLICKED"


            /** Intent action to refresh files in the widget. */
            public static final String ACTION_REFRESH_WIDGET = EXELYN_WIDGET_PACKAGE_NAME + ".ACTION_REFRESH_WIDGET"; // Default: "com.exelyn.shell.widget.ACTION_REFRESH_WIDGET"


            /**  Intent {@code String} extra for the file clicked for the EXELYN_WIDGET_PROVIDER.ACTION_WIDGET_ITEM_CLICKED intent. */
            public static final String EXTRA_FILE_CLICKED = EXELYN_WIDGET_PACKAGE_NAME + ".EXTRA_FILE_CLICKED"; // Default: "com.exelyn.shell.widget.EXTRA_FILE_CLICKED"

        }

    }

}
