package brickteamdevelopment.chatntravel.gcm;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v4.app.NotificationCompat;
import android.support.v4.content.LocalBroadcastManager;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.gcm.GcmListenerService;

import org.json.JSONException;
import org.json.JSONObject;

import java.security.spec.ECField;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.activity.ChatActivity;
import brickteamdevelopment.chatntravel.activity.MainActivity;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.ChatItem;
import brickteamdevelopment.chatntravel.model.UserItem;

public class MyGcmPushReceiver extends GcmListenerService {

    private static final String TAG = MyGcmPushReceiver.class.getSimpleName();
    private static SQLiteHandler       db;
    private static PreferencesManager  pref;
    private static Context context;

    @Override
    public synchronized void onMessageReceived(String from, Bundle bundle) {

        String data         =   bundle.getString("data");
        String message      =   "";
        String sendedAt     =   "";
        int idSender        =   -1;

        try {
            JSONObject obj = new JSONObject(data);
            message = obj.getString(SQLiteHandler.KEY_MESSAGE_TEXT);
            idSender = obj.getInt(SQLiteHandler.KEY_SENDER);
            sendedAt = obj.getString(SQLiteHandler.KEY_SENDED_AT);
        } catch (JSONException e) {
        }

        context = getApplicationContext();
        db = new SQLiteHandler(context);
        pref = new PreferencesManager(context);

        if (db.isUserExists(idSender) && db.isChatExists(idSender)) {

            // se il mittente del messaggio è un utente conosciuto
            db.insertMessage(idSender,
                    idSender,
                    message,
                    sendedAt,
                    true);

            pref.addNotification(idSender);

            showNotification(message, idSender);
            sendMessageIntent();

        } else {
            // se il mittente è sconosciuto si effettua una richiesta http per ottenere info su di esso
            getUserDetails(idSender,
                    message,
                    sendedAt);
        }
    }

    /*
     * Metodo che effettua una richiesta http post al server per ottenere i dettagli sul mittente del messaggio
     */
    public void getUserDetails(final int idUser, final String message, final String sendedAt){
        final String tag_string_req = "getUserDetails";


        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jObj = new JSONObject(response);
                    boolean error = jObj.getBoolean("error");

                    if (!error) {
                        UserItem user       =   new UserItem(idUser,
                                                            jObj.getString(SQLiteHandler.KEY_NAME),
                                                            jObj.getString(SQLiteHandler.KEY_COUNTRY),
                                                            jObj.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                            jObj.getString(SQLiteHandler.KEY_JOB),
                                                            jObj.getString(SQLiteHandler.KEY_VISITED),
                                                            null,
                                                            jObj.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                            jObj.getInt(SQLiteHandler.KEY_BYEAR));
                        db.insertMessage(idUser,
                                        user,
                                        message,
                                        sendedAt,
                                        true);
                                        
                        pref.addNotification(idUser);

                        showNotification(message,
                                        idUser);
                        sendMessageIntent();

                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                ToastManager.handleVolleyToast(context,error);
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();
                params.put("tag",                       tag_string_req);
                params.put(SQLiteHandler.KEY_USER_ID,   String.valueOf(idUser));
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq, 
                                                    tag_string_req, 
                                                    context);
    }

    /*
     * Metodo che si occupa di mostrare la notifica del messaggio
     */
    private void showNotification(String message, int idChat){

        if(pref.isNotificationShown()) {

            int numeroTotMessaggi = 0;
            int numeroTotChat = 0;

            List<ChatItem> chatList = db.getChatList();

            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            CharSequence contentTitle = getString(R.string.app_name);
            CharSequence contentText = "";
            NotificationCompat.InboxStyle inbox = new NotificationCompat.InboxStyle();

            //si controllano tutte le chat
            for (int i = 0; i < chatList.size(); i++) {

                int newMessages = pref.getNotificationNumber(chatList.get(i).getIdRecipient());

                // se nella chat corrente c'è almeno un messaggio non letto
                // si aggiunge una riga all'inbox
                if (newMessages > 0) {

                    inbox.addLine(chatList.get(i).getRecipientName()
                            + ": "
                            + chatList.get(i).getLastMessage());

                    numeroTotMessaggi += newMessages;
                    numeroTotChat++;
                }
            }

            Intent resultIntent;
            if (numeroTotChat < 2) {

                // se i messaggi non letti sono di una sola chat al click della notifica verrà aperta la chat
                resultIntent = new Intent(this, ChatActivity.class);
                resultIntent.putExtra("notificationIdChat", idChat);
            } else {
                // i messaggi sono di più chat quindi al click della notifica verrà aperta la main activity
                resultIntent = new Intent(this, MainActivity.class);
            }

            PendingIntent resultPendingIntent = PendingIntent.getActivity(context,
                    0,
                    resultIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT);

            resultIntent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            if (numeroTotChat < 2) {

                // i messaggi appartengono a una sola chat


                contentTitle = db.getChat(idChat).getRecipientName();

                if (numeroTotMessaggi < 2) {
                    // il messaggio è solo uno quindi viene mostrato
                    contentText = message;

                } else {
                    contentText = numeroTotMessaggi
                            + " "
                            + getString(R.string.messages);

                    //i messaggi sono più di uno quindi viene mostrata la loro quantità
                    inbox.setSummaryText(numeroTotMessaggi
                            + " "
                            + getString(R.string.messages));
                }
            } else {
                contentText = numeroTotMessaggi
                        + " "
                        + getString(R.string.messages_in)
                        + " "
                        + numeroTotChat
                        + " "
                        + getString(R.string.chats);

                // i messaggi appartengono a più chat quindi vengono mostrate il numero di chat diverse a cui appartengono i messaggi e il numero totale di messaggi
                inbox.setSummaryText(numeroTotMessaggi
                        + " "
                        + getString(R.string.messages_in)
                        + " "
                        + numeroTotChat
                        + " "
                        + getString(R.string.chats));
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(contentTitle)
                    .setContentText(contentText)
                    .setContentIntent(resultPendingIntent)
                    .setStyle(inbox);

            if(pref.isRingtoneActivated())
                mBuilder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));

            if(pref.isVibrationActivated())
                mBuilder.setVibrate(new long[] { 500, 500});

            if(pref.isLedActivated())
                mBuilder.setLights(Color.CYAN, 3000, 3000);



            // se i messaggi vengono da un'unica chat viene mostrata la thumbnail dell'utente
            if (numeroTotChat < 2) {
                for (int i = 0; i < chatList.size(); i++) {
                    if (idChat == chatList.get(i).getIdRecipient()) {
                        Bitmap bitmap = Utility.getBitmap(chatList.get(i).getThumbnail());
                        mBuilder.setLargeIcon(bitmap);
                    }
                }
            }

            notificationManager.notify(1, mBuilder.build());
        }
    }

    /*
     * Metodo che invia un broadcast intent per notificare le varie activity dell'arrivo di un nuovo messaggio
     */
    private void sendMessageIntent() {
        Intent intent = new Intent("message");
        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
    }
}
