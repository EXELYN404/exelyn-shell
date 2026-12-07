package com.exelyn.shell.app;

import android.app.Application;
import android.content.Context;

import com.exelyn.shell.BuildConfig;
import com.exelyn.shell.shared.errors.Error;
import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.exelyn.ExelynBootstrap;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.crash.ExelynCrashUtils;
import com.exelyn.shell.shared.exelyn.file.ExelynFileUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.settings.properties.ExelynAppSharedProperties;
import com.exelyn.shell.shared.exelyn.shell.command.environment.ExelynShellEnvironment;
import com.exelyn.shell.shared.exelyn.shell.am.ExelynAmSocketServer;
import com.exelyn.shell.shared.exelyn.shell.ExelynShellManager;
import com.exelyn.shell.shared.exelyn.theme.ExelynThemeUtils;

public class ExelynApplication extends Application {

    private static final String LOG_TAG = "ExelynApplication";

    public void onCreate() {
        super.onCreate();

        Context context = getApplicationContext();

        // Set crash handler for the app
        ExelynCrashUtils.setDefaultCrashHandler(this);

        // Set log config for the app
        setLogConfig(context);

        Logger.logDebug("Starting Application");

        // Set ExelynBootstrap.EXELYN_APP_PACKAGE_MANAGER and ExelynBootstrap.EXELYN_APP_PACKAGE_VARIANT
        ExelynBootstrap.setExelynPackageManagerAndVariant(BuildConfig.EXELYN_PACKAGE_VARIANT);

        // Init app wide SharedProperties loaded from exelyn.properties
        ExelynAppSharedProperties properties = ExelynAppSharedProperties.init(context);

        // Init app wide shell manager
        ExelynShellManager shellManager = ExelynShellManager.init(context);

        // Set NightMode.APP_NIGHT_MODE
        ExelynThemeUtils.setAppNightMode(properties.getNightMode());

        // Check and create exelyn files directory. If failed to access it like in case of secondary
        // user or external sd card installation, then don't run files directory related code
        Error error = ExelynFileUtils.isExelynFilesDirectoryAccessible(this, true, true);
        boolean isExelynFilesDirectoryAccessible = error == null;
        if (isExelynFilesDirectoryAccessible) {
            Logger.logInfo(LOG_TAG, "Exelyn files directory is accessible");

            error = ExelynFileUtils.isAppsExelynAppDirectoryAccessible(true, true);
            if (error != null) {
                Logger.logErrorExtended(LOG_TAG, "Create apps/exelyn-app directory failed\n" + error);
                return;
            }

            // Setup exelyn-am-socket server
            ExelynAmSocketServer.setupExelynAmSocketServer(context);
        } else {
            Logger.logErrorExtended(LOG_TAG, "Exelyn files directory is not accessible\n" + error);
        }

        // Init ExelynShellEnvironment constants and caches after everything has been setup including exelyn-am-socket server
        ExelynShellEnvironment.init(this);

        if (isExelynFilesDirectoryAccessible) {
            ExelynShellEnvironment.writeEnvironmentToFile(this);
        }
    }

    public static void setLogConfig(Context context) {
        Logger.setDefaultLogTag(ExelynConstants.EXELYN_APP_NAME);

        // Load the log level from shared preferences and set it to the {@link Logger.CURRENT_LOG_LEVEL}
        ExelynAppSharedPreferences preferences = ExelynAppSharedPreferences.build(context);
        if (preferences == null) return;
        preferences.setLogLevel(null, preferences.getLogLevel());
    }

}
