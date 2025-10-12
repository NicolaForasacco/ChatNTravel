package brickteamdevelopment.chatntravel.gcm;

import android.app.IntentService;
import android.content.Intent;
import android.support.v4.content.LocalBroadcastManager;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.google.android.gms.iid.InstanceID;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;

public class GcmIntentService extends IntentService {

    private static final String TAG = GcmIntentService.class.getSimpleName();

    public GcmIntentService() {
        super(TAG);
    }

    public static final String KEY = "key";


    @Override
    protected void onHandleIntent(Intent intent) {
        String key = intent.getStringExtra(KEY);
        switch (key) {
            default:
                registerGCM();
        }

    }

    /*
     * Metodo che effettua la registrazione a GCM e ottiene il gcm registration id
     */
    private void registerGCM() {

        try {
            InstanceID instanceID   =   InstanceID.getInstance(this);
            String token            =   instanceID.getToken(AppConfig.ProjId,
                                                            GoogleCloudMessaging.INSTANCE_ID_SCOPE,
                                                            null);
            sendRegistrationToServer(token);

        } catch (Exception e) {}

        Intent registrationComplete = new Intent(AppConfig.REGISTRATION_COMPLETE);
        LocalBroadcastManager.getInstance(this).sendBroadcast(registrationComplete);
    }

    /*
     * Metodo che invia il registration id al server
     */
    private void sendRegistrationToServer(final String token) {

        final String tag_string_req =   "updateGcmRegId";
        final int idUser            =   new PreferencesManager(getApplicationContext()).loggedUser();
        if (idUser == 0) {
            //utente non trovato
            return;
        }

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {

                try {
                    JSONObject obj = new JSONObject(response);

                    if (obj.getBoolean("error") == false) {

                        Intent registrationComplete = new Intent(AppConfig.SENT_TOKEN_TO_SERVER);
                        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(registrationComplete);
                    }else{
                        Intent noInternet = new Intent(AppConfig.NO_INTERNET_CONNECTION);
                        LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(noInternet);
                    }
                } catch (JSONException e) {
                    Intent noInternet = new Intent(AppConfig.NO_INTERNET_CONNECTION);
                    LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(noInternet);
                }
            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Intent noInternet = new Intent(AppConfig.NO_INTERNET_CONNECTION);
                LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(noInternet);
            }
        }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();
                params.put("tag",                       tag_string_req);
                params.put("gcmregid",                  token);
                params.put(SQLiteHandler.KEY_USER_ID,   String.valueOf(idUser));
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq,
                                                        tag_string_req,
                                                        getApplicationContext());
    }
}