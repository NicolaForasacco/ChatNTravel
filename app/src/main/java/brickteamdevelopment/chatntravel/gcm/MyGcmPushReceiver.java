package brickteamdevelopment.chatntravel.gcm;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Icon;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.support.v4.app.NotificationCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.util.Config;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.gcm.GcmListenerService;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.activity.ChatActivity;
import brickteamdevelopment.chatntravel.activity.MainActivity;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.ChatItem;
import brickteamdevelopment.chatntravel.model.UserItem;

public class MyGcmPushReceiver extends GcmListenerService {

    private static final String TAG = MyGcmPushReceiver.class.getSimpleName();
    private SQLiteHandler   db;
    private SessionManager  sessionManager;

    @Override
    public void onMessageReceived(String from, Bundle bundle) {
        String title        =   bundle.getString("title");
        String data         =   bundle.getString("data");
        String message      =   "";
        String sendedAt     =   "";
        int idSender        =   -1;


        try {
            JSONObject obj  =   new JSONObject(data);
            message         =   obj.getString(SQLiteHandler.KEY_MESSAGE_TEXT);
            idSender        =   obj.getInt(SQLiteHandler.KEY_SENDER);
            sendedAt        =   obj.getString(SQLiteHandler.KEY_SENDED_AT);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        db              =   new SQLiteHandler(getApplicationContext());
        sessionManager  =   new SessionManager(getApplicationContext());

        if(db.isUserExists(idSender) && db.isChatExists(idSender)){
        
            db.insertMessage(idSender,
                            idSender,
                            message,
                            sendedAt);
                             
            sessionManager.addNotification(idSender);

            showNotification(message, idSender);
            sendMessageIntent();
        }else{
            getUserDetails(idSender,
                            message,
                            sendedAt);
        }
    }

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

                        JSONObject details  =   jObj.getJSONObject(SQLiteHandler.DETAILS_TABLE);
                        UserItem user       =   new UserItem(idUser,
                                                            details.getInt(SQLiteHandler.KEY_ID_DETAILS),
                                                            jObj.getString(SQLiteHandler.KEY_NAME),
                                                            details.getString(SQLiteHandler.KEY_COUNTRY),
                                                            details.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                            details.getString(SQLiteHandler.KEY_JOB),
                                                            details.getString(SQLiteHandler.KEY_VISITED),
                                                            null,
                                                            details.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                            (details.isNull(SQLiteHandler.KEY_BYEAR)) ? details.getInt(SQLiteHandler.KEY_BYEAR) : 0);
                        db.insertMessage(idUser,
                                        user,
                                        message,
                                        sendedAt);
                                        
                        sessionManager.addNotification(idUser);

                        showNotification(message,
                                        idUser);
                        sendMessageIntent();

                    } else {
                        String errorMsg = jObj.getString("error_msg");
                        Toast.makeText(getApplicationContext(),
                                        errorMsg,
                                        Toast.LENGTH_LONG
                                        ).show();
                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                ToastManager.handleVolleyToast(getApplicationContext(),error);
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
                                                    getApplicationContext());
    }

    private void showNotification(String message, int idChat){

        int numeroTotMessaggi                       =   0;
        int numeroTotChat                           =   0;
        List<ChatItem> chatList                     =   db.getChatList();
        NotificationManager notificationManager     =   (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        CharSequence contentTitle                   =   getString(R.string.app_name);
        CharSequence contentText                    =   "";
        Uri sound                                   =   RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.InboxStyle inbox         =   new NotificationCompat.InboxStyle ();

        for(int i = 0; i < chatList.size(); i++){
        
            int newMessages = sessionManager.getNotificationNumber(chatList.get(i).getIdRecipient());
            if(newMessages > 0){
                inbox.addLine(chatList.get(i).getRecipientName() 
                                + ": "
                                + chatList.get(i).getLastMessage());
                            
                numeroTotMessaggi += newMessages;
                numeroTotChat ++;
            }
        }

        Intent resultIntent;
        if(numeroTotChat < 2){
            resultIntent = new Intent(this, ChatActivity.class);
            resultIntent.putExtra(SQLiteHandler.KEY_USER_ID, idChat);
        }else{
            resultIntent = new Intent(this, MainActivity.class);
        }

        PendingIntent resultPendingIntent = PendingIntent.getActivity(this,
                                                                        0,
                                                                        resultIntent,
                                                                        PendingIntent.FLAG_ONE_SHOT);
        if(numeroTotChat < 2){
            if(numeroTotMessaggi < 2)
                contentText = message;
            else
                inbox.setSummaryText(numeroTotMessaggi 
                                        + " "
                                        + getString(R.string.messages));
        }else
            inbox.setSummaryText(numeroTotMessaggi 
                                    + " "
                                    + getString(R.string.messages_in)
                                    + " "
                                    + numeroTotChat
                                    + " "
                                    + getString(R.string.chats));

        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(this)
                                                .setSmallIcon(R.drawable.hoc)
                                                .setContentTitle(contentTitle)
                                                .setContentText(contentText)
                                                .setContentIntent(resultPendingIntent)
                                                .setSound(sound)
                                                .setStyle(inbox);
        if(numeroTotChat < 2){
            for(int i = 0; i < chatList.size(); i++){
                if(idChat == chatList.get(i).getIdRecipient()){
                    Bitmap bitmap = Utility.getBitmap(chatList.get(i).getThumbnail());
                    mBuilder.setLargeIcon(bitmap);
                }
            }
        }
        notificationManager.notify(1, mBuilder.build());
    }

    private void sendMessageIntent() {
        Intent intent = new Intent("message");
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }
}
