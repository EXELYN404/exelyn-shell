package com.exelyn.shell.app.fragments.settings;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.exelyn.shell.R;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynFloatAppSharedPreferences;

@Keep
public class ExelynFloatPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null) return;

        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(ExelynFloatPreferencesDataStore.getInstance(context));

        setPreferencesFromResource(R.xml.exelyn_float_preferences, rootKey);
    }

}

class ExelynFloatPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;
    private final ExelynFloatAppSharedPreferences mPreferences;

    private static ExelynFloatPreferencesDataStore mInstance;

    private ExelynFloatPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = ExelynFloatAppSharedPreferences.build(context, true);
    }

    public static synchronized ExelynFloatPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ExelynFloatPreferencesDataStore(context);
        }
        return mInstance;
    }

}
