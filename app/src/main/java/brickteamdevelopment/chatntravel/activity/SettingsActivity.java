package brickteamdevelopment.chatntravel.activity;

import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.support.v4.app.FragmentActivity;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;

public class SettingsActivity extends AppCompatActivity {

    private static PreferencesManager pref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        pref                    =   new PreferencesManager(getApplicationContext());
        Toolbar toolbar         =   (Toolbar) findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        // Display the fragment as the main content
        getFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new SettingsFragment())
                .commit();
    }

    public static class SettingsFragment extends PreferenceFragment implements SharedPreferences.OnSharedPreferenceChangeListener {

        @Override
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);

            addPreferencesFromResource(R.xml.settings);

            if(pref.isVibrationActivated())
                findPreference(PreferencesManager.KEY_VIBRATION).setSummary(getResources().getString(R.string.activated));
            else
                findPreference(PreferencesManager.KEY_VIBRATION).setSummary(getResources().getString(R.string.deactivated));

            if(pref.isLedActivated())
                findPreference(PreferencesManager.KEY_LED).setSummary(getResources().getString(R.string.activated));
            else
                findPreference(PreferencesManager.KEY_LED).setSummary(getResources().getString(R.string.deactivated));

            if(pref.isRingtoneActivated())
                findPreference(PreferencesManager.KEY_RINGTONE).setSummary(getResources().getString(R.string.activated));
            else
                findPreference(PreferencesManager.KEY_RINGTONE).setSummary(getResources().getString(R.string.deactivated));

            if(pref.isNotificationShown())
                findPreference(PreferencesManager.KEY_NOTIFICATION).setSummary(getResources().getString(R.string.activated));
            else
                findPreference(PreferencesManager.KEY_NOTIFICATION).setSummary(getResources().getString(R.string.deactivated));
        }

        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

            if (key.equals(PreferencesManager.KEY_NOTIFICATION)||
                    key.equals(PreferencesManager.KEY_RINGTONE)||
                    key.equals(PreferencesManager.KEY_VIBRATION)||
                    key.equals(PreferencesManager.KEY_LED)) {

                Preference pref = findPreference(key);

                if(sharedPreferences.getBoolean(key,true))
                    pref.setSummary(getResources().getString(R.string.activated));
                else
                    pref.setSummary(getResources().getString(R.string.deactivated));
            }
        }

        @Override
        public void onResume() {
            super.onResume();
            getPreferenceScreen()
                    .getSharedPreferences()
                    .registerOnSharedPreferenceChangeListener(this);
        }

        @Override
        public void onPause() {
            super.onPause();
            getPreferenceScreen()
                    .getSharedPreferences()
                    .unregisterOnSharedPreferenceChangeListener(this);
        }
    }
}
