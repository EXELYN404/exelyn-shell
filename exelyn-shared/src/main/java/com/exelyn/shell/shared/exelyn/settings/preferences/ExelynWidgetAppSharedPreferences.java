package com.exelyn.shell.shared.exelyn.settings.preferences;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.settings.preferences.AppSharedPreferences;
import com.exelyn.shell.shared.settings.preferences.SharedPreferenceUtils;
import com.exelyn.shell.shared.exelyn.ExelynUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynPreferenceConstants.EXELYN_WIDGET_APP;
import com.exelyn.shell.shared.exelyn.ExelynConstants;

import java.util.UUID;

public class ExelynWidgetAppSharedPreferences extends AppSharedPreferences {

    private static final String LOG_TAG = "ExelynWidgetAppSharedPreferences";

    private ExelynWidgetAppSharedPreferences(@NonNull Context context) {
        super(context,
            SharedPreferenceUtils.getPrivateSharedPreferences(context,
                ExelynConstants.EXELYN_WIDGET_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION),
            SharedPreferenceUtils.getPrivateAndMultiProcessSharedPreferences(context,
                ExelynConstants.EXELYN_WIDGET_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION));
    }

    /**
     * Get {@link ExelynWidgetAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_WIDGET_PACKAGE_NAME}.
     * @return Returns the {@link ExelynWidgetAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    @Nullable
    public static ExelynWidgetAppSharedPreferences build(@NonNull final Context context) {
        Context exelynWidgetPackageContext = PackageUtils.getContextForPackage(context, ExelynConstants.EXELYN_WIDGET_PACKAGE_NAME);
        if (exelynWidgetPackageContext == null)
            return null;
        else
            return new ExelynWidgetAppSharedPreferences(exelynWidgetPackageContext);
    }

    /**
     * Get the {@link ExelynWidgetAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_WIDGET_PACKAGE_NAME}.
     * @param exitAppOnError If {@code true} and failed to get package context, then a dialog will
     *                       be shown which when dismissed will exit the app.
     * @return Returns the {@link ExelynWidgetAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    public static ExelynWidgetAppSharedPreferences build(@NonNull final Context context, final boolean exitAppOnError) {
        Context exelynWidgetPackageContext = ExelynUtils.getContextForPackageOrExitApp(context, ExelynConstants.EXELYN_WIDGET_PACKAGE_NAME, exitAppOnError);
        if (exelynWidgetPackageContext == null)
            return null;
        else
            return new ExelynWidgetAppSharedPreferences(exelynWidgetPackageContext);
    }



    public static String getGeneratedToken(@NonNull Context context) {
        ExelynWidgetAppSharedPreferences preferences = ExelynWidgetAppSharedPreferences.build(context, true);
        if (preferences == null) return null;
        return preferences.getGeneratedToken();
    }

    public String getGeneratedToken() {
        String token =  SharedPreferenceUtils.getString(mSharedPreferences, EXELYN_WIDGET_APP.KEY_TOKEN, null, true);
        if (token == null) {
            token = UUID.randomUUID().toString();
            SharedPreferenceUtils.setString(mSharedPreferences, EXELYN_WIDGET_APP.KEY_TOKEN, token, true);
        }
        return token;
    }



    public int getLogLevel(boolean readFromFile) {
        if (readFromFile)
            return SharedPreferenceUtils.getInt(mMultiProcessSharedPreferences, EXELYN_WIDGET_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
        else
            return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_WIDGET_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
    }

    public void setLogLevel(Context context, int logLevel, boolean commitToFile) {
        logLevel = Logger.setLogLevel(context, logLevel);
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_WIDGET_APP.KEY_LOG_LEVEL, logLevel, commitToFile);
    }

}
