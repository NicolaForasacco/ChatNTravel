package brickteamdevelopment.chatntravel.gcm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.support.v4.content.LocalBroadcastManager;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.model.MessageItem;

public class NetworkChangeReceiver extends BroadcastReceiver {

    private SQLiteHandler db;
    private PreferencesManager pref;

    @Override
    public void onReceive(final Context context, final Intent intent) {
        ConnectivityManager cm =
                (ConnectivityManager)context.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null &&
                activeNetwork.isConnectedOrConnecting();

        if(isConnected){

            db              =   new SQLiteHandler(context);
            pref            =   new PreferencesManager(context);
            final List<MessageItem> messages = db.getUnsendedMessages();

            for (final MessageItem message:messages
                 ) {

                StringRequest strReq = new StringRequest(Request.Method.POST,
                        AppConfig.URL_SEND, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jObj =   new JSONObject(response);
                            boolean error   =   jObj.getBoolean("error");

                            if (!error) {

                                db.setMessageSended(jObj.getInt(SQLiteHandler.KEY_MESSAGE_ID));
                                Intent intent = new Intent("message");
                                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
                            }
                        } catch (JSONException e) {}
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                    }
                }) {
                    @Override
                    protected Map<String, String> getParams() {

                        Map<String, String> params = new HashMap<String, String>();

                        params.put(AppConfig.TAG,                   AppConfig.SEND_TAG);
                        params.put(SQLiteHandler.KEY_MESSAGE_TEXT,  message.getText());
                        params.put(SQLiteHandler.KEY_SENDER,        String.valueOf(message.getIdSender()));
                        params.put(SQLiteHandler.KEY_SENDED_AT,     message.getSendedAt());
                        params.put(SQLiteHandler.KEY_MESSAGE_ID,    String.valueOf(message.getIdMessage()));

                        // recipient e idChat si riferiscono al destinatario del messaggio
                        params.put(SQLiteHandler.KEY_RECIPIENT,     String.valueOf(message.getIdChat()));


                        return params;
                    }
                };
                strReq.setRetryPolicy(new RetryPolicy() {
                    @Override
                    public int getCurrentTimeout() {
                        return 50000;
                    }

                    @Override
                    public int getCurrentRetryCount() {
                        return 50000;
                    }

                    @Override
                    public void retry(VolleyError error) throws VolleyError {

                    }
                });

                AppController.getInstance().addToRequestQueue(strReq,
                        AppConfig.SEND_TAG,
                        context);
            }
        }
    }
}
