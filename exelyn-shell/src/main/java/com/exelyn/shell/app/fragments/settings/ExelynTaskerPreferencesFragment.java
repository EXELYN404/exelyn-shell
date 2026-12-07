package com.exelyn.shell.app.fragments.settings;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.exelyn.shell.R;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynTaskerAppSharedPreferences;

@Keep
public class ExelynTaskerPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null) return;

        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(ExelynTaskerPreferencesDataStore.getInstance(context));

        setPreferencesFromResource(R.xml.exelyn_tasker_preferences, rootKey);
    }

}

class ExelynTaskerPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;
    private final ExelynTaskerAppSharedPreferences mPreferences;

    private static ExelynTaskerPreferencesDataStore mInstance;

    private ExelynTaskerPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = ExelynTaskerAppSharedPreferences.build(context, true);
    }

    public static synchronized ExelynTaskerPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ExelynTaskerPreferencesDataStore(context);
        }
        return mInstance;
    }

}
