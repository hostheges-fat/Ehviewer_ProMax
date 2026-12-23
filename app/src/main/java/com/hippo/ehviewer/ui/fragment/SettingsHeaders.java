package com.hippo.ehviewer.ui.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;

import com.hippo.ehviewer.R;
import com.hippo.ehviewer.ui.SettingsActivity;

public class SettingsHeaders extends PreferenceFragmentCompat{
    public SettingsHeaders() {
        super();
    }

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.settings_headers, rootKey);
    }

    @Override
    public void onDisplayPreferenceDialog(@NonNull Preference preference) {
        super.onDisplayPreferenceDialog(preference);
    }

    @Override
    public void onNavigateToScreen(@NonNull PreferenceScreen preferenceScreen) {
        super.onNavigateToScreen(preferenceScreen);
    }

    @Override
    public boolean onPreferenceTreeClick(@NonNull Preference preference) {
        if (getActivity() instanceof SettingsActivity activity) {
            if (activity.getSupportActionBar() != null) {
                activity.getSupportActionBar().setTitle(preference.getTitle());
            } else {
                activity.setTitle(preference.getTitle());
            }
        }
        return super.onPreferenceTreeClick(preference);
    }

}
