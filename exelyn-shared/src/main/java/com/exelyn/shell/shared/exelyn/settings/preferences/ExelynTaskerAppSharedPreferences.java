package com.exelyn.shell.shared.exelyn.settings.preferences;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.settings.preferences.AppSharedPreferences;
import com.exelyn.shell.shared.settings.preferences.SharedPreferenceUtils;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.ExelynUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynPreferenceConstants.EXELYN_TASKER_APP;
import com.exelyn.shell.shared.logger.Logger;

public class ExelynTaskerAppSharedPreferences extends AppSharedPreferences {

    private static final String LOG_TAG = "ExelynTaskerAppSharedPreferences";

    private  ExelynTaskerAppSharedPreferences(@NonNull Context context) {
        super(context,
            SharedPreferenceUtils.getPrivateSharedPreferences(context,
                ExelynConstants.EXELYN_TASKER_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION),
            SharedPreferenceUtils.getPrivateAndMultiProcessSharedPreferences(context,
                ExelynConstants.EXELYN_TASKER_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION));
    }

    /**
     * Get {@link ExelynTaskerAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_TASKER_PACKAGE_NAME}.
     * @return Returns the {@link ExelynTaskerAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    @Nullable
    public static ExelynTaskerAppSharedPreferences build(@NonNull final Context context) {
        Context exelynTaskerPackageContext = PackageUtils.getContextForPackage(context, ExelynConstants.EXELYN_TASKER_PACKAGE_NAME);
        if (exelynTaskerPackageContext == null)
            return null;
        else
            return new ExelynTaskerAppSharedPreferences(exelynTaskerPackageContext);
    }

    /**
     * Get {@link ExelynTaskerAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_TASKER_PACKAGE_NAME}.
     * @param exitAppOnError If {@code true} and failed to get package context, then a dialog will
     *                       be shown which when dismissed will exit the app.
     * @return Returns the {@link ExelynTaskerAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    public static  ExelynTaskerAppSharedPreferences build(@NonNull final Context context, final boolean exitAppOnError) {
        Context exelynTaskerPackageContext = ExelynUtils.getContextForPackageOrExitApp(context, ExelynConstants.EXELYN_TASKER_PACKAGE_NAME, exitAppOnError);
        if (exelynTaskerPackageContext == null)
            return null;
        else
            return new ExelynTaskerAppSharedPreferences(exelynTaskerPackageContext);
    }



    public int getLogLevel(boolean readFromFile) {
        if (readFromFile)
            return SharedPreferenceUtils.getInt(mMultiProcessSharedPreferences, EXELYN_TASKER_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
        else
            return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_TASKER_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
    }

    public void setLogLevel(Context context, int logLevel, boolean commitToFile) {
        logLevel = Logger.setLogLevel(context, logLevel);
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_TASKER_APP.KEY_LOG_LEVEL, logLevel, commitToFile);
    }



    public int getLastPendingIntentRequestCode() {
        return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_TASKER_APP.KEY_LAST_PENDING_INTENT_REQUEST_CODE, EXELYN_TASKER_APP.DEFAULT_VALUE_KEY_LAST_PENDING_INTENT_REQUEST_CODE);
    }

    public void setLastPendingIntentRequestCode(int lastPendingIntentRequestCode) {
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_TASKER_APP.KEY_LAST_PENDING_INTENT_REQUEST_CODE, lastPendingIntentRequestCode, false);
    }

}
