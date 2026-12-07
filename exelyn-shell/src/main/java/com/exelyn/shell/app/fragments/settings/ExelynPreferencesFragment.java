package com.exelyn.shell.app.fragments.settings;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import com.exelyn.shell.R;
import com.exelyn.shell.shared.exelyn.settings.preferences.ExelynAppSharedPreferences;

@Keep
public class ExelynPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null) return;

        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(ExelynPreferencesDataStore.getInstance(context));

        setPreferencesFromResource(R.xml.exelyn_preferences, rootKey);
    }

}

class ExelynPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;
    private final ExelynAppSharedPreferences mPreferences;

    private static ExelynPreferencesDataStore mInstance;

    private ExelynPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = ExelynAppSharedPreferences.build(context, true);
    }

    public static synchronized ExelynPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new ExelynPreferencesDataStore(context);
        }
        return mInstance;
    }

}
