package com.exelyn.shell.shared.exelyn.settings.preferences;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.data.DataUtils;
import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.settings.preferences.AppSharedPreferences;
import com.exelyn.shell.shared.settings.preferences.SharedPreferenceUtils;
import com.exelyn.shell.shared.exelyn.ExelynUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynPreferenceConstants.EXELYN_FLOAT_APP;
import com.exelyn.shell.shared.exelyn.ExelynConstants;

public class ExelynFloatAppSharedPreferences extends AppSharedPreferences {

    private int MIN_FONTSIZE;
    private int MAX_FONTSIZE;
    private int DEFAULT_FONTSIZE;

    private static final String LOG_TAG = "ExelynFloatAppSharedPreferences";

    private ExelynFloatAppSharedPreferences(@NonNull Context context) {
        super(context,
            SharedPreferenceUtils.getPrivateSharedPreferences(context,
                ExelynConstants.EXELYN_FLOAT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION),
            SharedPreferenceUtils.getPrivateAndMultiProcessSharedPreferences(context,
                ExelynConstants.EXELYN_FLOAT_DEFAULT_PREFERENCES_FILE_BASENAME_WITHOUT_EXTENSION));

        setFontVariables(context);
    }

    /**
     * Get {@link ExelynFloatAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_FLOAT_PACKAGE_NAME}.
     * @return Returns the {@link ExelynFloatAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    @Nullable
    public static ExelynFloatAppSharedPreferences build(@NonNull final Context context) {
        Context exelynFloatPackageContext = PackageUtils.getContextForPackage(context, ExelynConstants.EXELYN_FLOAT_PACKAGE_NAME);
        if (exelynFloatPackageContext == null)
            return null;
        else
            return new ExelynFloatAppSharedPreferences(exelynFloatPackageContext);
    }

    /**
     * Get {@link ExelynFloatAppSharedPreferences}.
     *
     * @param context The {@link Context} to use to get the {@link Context} of the
     *                {@link ExelynConstants#EXELYN_FLOAT_PACKAGE_NAME}.
     * @param exitAppOnError If {@code true} and failed to get package context, then a dialog will
     *                       be shown which when dismissed will exit the app.
     * @return Returns the {@link ExelynFloatAppSharedPreferences}. This will {@code null} if an exception is raised.
     */
    public static ExelynFloatAppSharedPreferences build(@NonNull final Context context, final boolean exitAppOnError) {
        Context exelynFloatPackageContext = ExelynUtils.getContextForPackageOrExitApp(context, ExelynConstants.EXELYN_FLOAT_PACKAGE_NAME, exitAppOnError);
        if (exelynFloatPackageContext == null)
            return null;
        else
            return new ExelynFloatAppSharedPreferences(exelynFloatPackageContext);
    }



    public int getWindowX() {
        return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_X, 200);

    }

    public void setWindowX(int value) {
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_X, value, false);
    }

    public int getWindowY() {
        return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_Y, 200);

    }

    public void setWindowY(int value) {
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_Y, value, false);
    }



    public int getWindowWidth() {
        return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_WIDTH, 500);

    }

    public void setWindowWidth(int value) {
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_WIDTH, value, false);
    }

    public int getWindowHeight() {
        return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_HEIGHT, 500);

    }

    public void setWindowHeight(int value) {
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_WINDOW_HEIGHT, value, false);
    }



    public void setFontVariables(Context context) {
        int[] sizes = ExelynAppSharedPreferences.getDefaultFontSizes(context);

        DEFAULT_FONTSIZE = sizes[0];
        MIN_FONTSIZE = sizes[1];
        MAX_FONTSIZE = sizes[2];
    }

    public int getFontSize() {
        int fontSize = SharedPreferenceUtils.getIntStoredAsString(mSharedPreferences, EXELYN_FLOAT_APP.KEY_FONTSIZE, DEFAULT_FONTSIZE);
        return DataUtils.clamp(fontSize, MIN_FONTSIZE, MAX_FONTSIZE);
    }

    public void setFontSize(int value) {
        SharedPreferenceUtils.setIntStoredAsString(mSharedPreferences, EXELYN_FLOAT_APP.KEY_FONTSIZE, value, false);
    }

    public void changeFontSize(boolean increase) {
        int fontSize = getFontSize();

        fontSize += (increase ? 1 : -1) * 2;
        fontSize = Math.max(MIN_FONTSIZE, Math.min(fontSize, MAX_FONTSIZE));

        setFontSize(fontSize);
    }


    public int getLogLevel(boolean readFromFile) {
        if (readFromFile)
            return SharedPreferenceUtils.getInt(mMultiProcessSharedPreferences, EXELYN_FLOAT_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
        else
            return SharedPreferenceUtils.getInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_LOG_LEVEL, Logger.DEFAULT_LOG_LEVEL);
    }

    public void setLogLevel(Context context, int logLevel, boolean commitToFile) {
        logLevel = Logger.setLogLevel(context, logLevel);
        SharedPreferenceUtils.setInt(mSharedPreferences, EXELYN_FLOAT_APP.KEY_LOG_LEVEL, logLevel, commitToFile);
    }


    public boolean isTerminalViewKeyLoggingEnabled(boolean readFromFile) {
        if (readFromFile)
            return SharedPreferenceUtils.getBoolean(mMultiProcessSharedPreferences, EXELYN_FLOAT_APP.KEY_TERMINAL_VIEW_KEY_LOGGING_ENABLED, EXELYN_FLOAT_APP.DEFAULT_VALUE_TERMINAL_VIEW_KEY_LOGGING_ENABLED);
        else
            return SharedPreferenceUtils.getBoolean(mSharedPreferences, EXELYN_FLOAT_APP.KEY_TERMINAL_VIEW_KEY_LOGGING_ENABLED, EXELYN_FLOAT_APP.DEFAULT_VALUE_TERMINAL_VIEW_KEY_LOGGING_ENABLED);
    }

    public void setTerminalViewKeyLoggingEnabled(boolean value, boolean commitToFile) {
        SharedPreferenceUtils.setBoolean(mSharedPreferences, EXELYN_FLOAT_APP.KEY_TERMINAL_VIEW_KEY_LOGGING_ENABLED, value, commitToFile);
    }

}
