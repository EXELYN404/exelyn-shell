package com.exelyn.shell.shared.exelyn.shell.command.environment;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.android.SELinuxUtils;
import com.exelyn.shell.shared.data.DataUtils;
import com.exelyn.shell.shared.shell.command.environment.ShellEnvironmentUtils;
import com.exelyn.shell.shared.exelyn.ExelynBootstrap;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.ExelynUtils;
import com.exelyn.shell.shared.exelyn.shell.am.ExelynAmSocketServer;

import java.util.HashMap;

/**
 * Environment for {@link ExelynConstants#EXELYN_PACKAGE_NAME} app.
 */
public class ExelynAppShellEnvironment {

    /** Exelyn app environment variables. */
    public static HashMap<String, String> exelynAppEnvironment;

    /** Environment variable for the Exelyn app version. */
    public static final String ENV_EXELYN_VERSION = ExelynConstants.EXELYN_ENV_PREFIX_ROOT + "_VERSION";

    /** Environment variable prefix for the Exelyn app. */
    public static final String EXELYN_APP_ENV_PREFIX = ExelynConstants.EXELYN_ENV_PREFIX_ROOT + "_APP__";

    /** Environment variable for the Exelyn app version name. */
    public static final String ENV_EXELYN_APP__VERSION_NAME = EXELYN_APP_ENV_PREFIX + "VERSION_NAME";
    /** Environment variable for the Exelyn app version code. */
    public static final String ENV_EXELYN_APP__VERSION_CODE = EXELYN_APP_ENV_PREFIX + "VERSION_CODE";
    /** Environment variable for the Exelyn app package name. */
    public static final String ENV_EXELYN_APP__PACKAGE_NAME = EXELYN_APP_ENV_PREFIX + "PACKAGE_NAME";
    /** Environment variable for the Exelyn app process id. */
    public static final String ENV_EXELYN_APP__PID = EXELYN_APP_ENV_PREFIX + "PID";
    /** Environment variable for the Exelyn app uid. */
    public static final String ENV_EXELYN_APP__UID = EXELYN_APP_ENV_PREFIX + "UID";
    /** Environment variable for the Exelyn app targetSdkVersion. */
    public static final String ENV_EXELYN_APP__TARGET_SDK = EXELYN_APP_ENV_PREFIX + "TARGET_SDK";
    /** Environment variable for the Exelyn app is debuggable apk build. */
    public static final String ENV_EXELYN_APP__IS_DEBUGGABLE_BUILD = EXELYN_APP_ENV_PREFIX + "IS_DEBUGGABLE_BUILD";
    /** Environment variable for the Exelyn app {@link ExelynConstants} APK_RELEASE_*. */
    public static final String ENV_EXELYN_APP__APK_RELEASE = EXELYN_APP_ENV_PREFIX + "APK_RELEASE";
    /** Environment variable for the Exelyn app install path. */
    public static final String ENV_EXELYN_APP__APK_PATH = EXELYN_APP_ENV_PREFIX + "APK_PATH";
    /** Environment variable for the Exelyn app is installed on external/portable storage. */
    public static final String ENV_EXELYN_APP__IS_INSTALLED_ON_EXTERNAL_STORAGE = EXELYN_APP_ENV_PREFIX + "IS_INSTALLED_ON_EXTERNAL_STORAGE";

    /** Environment variable for the Exelyn app process selinux context. */
    public static final String ENV_EXELYN_APP__SE_PROCESS_CONTEXT = EXELYN_APP_ENV_PREFIX + "SE_PROCESS_CONTEXT";
    /** Environment variable for the Exelyn app data files selinux context. */
    public static final String ENV_EXELYN_APP__SE_FILE_CONTEXT = EXELYN_APP_ENV_PREFIX + "SE_FILE_CONTEXT";
    /** Environment variable for the Exelyn app seInfo tag found in selinux policy used to set app process and app data files selinux context. */
    public static final String ENV_EXELYN_APP__SE_INFO = EXELYN_APP_ENV_PREFIX + "SE_INFO";
    /** Environment variable for the Exelyn app user id. */
    public static final String ENV_EXELYN_APP__USER_ID = EXELYN_APP_ENV_PREFIX + "USER_ID";
    /** Environment variable for the Exelyn app profile owner. */
    public static final String ENV_EXELYN_APP__PROFILE_OWNER = EXELYN_APP_ENV_PREFIX + "PROFILE_OWNER";

    /** Environment variable for the Exelyn app {@link ExelynBootstrap#EXELYN_APP_PACKAGE_MANAGER}. */
    public static final String ENV_EXELYN_APP__PACKAGE_MANAGER = EXELYN_APP_ENV_PREFIX + "PACKAGE_MANAGER";
    /** Environment variable for the Exelyn app {@link ExelynBootstrap#EXELYN_APP_PACKAGE_VARIANT}. */
    public static final String ENV_EXELYN_APP__PACKAGE_VARIANT = EXELYN_APP_ENV_PREFIX + "PACKAGE_VARIANT";
    /** Environment variable for the Exelyn app files directory. */
    public static final String ENV_EXELYN_APP__FILES_DIR = EXELYN_APP_ENV_PREFIX + "FILES_DIR";


    /** Environment variable for the Exelyn app {@link ExelynAmSocketServer#getExelynAppAMSocketServerEnabled(Context)}. */
    public static final String ENV_EXELYN_APP__AM_SOCKET_SERVER_ENABLED = EXELYN_APP_ENV_PREFIX + "AM_SOCKET_SERVER_ENABLED";



