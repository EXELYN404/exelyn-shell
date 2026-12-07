package com.exelyn.shell.app.terminal.io;

import android.annotation.SuppressLint;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.drawerlayout.widget.DrawerLayout;

import com.exelyn.shell.app.ExelynActivity;
import com.exelyn.shell.app.terminal.ExelynTerminalSessionActivityClient;
import com.exelyn.shell.app.terminal.ExelynTerminalViewClient;
import com.exelyn.shell.shared.logger.Logger;
import com.exelyn.shell.shared.exelyn.extrakeys.ExtraKeysConstants;
import com.exelyn.shell.shared.exelyn.extrakeys.ExtraKeysInfo;
import com.exelyn.shell.shared.exelyn.settings.properties.ExelynPropertyConstants;
import com.exelyn.shell.shared.exelyn.settings.properties.ExelynSharedProperties;
import com.exelyn.shell.shared.exelyn.terminal.io.TerminalExtraKeys;
import com.exelyn.shell.view.TerminalView;

import org.json.JSONException;

public class ExelynTerminalExtraKeys extends TerminalExtraKeys {

    private ExtraKeysInfo mExtraKeysInfo;

    final ExelynActivity mActivity;
    final ExelynTerminalViewClient mExelynTerminalViewClient;
    final ExelynTerminalSessionActivityClient mExelynTerminalSessionActivityClient;

    private static final String LOG_TAG = "ExelynTerminalExtraKeys";

    public ExelynTerminalExtraKeys(ExelynActivity activity, @NonNull TerminalView terminalView,
                                   ExelynTerminalViewClient exelynTerminalViewClient,
                                   ExelynTerminalSessionActivityClient exelynTerminalSessionActivityClient) {
        super(terminalView);

        mActivity = activity;
        mExelynTerminalViewClient = exelynTerminalViewClient;
        mExelynTerminalSessionActivityClient = exelynTerminalSessionActivityClient;

        setExtraKeys();
    }


    /**
     * Set the terminal extra keys and style.
     */
    private void setExtraKeys() {
        mExtraKeysInfo = null;

        try {
            // The mMap stores the extra key and style string values while loading properties
            // Check {@link #getExtraKeysInternalPropertyValueFromValue(String)} and
            // {@link #getExtraKeysStyleInternalPropertyValueFromValue(String)}
            String extrakeys = (String) mActivity.getProperties().getInternalPropertyValue(ExelynPropertyConstants.KEY_EXTRA_KEYS, true);
            String extraKeysStyle = (String) mActivity.getProperties().getInternalPropertyValue(ExelynPropertyConstants.KEY_EXTRA_KEYS_STYLE, true);

            ExtraKeysConstants.ExtraKeyDisplayMap extraKeyDisplayMap = ExtraKeysInfo.getCharDisplayMapForStyle(extraKeysStyle);
            if (ExtraKeysConstants.EXTRA_KEY_DISPLAY_MAPS.DEFAULT_CHAR_DISPLAY.equals(extraKeyDisplayMap) && !ExelynPropertyConstants.DEFAULT_IVALUE_EXTRA_KEYS_STYLE.equals(extraKeysStyle)) {
                Logger.logError(ExelynSharedProperties.LOG_TAG, "The style \"" + extraKeysStyle + "\" for the key \"" + ExelynPropertyConstants.KEY_EXTRA_KEYS_STYLE + "\" is invalid. Using default style instead.");
                extraKeysStyle = ExelynPropertyConstants.DEFAULT_IVALUE_EXTRA_KEYS_STYLE;
            }

            mExtraKeysInfo = new ExtraKeysInfo(extrakeys, extraKeysStyle, ExtraKeysConstants.CONTROL_CHARS_ALIASES);
        } catch (JSONException e) {
            Logger.showToast(mActivity, "Could not load and set the \"" + ExelynPropertyConstants.KEY_EXTRA_KEYS + "\" property from the properties file: " + e.toString(), true);
            Logger.logStackTraceWithMessage(LOG_TAG, "Could not load and set the \"" + ExelynPropertyConstants.KEY_EXTRA_KEYS + "\" property from the properties file: ", e);

            try {
                mExtraKeysInfo = new ExtraKeysInfo(ExelynPropertyConstants.DEFAULT_IVALUE_EXTRA_KEYS, ExelynPropertyConstants.DEFAULT_IVALUE_EXTRA_KEYS_STYLE, ExtraKeysConstants.CONTROL_CHARS_ALIASES);
            } catch (JSONException e2) {
                Logger.showToast(mActivity, "Can't create default extra keys",true);
                Logger.logStackTraceWithMessage(LOG_TAG, "Could create default extra keys: ", e);
                mExtraKeysInfo = null;
            }
        }
    }

    public ExtraKeysInfo getExtraKeysInfo() {
        return mExtraKeysInfo;
    }

    @SuppressLint("RtlHardcoded")
    @Override
    public void onTerminalExtraKeyButtonClick(View view, String key, boolean ctrlDown, boolean altDown, boolean shiftDown, boolean fnDown) {
        if ("KEYBOARD".equals(key)) {
            if(mExelynTerminalViewClient != null)
                mExelynTerminalViewClient.onToggleSoftKeyboardRequest();
        } else if ("DRAWER".equals(key)) {
            DrawerLayout drawerLayout = mExelynTerminalViewClient.getActivity().getDrawer();
            if (drawerLayout.isDrawerOpen(Gravity.LEFT))
                drawerLayout.closeDrawer(Gravity.LEFT);
            else
                drawerLayout.openDrawer(Gravity.LEFT);
        } else if ("PASTE".equals(key)) {
            if(mExelynTerminalSessionActivityClient != null)
                mExelynTerminalSessionActivityClient.onPasteTextFromClipboard(null);
        }  else if ("SCROLL".equals(key)) {
            TerminalView terminalView = mExelynTerminalViewClient.getActivity().getTerminalView();
            if (terminalView != null && terminalView.mEmulator != null)
                terminalView.mEmulator.toggleAutoScrollDisabled();
        } else {
            super.onTerminalExtraKeyButtonClick(view, key, ctrlDown, altDown, shiftDown, fnDown);
        }
    }

}
