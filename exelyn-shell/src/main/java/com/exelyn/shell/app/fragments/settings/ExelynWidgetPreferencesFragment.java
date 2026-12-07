package com.exelyn.shell.app.fragments.settings;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.exelyn.shell.R;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynWidgetAppSharedPreferences;

@Keep
public class ExelynWidgetPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null) return;

        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(ExelynWidgetPreferencesDataStore.getInstance(context));

        setPreferencesFromResource(R.xml.exelyn_widget_preferences, rootKey);
    }

}

class ExelynWidgetPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;
    private final ExelynWidgetAppSharedPreferences mPreferences;

    private static ExelynWidgetPreferencesDataStore mInstance;

    private ExelynWidgetPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = ExelynWidgetAppSharedPreferences.build(context, true);
    }

    public static synchronized ExelynWidgetPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ExelynWidgetPreferencesDataStore(context);
        }
        return mInstance;
    }

}
