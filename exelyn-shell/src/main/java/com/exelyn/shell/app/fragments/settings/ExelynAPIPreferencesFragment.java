package com.exelyn.shell.app.fragments.settings;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.exelyn.shell.R;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAPIAppSharedPreferences;

@Keep
public class ExelynAPIPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null) return;

        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(ExelynAPIPreferencesDataStore.getInstance(context));

        setPreferencesFromResource(R.xml.exelyn_api_preferences, rootKey);
    }

}

class ExelynAPIPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;
    private final ExelynAPIAppSharedPreferences mPreferences;

    private static ExelynAPIPreferencesDataStore mInstance;

    private ExelynAPIPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = ExelynAPIAppSharedPreferences.build(context, true);
    }

    public static synchronized ExelynAPIPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ExelynAPIPreferencesDataStore(context);
        }
        return mInstance;
    }

}
