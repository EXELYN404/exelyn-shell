package com.exelyn.shell.shared.exelyn.notification;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.graphics.drawable.Icon;
import android.os.Build;

import androidx.annotation.Nullable;

import com.exelyn.shell.shared.R;
import com.exelyn.shell.shared.android.resource.ResourceUtils;
import com.exelyn.shell.shared.notification.NotificationUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynPreferenceConstants;
import com.exelyn.shell.shared.exelyn.ExelynConstants;

public class ExelynNotificationUtils {
    /**
     * Try to get the next unique notification id that isn't already being used by the app.
     *
     * Exelyn app and its plugin must use unique notification ids from the same pool due to usage of android:sharedUserId.
     * https://commonsware.com/blog/2017/06/07/jobscheduler-job-ids-libraries.html
     *
     * @param context The {@link Context} for operations.
     * @return Returns the notification id that should be safe to use.
     */
    public synchronized static int getNextNotificationId(final Context context) {
        if (context == null) return ExelynPreferenceConstants.EXELYN_APP.DEFAULT_VALUE_KEY_LAST_NOTIFICATION_ID;

        ExelynAppSharedPreferences preferences = ExelynAppSharedPreferences.build(context);
        if (preferences == null) return ExelynPreferenceConstants.EXELYN_APP.DEFAULT_VALUE_KEY_LAST_NOTIFICATION_ID;

        int lastNotificationId = preferences.getLastNotificationId();

        int nextNotificationId = lastNotificationId + 1;
        while(nextNotificationId == ExelynConstants.EXELYN_APP_NOTIFICATION_ID || nextNotificationId == ExelynConstants.EXELYN_RUN_COMMAND_NOTIFICATION_ID) {
            nextNotificationId++;
        }

        if (nextNotificationId == Integer.MAX_VALUE || nextNotificationId < 0)
            nextNotificationId = ExelynPreferenceConstants.EXELYN_APP.DEFAULT_VALUE_KEY_LAST_NOTIFICATION_ID;

        preferences.setLastNotificationId(nextNotificationId);
        return nextNotificationId;
    }

    /**
     * Get {@link Notification.Builder} for exelyn app or its plugin.
     *
     * @param currentPackageContext The {@link Context} of current package.
     * @param exelynPackageContext The {@link Context} of exelyn package.
     * @param channelId The channel id for the notification.
     * @param priority The priority for the notification.
     * @param title The title for the notification.
     * @param notificationText The second line text of the notification.
     * @param notificationBigText The full text of the notification that may optionally be styled.
     * @param contentIntent The {@link PendingIntent} which should be sent when notification is clicked.
     * @param deleteIntent The {@link PendingIntent} which should be sent when notification is deleted.
     * @param notificationMode The notification mode. It must be one of {@code NotificationUtils.NOTIFICATION_MODE_*}.
     * @return Returns the {@link Notification.Builder}.
     */
    @Nullable
    public static Notification.Builder getExelynOrPluginAppNotificationBuilder(final Context currentPackageContext,
                                                                                 final Context exelynPackageContext,
                                                                                 final String channelId,
                                                                                 final int priority,
                                                                                 final CharSequence title,
                                                                                 final CharSequence notificationText,
                                                                                 final CharSequence notificationBigText,
                                                                                 final PendingIntent contentIntent,
                                                                                 final PendingIntent deleteIntent,
                                                                                 final int notificationMode) {
        Notification.Builder builder =  NotificationUtils.geNotificationBuilder(exelynPackageContext,
            channelId, priority,
            title, notificationText, notificationBigText, contentIntent, deleteIntent, notificationMode);

        if (builder == null)  return null;

        // Enable timestamp
        builder.setShowWhen(true);

        // Set notification icon
        // If a notification is to be shown by a exelyn plugin app, then we can't use the drawable
        // resource id for the plugin app with setSmallIcon(@DrawableRes int icon) since notification
        // is shown with exelynPackageContext and exelyn-app package would have a different id and
        // when android tries to load the drawable an exception would be thrown and notification will
        // not be thrown.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Set Icon instead of drawable resource id
            builder.setSmallIcon(Icon.createWithResource(currentPackageContext, R.drawable.ic_error_notification));
        } else {
            // Set drawable resource id used by exelyn-app package
            Integer iconResId = ResourceUtils.getDrawableResourceId(exelynPackageContext, "ic_error_notification",
                exelynPackageContext.getPackageName(), true);
            if (iconResId != null)
                builder.setSmallIcon(iconResId);
        }

        // Set background color for small notification icon
        builder.setColor(0xFF607D8B);

        // Dismiss on click
        builder.setAutoCancel(true);

        return builder;
    }

}
