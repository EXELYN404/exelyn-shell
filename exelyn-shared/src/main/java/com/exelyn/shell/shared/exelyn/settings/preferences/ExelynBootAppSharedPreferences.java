package com.exelyn.shell.shared.exelyn.settings.preferences;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.settings.preferences.AppSharedPreferences;
import com.exelyn.shell.shared.settings.preferences.SharedPreferenceUtils;
import com.exelyn.shell.shared.exelyn.ExelynUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynPreferenceConstants.EXELYN_BOOT_APP;
import com.exelyn.shell.shared.exelyn.ExelynConstants;

public class ExelynBootAppSharedPreferences extends AppSharedPreferences {

    private static final String LOG_TAG = "ExelynBootAppSharedPreferences";

    private ExelynBootAppSharedPreferences(@NonNull Context context) {
        super(context,
            SharedPreferenceUtils.getPrivateSharedPreferences(context,
                ExelynConstants.EXELYN_BOOT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION),
            SharedPreferenceUtils.getPrivateAndMultiProcessSharedPreferences(context,
                ExelynConstants.EXELYN_BOOT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION));
    }

    /**
     * Get {@link ExelynBootAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_BOOT_PACKAGE_NAME}.
     * @return Returns the {@link ExelynBootAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    @Nullable
    public static ExelynBootAppSharedPreferences build(@NonNull final Context context) {
        Context exelynBootPackageContext = PackageUtils.getContextForPackage(context, ExelynConstants.EXELYN_BOOT_PACKAGE_NAME);
        if (exelynBootPackageContext == null)
            return null;
        else
            return new ExelynBootAppSharedPreferences(exelynBootPackageContext);
    }

    /**
     * Get {@link ExelynBootAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_BOOT_PACKAGE_NAME}.
     * @param exitAppOnError If {@code true} and failed to get package context, then a dialog will
     *                       be shown which when dismissed will exit the app.
     * @return Returns the {@link ExelynBootAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    public static ExelynBootAppSharedPreferences build(@NonNull final Context context, final boolean exitAppOnError) {
        Context exelynBootPackageContext = ExelynUtils.getContextForPackageOrExitApp(context, ExelynConstants.EXELYN_BOOT_PACKAGE_NAME, exitAppOnError);
        if (exelynBootPackageContext == null)
            return null;
        else
            return new ExelynBootAppSharedPreferences(exelynBootPackageContext);
    }



    public int getLogLevel(boolean readFromFile) {
        if (readFromFile)
            return SharedPreferenceUtils.getInt(mMultiProcessSharedPreferences, EXELYN_BOOT_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
        else
            return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_BOOT_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
    }

    public void setLogLevel(Context context, int logLevel, boolean commitToFile) {
        logLevel = Logger.setLogLevel(context, logLevel);
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_BOOT_APP.KEY_LOG_LEVEL, logLevel, commitToFile);
    }

}
