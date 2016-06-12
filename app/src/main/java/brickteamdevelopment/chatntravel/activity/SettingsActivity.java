package brickteamdevelopment.chatntravel.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;
import brickteamdevelopment.chatntravel.helper.ProgressDialogManager;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;

public class SettingsActivity extends AppCompatActivity {

    private static PreferencesManager pref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        pref = new PreferencesManager(getApplicationContext());

        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        // viene mostrato il fragment delle impostazioni
        getFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new SettingsFragment())
                .commit();
    }

    public static class SettingsFragment extends PreferenceFragment implements SharedPreferences.OnSharedPreferenceChangeListener {

        @Override
        public void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);

            addPreferencesFromResource(R.xml.settings);

            // si impostano i summary delle varie impostazione in base ai dati precedentemente salvati nelle sharedPreference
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
        public boolean onPreferenceTreeClick(PreferenceScreen preferenceScreen, Preference preference) {

            if(preference.getKey().equals("logout"))
                showLogoutAlert();

            if(preference.getKey().equals("delete"))
                showDeleteAccountAlert();

            if(preference.getKey().equals("about"))
                showAboutAlert();

            return super.onPreferenceTreeClick(preferenceScreen, preference);
        }

        public void showAboutAlert(){
            new AlertDialog.Builder(getActivity())
                    .setTitle(R.string.about)
                    .setMessage(R.string.about_explenation)
                    .setIcon(R.mipmap.ic_launcher)
                    .show();
        }

        public void showLogoutAlert(){
            new AlertDialog.Builder(getActivity())
                    .setTitle(R.string.logout)
                    .setMessage(R.string.logout_explenation)
                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                            deleteAllAppData();
                        }
                    })
                    .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            // non accade niente
                        }
                    })
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .show();
        }

        public void showDeleteAccountAlert(){
            new AlertDialog.Builder(getActivity())
                    .setTitle(R.string.delete_title)
                    .setMessage(R.string.delete_explenation)
                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                            deleteAccount();
                        }
                    })
                    .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            // non accade niente
                        }
                    })
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .show();
        }

        /*
         * Metodo che :
         * - elimina le sharedpreferences
         * - elimina tutti i dati contenuti nel db
         * - imposta ritorna il valore 1 alla main acitivity per indicare ad essa che deve essere ricreata
         * - chiude l'activity corrente
         */
        public void deleteAllAppData(){

            pref.logout();
            new SQLiteHandler(getActivity().getApplicationContext()).removeAllData();

            Intent returnIntent = new Intent();
            getActivity().setResult(Activity.RESULT_OK,returnIntent);
            getActivity().finish();
        }

        /*
         * Metodo che effettua una richiesta hhtp per eliminare l'account dal server
         */
        public void deleteAccount(){

            final ProgressDialogManager dialog  =   new ProgressDialogManager(getActivity());

            dialog.setMessage(getActivity().getString(R.string.deleting));
            dialog.show();

            StringRequest strReq = new StringRequest(Request.Method.POST,
                    AppConfig.URL_SIGNUP, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    dialog.hide();

                    try {
                        JSONObject jObj =   new JSONObject(response);
                        boolean error   =   jObj.getBoolean("error");

                        if (!error)
                            deleteAllAppData();
                        else
                            ToastManager.handleToast(getActivity().getApplicationContext(),"Error in deleting account");

                    } catch (JSONException e) {}
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    ToastManager.handleVolleyToast(getActivity().getApplicationContext(), error);
                    dialog.hide();
                }
            }){
                @Override
                protected Map<String,String> getParams(){
                    Map<String, String> params = new HashMap<String, String>();

                    params.put(AppConfig.TAG,               AppConfig.DELETE_USER_TAG);
                    params.put(SQLiteHandler.KEY_USER_ID,   String.valueOf(pref.loggedUser()));

                    return params;
                }
            };

            AppController.getInstance().addToRequestQueue(strReq,
                    AppConfig.DELETE_USER_TAG,
                    getActivity().getApplicationContext());
        }


        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

            if (key.equals(PreferencesManager.KEY_NOTIFICATION)||
                    key.equals(PreferencesManager.KEY_RINGTONE)||
                    key.equals(PreferencesManager.KEY_VIBRATION)||
                    key.equals(PreferencesManager.KEY_LED)) {

                Preference pref = findPreference(key);

                // se l'impostazione è true quindi attivata viene mostrato la stringa activated altrimenti quella deactivated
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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Utility.startActivityTransition(SettingsActivity.this, AppConfig.ACTIVITY_CLOSING);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        switch (id) {
            case android.R.id.home:

                super.onOptionsItemSelected(item);
                this.finish();
                Utility.startActivityTransition(SettingsActivity.this, AppConfig.ACTIVITY_CLOSING);
                break;
        }
        return true;
    }
}
