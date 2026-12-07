package com.exelyn.shell.shared.exelyn.shell.command.environment;

import android.content.Context;
import android.content.pm.PackageInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.shell.command.environment.ShellEnvironmentUtils;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.ExelynUtils;

import java.util.HashMap;

/**
 * Environment for {@link ExelynConstants#EXELYN_API_PACKAGE_NAME} app.
 */
public class ExelynAPIShellEnvironment {

    /** Environment variable prefix for the Exelyn:API app. */
    public static final String EXELYN_API_APP_ENV_PREFIX = ExelynConstants.EXELYN_ENV_PREFIX_ROOT + "_API_APP__";

    /** Environment variable for the Exelyn:API app version. */
    public static final String ENV_EXELYN_API_APP__VERSION_NAME = EXELYN_API_APP_ENV_PREFIX + "VERSION_NAME";

    /** Get shell environment for Exelyn:API app. */
    @Nullable
    public static HashMap<String, String> getEnvironment(@NonNull Context currentPackageContext) {
        if (ExelynUtils.isExelynAPIAppInstalled(currentPackageContext) != null) return null;

        String packageName = ExelynConstants.EXELYN_API_PACKAGE_NAME;
        PackageInfo packageInfo = PackageUtils.getPackageInfoForPackage(currentPackageContext, packageName);
        if (packageInfo == null) return null;

        HashMap<String, String> environment = new HashMap<>();

        ShellEnvironmentUtils.putToEnvIfSet(environment, ENV_EXELYN_API_APP__VERSION_NAME, PackageUtils.getVersionNameForPackage(packageInfo));

        return environment;
    }

}
