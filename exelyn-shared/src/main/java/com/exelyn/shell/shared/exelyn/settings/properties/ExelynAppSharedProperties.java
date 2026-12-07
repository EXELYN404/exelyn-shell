package com.exelyn.shell.shared.exelyn.settings.properties;

import android.content.Context;

import androidx.annotation.NonNull;

import com.exelyn.shell.shared.exelyn.ExelynConstants;

public class ExelynAppSharedProperties extends ExelynSharedProperties {

    private static ExelynAppSharedProperties properties;


    private ExelynAppSharedProperties(@NonNull Context context) {
        super(context, ExelynConstants.EXELYN_APP_NAME,
            ExelynConstants.EXELYN_PROPERTIES_FILE_PATHS_LIST, ExelynPropertyConstants.EXELYN_APP_PROPERTIES_LIST,
            new ExelynSharedProperties.SharedPropertiesParserClient());
    }

    /**
     * Initialize the {@link #properties} and load properties from disk.
     *
     * @param context The {@link Context} for operations.
     * @return Returns the {@link ExelynAppSharedProperties}.
     */
    public static ExelynAppSharedProperties init(@NonNull Context context) {
        if (properties == null)
            properties = new ExelynAppSharedProperties(context);

        return properties;
    }

    /**
     * Get the {@link #properties}.
     *
     * @return Returns the {@link ExelynAppSharedProperties}.
     */
    public static ExelynAppSharedProperties getProperties() {
        return properties;
    }

}
