package brickteamdevelopment.chatntravel.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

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
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.MessageItem;
import brickteamdevelopment.chatntravel.model.UserItem;

public class ChatActivity extends AppCompatActivity implements MessagesListAdapter.OnItemClickListener{

    private SessionManager      pref;
    private Toolbar             toolbar;
    private SQLiteHandler       db;
    private RecyclerView        messageList;
    private MessagesListAdapter messageListAdapter;
    private UserItem            user;                            // Indica il destinatario della chat
    private int                 idUser,
                                lastMessageId,
                                idChat;

    private EditText            messageTxv;
    private TextView            txv_name,
                                txv_country;

    private ImageView           imgView_chatThumbnail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chat_layout);

        Utility.cancelNotification(getApplicationContext());

        db          =   new SQLiteHandler(getApplicationContext());
        pref        =   new SessionManager(getApplicationContext());
        idUser      =   pref.loggedUser();
        toolbar     =   (Toolbar)findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        if(getIntent().getExtras().getBoolean("isNewChat")) {
            
            // Se è una nuova chat ottengo le informazioni del destinatario dal bundle contenuto negli extra dell'intent
            Bundle values   =   getIntent().getExtras().getBundle("user");
            user            =   new UserItem(values.getInt(SQLiteHandler.KEY_USER_ID),
                                                values.getInt(SQLiteHandler.KEY_ID_DETAILS),
                                                values.getString(SQLiteHandler.KEY_NAME),
                                                values.getString(SQLiteHandler.KEY_COUNTRY),
                                                values.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                values.getString(SQLiteHandler.KEY_JOB),
                                                values.getString(SQLiteHandler.KEY_VISITED),
                                                null,
                                                values.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                values.getInt(SQLiteHandler.KEY_BYEAR));

        }else {
            
            // Se non è una chat nuova ottengo i dettagli dell'utente dal db
            user    =   new UserItem();
            user    =   db.getUserDetails(user.getIdUser());
            user.setIdUser(getIntent().getExtras().getInt(SQLiteHandler.KEY_USER_ID));

        }

        pref.removeNotification(user.getIdUser());
        idChat = user.getIdUser();



        messageList         =   (RecyclerView)findViewById(R.id.recyclerView_messages_list);
        messageListAdapter  =   new MessagesListAdapter(getApplicationContext(), db.getChatMessages(user.getIdUser()));

        messageListAdapter.setOnItemCLickListener(this);

        messageList.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        messageList.setAdapter(messageListAdapter);

        if(messageListAdapter.getItemCount() > 0)
            messageList.scrollToPosition(messageListAdapter.getItemCount() - 1);

        componentInit();
        showChatDetails();
    }

    private void showChatDetails(){

        txv_name.setText(user.getName());
        txv_country.setText(user.getCountry());

        if(user.thumbnailIsNotNull())
            imgView_chatThumbnail.setImageBitmap(Utility.getBitmap(user.getThumbnail()));
        else
            imgView_chatThumbnail.setImageResource(R.drawable.hoc);
    }

    private void componentInit(){

        messageTxv              =   (EditText)findViewById(R.id.message);
        txv_name                =   (TextView)findViewById(R.id.name);
        txv_country             =   (TextView)findViewById(R.id.country);
        imgView_chatThumbnail   =   (ImageView)findViewById(R.id.chat_img);

        findViewById(R.id.chat_info).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(ChatActivity.this, ProfileActivity.class);
                intent.putExtra(SQLiteHandler.KEY_USER_ID,  user.getIdUser());
                intent.putExtra(AppConfig.PROFILE_TYPE_TAG, AppConfig.ProfileType.KNOWN_CONTACT);


                startActivity(intent);
                Utility.startActivityTransition(ChatActivity.this, true);
            }
        });

        findViewById(R.id.send).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String message = messageTxv.getText().toString();
                messageTxv.setText("");
                if(!message.isEmpty()){

                    SimpleDateFormat sdf    =   new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String strDate          =   sdf.format(Calendar.getInstance().getTime());

                    lastMessageId           =   db.insertMessage(idUser,
                                                                    user,
                                                                    message,
                                                                    strDate);

                    MessageItem messageItem =   new MessageItem(lastMessageId,
                                                                message,
                                                                strDate,
                                                                idUser,
                                                                idChat,
                                                                false);

                    messageListAdapter.insert(messageItem);
                    messageListAdapter.notifyDataSetChanged();
                    messageList.smoothScrollToPosition(messageListAdapter.getItemCount() - 1);

                    sendMessage(message, strDate);
                }
            }
        });
    }

    /*
     * Funzione che effettua la richiesta httppost per inviare il messaggio
     */
    
    private void sendMessage(final String message,final String sendedAt){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_SEND, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jObj =   new JSONObject(response);
                    boolean error   =   jObj.getBoolean("error");

                    if (!error) {
                        
                        messageListAdapter.setSended(lastMessageId);
                        messageListAdapter.notifyDataSetChanged();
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

                params.put(AppConfig.TAG,                   AppConfig.SEND_TAG);
                params.put(SQLiteHandler.KEY_RECIPIENT,     String.valueOf(user.getIdUser()));   // Recipient inteso come destinatario del messaggio
                params.put(SQLiteHandler.KEY_MESSAGE_TEXT,  message);
                params.put(SQLiteHandler.KEY_SENDER,        String.valueOf(idUser));               // iduser che si riferisce al mittente ovvero l'utente attualmente loggato
                params.put(SQLiteHandler.KEY_SENDED_AT,     sendedAt);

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

    public void getUserDetails(final int idUser){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jObj = new JSONObject(response);
                    boolean error = jObj.getBoolean("error");
                    if (!error) {
                        JSONObject details  =   jObj.getJSONObject(SQLiteHandler.DETAILS_TABLE);

                        user                =   new UserItem(idUser,
                                                            details.getInt(SQLiteHandler.KEY_ID_DETAILS),
                                                            jObj.getString(SQLiteHandler.KEY_NAME),
                                                            details.getString(SQLiteHandler.KEY_COUNTRY),
                                                            details.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                            details.getString(SQLiteHandler.KEY_JOB),
                                                            details.getString(SQLiteHandler.KEY_VISITED),
                                                            null,
                                                            details.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                            (details.isNull(SQLiteHandler.KEY_BYEAR)) ? details.getInt(SQLiteHandler.KEY_BYEAR) : 0);
                        db.updateDetails(user);
                        showChatDetails();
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

                params.put(AppConfig.TAG,               AppConfig.GET_DETAILS_TAG);
                params.put(SQLiteHandler.KEY_USER_ID,   String.valueOf(idUser));
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq,
                                                        AppConfig.GET_DETAILS_TAG,
                                                        getApplicationContext());
    }


    @Override
    protected void onResume() {
        super.onResume();

        Utility.cancelNotification(getApplicationContext());

        showChatDetails();
        getUserDetails(user.getIdUser());

        LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, new IntentFilter("message"));
    }

    BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            Utility.cancelNotification(getApplicationContext());

            // Nel momento in cui si riceve un broadcast intent si richiede all'adapter l'aggiornamento della lista visualizzata dei messaggi
            messageListAdapter.data = db.getChatMessages(user.getIdUser());
            messageListAdapter.notifyDataSetChanged();
            messageList.smoothScrollToPosition(messageListAdapter.getItemCount() - 1);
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
