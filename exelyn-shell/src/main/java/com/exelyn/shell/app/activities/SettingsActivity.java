package com.exelyn.shell.app.activities;

import android.content.Context;
import android.os.Bundle;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.exelyn.shell.R;
import com.exelyn.shell.shared.activities.ReportActivity;
import com.exelyn.shell.shared.file.FileUtils;
import com.exelyn.shell.shared.models.ReportInfo;
import com.exelyn.shell.app.models.UserAction;
import com.exelyn.shell.shared.interact.ShareUtils;
import com.exelyn.shell.shared.android.PackageUtils;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAPIAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynFloatAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynTaskerAppSharedPreferences;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynWidgetAppSharedPreferences;
import com.exelyn.shell.shared.android.AndroidUtils;
import com.exelyn.shell.shared.exelyn.ExelynConstants;
import com.exelyn.shell.shared.exelyn.ExelynUtils;
import com.exelyn.shell.shared.activity.media.AppCompatActivityUtils;
import com.exelyn.shell.shared.theme.NightMode;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatActivityUtils.setNightMode(this, NightMode.getAppNightMode().getName(), true);

        setContentView(R.layout.activity_settings);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.settings, new RootPreferencesFragment())
                .commit();
        }

        AppCompatActivityUtils.setToolbar(this, com.exelyn.shell.shared.R.id.toolbar);
        AppCompatActivityUtils.setShowBackButtonInActionBar(this, true);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    public static class RootPreferencesFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            Context context = getContext();
            if (context == null) return;

            setPreferencesFromResource(R.xml.root_preferences, rootKey);

            new Thread() {
                @Override
                public void run() {
                    configureExelynAPIPreference(context);
                    configureExelynFloatPreference(context);
                    configureExelynTaskerPreference(context);
                    configureExelynWidgetPreference(context);
                    configureAboutPreference(context);
                    configureDonatePreference(context);
                }
            }.start();
        }

        private void configureExelynAPIPreference(@NonNull Context context) {
            Preference exelynAPIPreference = findPreference("exelyn_api");
            if (exelynAPIPreference != null) {
                ExelynAPIAppSharedPreferences preferences = ExelynAPIAppSharedPreferences.build(context, false);
                // If failed to get app preferences, then likely app is not installed, so do not show its preference
                exelynAPIPreference.setVisible(preferences != null);
            }
        }

        private void configureExelynFloatPreference(@NonNull Context context) {
            Preference exelynFloatPreference = findPreference("exelyn_float");
            if (exelynFloatPreference != null) {
                ExelynFloatAppSharedPreferences preferences = ExelynFloatAppSharedPreferences.build(context, false);
                // If failed to get app preferences, then likely app is not installed, so do not show its preference
                exelynFloatPreference.setVisible(preferences != null);
            }
        }

        private void configureExelynTaskerPreference(@NonNull Context context) {
            Preference exelynTaskerPreference = findPreference("exelyn_tasker");
            if (exelynTaskerPreference != null) {
                ExelynTaskerAppSharedPreferences preferences = ExelynTaskerAppSharedPreferences.build(context, false);
                // If failed to get app preferences, then likely app is not installed, so do not show its preference
                exelynTaskerPreference.setVisible(preferences != null);
            }
        }

        private void configureExelynWidgetPreference(@NonNull Context context) {
            Preference exelynWidgetPreference = findPreference("exelyn_widget");
            if (exelynWidgetPreference != null) {
                ExelynWidgetAppSharedPreferences preferences = ExelynWidgetAppSharedPreferences.build(context, false);
                // If failed to get app preferences, then likely app is not installed, so do not show its preference
                exelynWidgetPreference.setVisible(preferences != null);
            }
        }

        private void configureAboutPreference(@NonNull Context context) {
            Preference aboutPreference = findPreference("about");
            if (aboutPreference != null) {
                aboutPreference.setOnPreferenceClickListener(preference -> {
                    new Thread() {
                        @Override
                        public void run() {
                            String title = "About";

                            StringBuilder aboutString = new StringBuilder();
                            aboutString.append(ExelynUtils.getAppInfoMarkdownString(context, ExelynUtils.AppInfoMode.EXELYN_AND_PLUGIN_PACKAGES));
                            aboutString.append("\n\n").append(AndroidUtils.getDeviceInfoMarkdownString(context, true));
                            aboutString.append("\n\n").append(ExelynUtils.getImportantLinksMarkdownString(context));

                            String userActionName = UserAction.ABOUT.getName();

                            ReportInfo reportInfo = new ReportInfo(userActionName,
                                ExelynConstants.EXELYN_APP.EXELYN_SETTINGS_ACTIVITY_NAME, title);
                            reportInfo.setReportString(aboutString.toString());
                            reportInfo.setReportSaveFileLabelAndPath(userActionName,
                                Environment.getExternalStorageDirectory() + "/" +
                                    FileUtils.sanitizeFileName(ExelynConstants.EXELYN_APP_NAME + "-" + userActionName + ".log", true, true));

                            ReportActivity.startReportActivity(context, reportInfo);
                        }
                    }.start();

                    return true;
                });
            }
        }

        private void configureDonatePreference(@NonNull Context context) {
            Preference donatePreference = findPreference("donate");
            if (donatePreference != null) {
                String signingCertificateSHA256Digest = PackageUtils.getSigningCertificateSHA256DigestForPackage(context);
                if (signingCertificateSHA256Digest != null) {
                    // If APK is a Google Playstore release, then do not show the donation link
                    // since Exelyn isn't exempted from the playstore policy donation links restriction
                    // Check Fund solicitations: https://pay.google.com/intl/en_in/about/policy/
                    String apkRelease = ExelynUtils.getAPKRelease(signingCertificateSHA256Digest);
                    if (apkRelease == null || apkRelease.equals(ExelynConstants.APK_RELEASE_GOOGLE_PLAYSTORE_SIGNING_CERTIFICATE_SHA256_DIGEST)) {
                        donatePreference.setVisible(false);
                        return;
                    } else {
                        donatePreference.setVisible(true);
                    }
                }

                donatePreference.setOnPreferenceClickListener(preference -> {
                    ShareUtils.openUrl(context, ExelynConstants.EXELYN_DONATE_URL);
                    return true;
                });
            }
        }
    }

}
