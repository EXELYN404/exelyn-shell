package com.exelyn.shell.shared.exelyn.theme;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.exelyn.shell.shared.exelyn.settings.properties.ExelynPropertyConstants;
import com.exelyn.shell.shared.exelyn.settings.properties.ExelynSharedProperties;
import com.exelyn.shell.shared.theme.NightMode;

public class ExelynThemeUtils {

    /** Get the {@link ExelynPropertyConstants#KEY_NIGHT_MODE} value from the properties file on disk
     * and set it to app wide night mode value. */
    public static void setAppNightMode(@NonNull Context context) {
        NightMode.setAppNightMode(ExelynSharedProperties.getNightMode(context));
    }

    /** Set name as app wide night mode value. */
    public static void setAppNightMode(@Nullable String name) {
        NightMode.setAppNightMode(name);
    }

}
