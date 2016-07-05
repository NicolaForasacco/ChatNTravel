package brickteamdevelopment.chatntravel.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.adapter.MessagesListAdapter;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.MessageItem;
import brickteamdevelopment.chatntravel.model.UserItem;

public class ChatActivity extends AppCompatActivity implements MessagesListAdapter.OnItemClickListener{

    private PreferencesManager  pref;
    private Toolbar             toolbar;
    private SQLiteHandler       db;
    private MessagesListAdapter messageListAdapter;

    // Indica il destinatario della chat
    private UserItem            user;

    private int                 idUser,  //indica l'id dell'utente loggato
                                idChat;

    private RecyclerView        rcv_messages;
    private ImageView           imgv_chatThumbnail;
    private EditText            edt_message;
    private TextView            txv_name,
                                txv_country;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chat_layout);

        Utility.cancelNotification(getApplicationContext());

        db          =   new SQLiteHandler(getApplicationContext());
        pref        =   new PreferencesManager(getApplicationContext());
        idUser      =   pref.loggedUser();
        toolbar     =   (Toolbar)findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        if(getIntent().getExtras().getBoolean("isNewChat")) {
            
            // se è una nuova chat, si ottengono le informazioni del destinatario dal bundle contenuto negli extra dell'intent
            Bundle values   =   getIntent().getExtras().getBundle("user");
            user            =   new UserItem(values.getInt(SQLiteHandler.KEY_USER_ID),
                                                values.getString(SQLiteHandler.KEY_NAME),
                                                values.getString(SQLiteHandler.KEY_COUNTRY),
                                                values.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                values.getString(SQLiteHandler.KEY_JOB),
                                                values.getString(SQLiteHandler.KEY_VISITED),
                                                null,
                                                values.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                values.getInt(SQLiteHandler.KEY_BYEAR));

        }else {
            
            // se non è una chat nuova si ottengono i dettagli dell'utente dal db
            user    =   db.getUserDetails(getIntent().getExtras().getInt(SQLiteHandler.KEY_USER_ID));

            if(user == null)
                user    =   new UserItem();

            user.setIdUser(getIntent().getExtras().getInt(SQLiteHandler.KEY_USER_ID));
        }

        // si rimuovono le notifiche rimaste in sospeso per questa chat
        pref.removeNotification(user.getIdUser());

        idChat = user.getIdUser();

        componentInit();
        showChatDetails();
        showMessageList();
        getUserDetails(idChat);
    }

    /*
     * Metodo che mostra tutti i messaggi della chat
     */
    private void showMessageList(){

        rcv_messages        =   (RecyclerView)findViewById(R.id.messagesList);
        messageListAdapter  =   new MessagesListAdapter(getApplicationContext(), db.getChatMessages(idChat));

        messageListAdapter.setOnItemCLickListener(this);

        rcv_messages.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        rcv_messages.setAdapter(messageListAdapter);

        if(messageListAdapter.getItemCount() > 0)
            rcv_messages.scrollToPosition(messageListAdapter.getItemCount() - 1);
    }

    /*
     * Metodo che mostra i dettagli della chat
     */
    private void showChatDetails(){

        txv_name.setText(user.getName());
        txv_country.setText(user.getCountry());

        if(user.thumbnailIsNotNull())
            imgv_chatThumbnail.setImageBitmap(Utility.getBitmap(user.getThumbnail()));
        else
            imgv_chatThumbnail.setImageResource(R.drawable.hoc);
    }

    private void componentInit(){

        edt_message             =   (EditText)findViewById(R.id.message);
        txv_name                =   (TextView)findViewById(R.id.name);
        txv_country             =   (TextView)findViewById(R.id.country);
        imgv_chatThumbnail      =   (ImageView)findViewById(R.id.image);


        findViewById(R.id.lytChatInfo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ChatActivity.this, ProfileActivity.class);

                intent.putExtra(SQLiteHandler.KEY_USER_ID,  user.getIdUser());
                // si indica che il profilo da visualizzare è di un utente conosciuto
                intent.putExtra(AppConfig.PROFILE_TYPE_TAG, AppConfig.ProfileType.KNOWN_CONTACT);

                startActivity(intent);
                Utility.startActivityTransition(ChatActivity.this, true);
            }
        });

        edt_message.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if(messageListAdapter.getItemCount()>0){
                    rcv_messages.smoothScrollToPosition(messageListAdapter.getItemCount() - 1);
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.send).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String message = edt_message.getText().toString();
                edt_message.setText("");

                if(!message.isEmpty()){

                    SimpleDateFormat sdf    =   new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String strDate          =   sdf.format(Calendar.getInstance().getTime());

                    int lastMessageId       =   db.insertMessage(idUser,
                                                                    user,
                                                                    message,
                                                                    strDate,
                                                                    false);

                    MessageItem messageItem =   new MessageItem(lastMessageId,
                                                                message,
                                                                strDate,
                                                                idUser,
                                                                idChat,
                                                                false);

                    messageListAdapter.insert(messageItem);
                    messageListAdapter.notifyDataSetChanged();
                    rcv_messages.smoothScrollToPosition(messageListAdapter.getItemCount() - 1);

                    sendMessage(messageItem);
                }
            }
        });
    }

    /*
     * Funzione che effettua la richiesta httppost per inviare il messaggio
     */
    private void sendMessage(final MessageItem message){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_SEND, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jObj =   new JSONObject(response);
                    boolean error   =   jObj.getBoolean("error");

                    if (!error) {

                        db.setMessageSended(jObj.getInt(SQLiteHandler.KEY_MESSAGE_ID));

                        messageListAdapter.data = db.getChatMessages(idChat);
                        messageListAdapter.notifyDataSetChanged();
                        rcv_messages.smoothScrollToPosition(messageListAdapter.getItemCount() - 1);

                        Utility.playNotificationSound(getApplicationContext());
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
                                                        getApplicationContext());
    }

    /*
     * Metodo che effettua una richiesta http post al server per ottenere gli ultimi dettagli dell'utente destinatario della chat
     */
    public void getUserDetails(final int idUser){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jObj = new JSONObject(response);
                    boolean error = jObj.getBoolean("error");
                    if (!error) {
                        user       =   new UserItem(idUser,
                                                            jObj.getString(SQLiteHandler.KEY_NAME),
                                                            jObj.getString(SQLiteHandler.KEY_COUNTRY),
                                                            jObj.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                            jObj.getString(SQLiteHandler.KEY_JOB),
                                                            jObj.getString(SQLiteHandler.KEY_VISITED),
                                                            null,
                                                            jObj.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                            jObj.getInt(SQLiteHandler.KEY_BYEAR));

                        db.updateDetails(user);
                        showChatDetails();
                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {}
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();

                params.put(AppConfig.TAG,               AppConfig.GET_DETAILS_TAG);
                // l'id dell'utente da cercare è quello della chat stessa (vedi DB)
                params.put(SQLiteHandler.KEY_USER_ID,   String.valueOf(idChat));
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq,
                                                        AppConfig.GET_DETAILS_TAG,
                                                        getApplicationContext());
    }

    @Override
    protected void onPause() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mBroadcastReceiver);
        super.onPause();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(getIntent().getExtras().getInt("notificationIdChat",0) != idChat && getIntent().getExtras().getInt("notificationIdChat",0) !=0) {
            idChat = getIntent().getExtras().getInt("notificationIdChat", 0);
            user    =   db.getUserDetails(idChat);

            if(user == null)
                user    =   new UserItem();

            user.setIdUser(idChat);
        }

        // si rimuovono le notifiche rimaste in sospeso per questa chat
        pref.removeNotification(idChat);

        Utility.cancelNotification(getApplicationContext());

        showChatDetails();
        showMessageList();

        getUserDetails(idChat);
        LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, new IntentFilter("message"));
    }

    BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            Utility.cancelNotification(getApplicationContext());
            pref.removeNotification(idChat);

            // si richiede all'adapter l'aggiornamento della lista visualizzata dei messaggi
            messageListAdapter.data = db.getChatMessages(idChat);
            messageListAdapter.notifyDataSetChanged();
            rcv_messages.smoothScrollToPosition(messageListAdapter.getItemCount() - 1);
            Utility.playNotificationSound(getApplicationContext());
        }
    };

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Utility.startActivityTransition(ChatActivity.this, AppConfig.ACTIVITY_CLOSING);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id)
        {
            case android.R.id.home:
                super.onOptionsItemSelected(item);
                this.finish();
                Utility.startActivityTransition(ChatActivity.this, AppConfig.ACTIVITY_CLOSING);
                break;
        }
        return true;
    }

    @Override
    public void onItemClick(View view, int position) {}

    @Override
    public void onLongItemClick(View view, int position) {}


}