    /** Get shell environment for Exelyn app. */
    @Nullable
    public static HashMap<String, String> getEnvironment(@NonNull Context currentPackageContext) {
        setExelynAppEnvironment(currentPackageContext);
        return exelynAppEnvironment;
    }

    /** Set Exelyn app environment variables in {@link #exelynAppEnvironment}. */
    public synchronized static void setExelynAppEnvironment(@NonNull Context currentPackageContext) {
        boolean isExelynApp = ExelynConstants.EXELYN_PACKAGE_NAME.equals(currentPackageContext.getPackageName());

        // If current package context is of exelyn app and its environment is already set, then no need to set again since it won't change
        // Other apps should always set environment again since exelyn app may be installed/updated/deleted in background
        if (exelynAppEnvironment != null && isExelynApp)
            return;

        exelynAppEnvironment = null;

        String packageName = ExelynConstants.EXELYN_PACKAGE_NAME;
        PackageInfo packageInfo = PackageUtils.getPackageInfoForPackage(currentPackageContext, packageName);
        if (packageInfo == null) return;
        ApplicationInfo applicationInfo = PackageUtils.getApplicationInfoForPackage(currentPackageContext, packageName);
        if (applicationInfo == null || !applicationInfo.enabled) return;

        HashMap<String, String> environment = new HashMap<>();

        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_VERSION, PackageUtils.getVersionNameForPackage(packageInfo));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__VERSION_NAME, PackageUtils.getVersionNameForPackage(packageInfo));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__VERSION_CODE, String.valueOf(PackageUtils.getVersionCodeForPackage(packageInfo)));

        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__PACKAGE_NAME, packageName);
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__PID, ExelynUtils.getExelynAppPID(currentPackageContext));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__UID, String.valueOf(PackageUtils.getUidForPackage(applicationInfo)));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__TARGET_SDK, String.valueOf(PackageUtils.getTargetSDKForPackage(applicationInfo)));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__IS_DEBUGGABLE_BUILD, PackageUtils.isAppForPackageADebuggableBuild(applicationInfo));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__APK_PATH, PackageUtils.getBaseAPKPathForPackage(applicationInfo));
        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__IS_INSTALLED_ON_EXTERNAL_STORAGE, PackageUtils.isAppInstalledOnExternalStorage(applicationInfo));

        putExelynAPKSignature(currentPackageContext, environment);

        Context exelynPackageContext = ExelynUtils.getExelynPackageContext(currentPackageContext);
        if (exelynPackageContext != null) {
            // An app that does not have the same sharedUserId as exelyn app will not be able to get
            // get exelyn context's classloader to get BuildConfig.EXELYN_PACKAGE_VARIANT via reflection.
            // Check ExelynBootstrap.setExelynPackageManagerAndVariantFromExelynApp()
            if (ExelynBootstrap.EXELYN_APP_PACKAGE_MANAGER != null)
                environment.put(ENV_EXELYN_APP__PACKAGE_MANAGER, ExelynBootstrap.EXELYN_APP_PACKAGE_MANAGER.getName());
            if (ExelynBootstrap.EXELYN_APP_PACKAGE_VARIANT != null)
                environment.put(ENV_EXELYN_APP__PACKAGE_VARIANT, ExelynBootstrap.EXELYN_APP_PACKAGE_VARIANT.getName());

            // Will not be set for plugins
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__AM_SOCKET_SERVER_ENABLED,
                ExelynAmSocketServer.getExelynAppAMSocketServerEnabled(currentPackageContext));

            String filesDirPath = currentPackageContext.getFilesDir().getAbsolutePath();
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__FILES_DIR, filesDirPath);

            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__SE_PROCESS_CONTEXT, SELinuxUtils.getContext());
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__SE_FILE_CONTEXT, SELinuxUtils.getFileContext(filesDirPath));

            String seInfoUser = PackageUtils.getApplicationInfoSeInfoUserForPackage(applicationInfo);
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__SE_INFO, PackageUtils.getApplicationInfoSeInfoForPackage(applicationInfo) +
                (DataUtils.isNullOrEmpty(seInfoUser) ? "" : seInfoUser));

            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__USER_ID, String.valueOf(PackageUtils.getUserIdForPackage(currentPackageContext)));
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__PROFILE_OWNER, PackageUtils.getProfileOwnerPackageNameForUser(currentPackageContext));
        }

        exelynAppEnvironment = environment;
    }

    /** Put {@link #ENV_EXELYN_APP__APK_RELEASE} in {@code environment}. */
    public static void putExelynAPKSignature(@NonNull Context currentPackageContext,
                                             @NonNull HashMap<String, String> environment) {
        String signingCertificateSHA256Digest = PackageUtils.getSigningCertificateSHA256DigestForPackage(currentPackageContext,
            ExelynConstants.EXELYN_PACKAGE_NAME);
        if (signingCertificateSHA256Digest != null) {
            ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_APP__APK_RELEASE,
                ExelynUtils.getAPKRelease(signingCertificateSHA256Digest).replaceAll("[^a-zA-Z]", "_").toUpperCase());
        }
    }

    /** Update {@link #ENV_EXELYN_APP__AM_SOCKET_SERVER_ENABLED} value in {@code environment}. */
    public synchronized static void updateExelynAppAMSocketServerEnabled(@NonNull Context currentPackageContext) {
        if (exelynAppEnvironment == null) return;
        exelynAppEnvironment.remove(ENV_EXELYN_APP__AM_SOCKET_SERVER_ENABLED);
        ShellEnvironmentUtils.putToEnvIfSet(exelynAppEnvironment, ENV_EXELYN_APP__AM_SOCKET_SERVER_ENABLED,
            ExelynAmSocketServer.getExelynAppAMSocketServerEnabled(currentPackageContext));
    }

}
