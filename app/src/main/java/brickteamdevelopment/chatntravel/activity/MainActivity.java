package brickteamdevelopment.chatntravel.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.ActivityOptionsCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v4.util.Pair;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.adapter.ChatListAdapter;
import brickteamdevelopment.chatntravel.adapter.ProfilesListAdapter;
import brickteamdevelopment.chatntravel.gcm.GcmIntentService;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.UserItem;


public class MainActivity extends AppCompatActivity implements ChatListAdapter.OnItemClickListener,ProfilesListAdapter.OnItemClickListener {

    private SQLiteHandler                       db;
    private PreferencesManager                  pref;
    private ChatListAdapter                     chatListAdapter;
    private ProfilesListAdapter                 profileListAdapter;
    private Boolean                             isUserSearching = false;

    private android.support.v7.widget.Toolbar   toolbar;
    private FloatingActionButton                fab;
    private LinearLayout                        lyt_progress;
    private RelativeLayout                      lyt_search;
    private EditText                            edt_search;

    private RecyclerView                        rv_chats,
            rv_profiles;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pref = new PreferencesManager(getApplicationContext());
        if( ! pref.isLoggedIn()){
            //se nessun utente è loggato
            startActivity(new Intent(getApplicationContext(), SignUpActivity.class));
            finish();
        }else {

            db = new SQLiteHandler(getApplicationContext());
            if (checkPlayServices())
                registerGCM();

            componentInit();
        }
    }

    private void componentInit(){

        toolbar     =   (Toolbar)findViewById(R.id.toolbar);
        lyt_progress =   (LinearLayout)findViewById(R.id.progress);
        lyt_search =   (RelativeLayout)findViewById(R.id.lytSearch);
        fab =   (FloatingActionButton)findViewById(R.id.fab);

        setSupportActionBar(toolbar);
        toolbar.setTitle(R.string.app_name);

        //fab per mostrare la barra di ricerca
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSearchElements();
            }
        });

        showChatList();
    }

    /*
     * Metodo che mostra tutti gli elementi presenti durante la  ricerca :
     * - edit text
     * - bottone cancella
     * - lista risultati
     */
    private void showSearchElements(){

        isUserSearching = true;

        fab.setVisibility(View.INVISIBLE);
        lyt_search.setVisibility(View.VISIBLE);

        this.showProfileList();

        edt_search = (EditText)findViewById(R.id.edtSearch);
        edt_search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s,
                                          int start,
                                          int count,
                                          int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                //  nel caso in cui il testo cambi e non sia vuoto inizia la ricerca
                rv_chats.setVisibility(View.INVISIBLE);
                if (s.length() != 0) {

                    lyt_progress.setVisibility(View.VISIBLE);
                    search(edt_search.getText().toString());
                }else {

                    //il testo è vuoto quindi si mostra una lista vuota
                    showProfileList();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btnCancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideSearchElements();
            }
        });
    }

    private void hideSearchElements(){

        if(isUserSearching){

            edt_search.setText("");

            InputMethodManager inputMethodManager = (InputMethodManager)getSystemService(Activity.INPUT_METHOD_SERVICE);
            inputMethodManager.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);

            lyt_search.setVisibility(View.INVISIBLE);
            lyt_progress.setVisibility(View.GONE);
            fab.setVisibility(View.VISIBLE);

            isUserSearching = false;
            showChatList();
        }
    }


    /*
     * Metodo che inizializza e mostra la lista delle chat
     */
    private void showChatList(){

        rv_chats            =   (RecyclerView)findViewById(R.id.chatList);
        chatListAdapter     =   new ChatListAdapter(getApplicationContext(),
                                                    db.getChatList(),
                                                    R.layout.user_row_layout);

        chatListAdapter.setOnItemCLickListener(this);

        rv_chats.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        rv_chats.setAdapter(chatListAdapter);
        rv_chats.setVisibility(View.VISIBLE);
    }

    /*
     * Metodo che inizializza e mostra la lista dei risultati di ricerca
     */
    private void showProfileList(){

        rv_profiles =   (RecyclerView)findViewById(R.id.chatList);
        profileListAdapter  =   new ProfilesListAdapter(getApplicationContext(),
                Collections.EMPTY_LIST,
                R.layout.user_row_layout);

        profileListAdapter.setOnItemCLickListener(this);

        rv_profiles.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
        rv_profiles.setAdapter(profileListAdapter);
        rv_profiles.setVisibility(View.VISIBLE);
    }

    /*
     * Metodo che effettua la chiamata http post al server inviando la stringa cercata dall'utente
     * Il risultato della ricerca sarà una lista di utenti che corrispondono alla ricerca fatta
     */
    public void search(final String strToSearch){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_SEARCH, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                int lastResultNumber = profileListAdapter.data.size();

                try {

                    // si controlla che la stringa ricercata sia la stessa di quella presente nella barra di ricerca
                    // questo per evitare che le response a ricerche precedenti all'utlima effettuata non vengano mostrate
                    if(strToSearch.compareTo(edt_search.getText().toString())==0){

                        JSONObject jObj =   new JSONObject(response);
                        boolean error   =   jObj.getBoolean("error");

                        profileListAdapter.data.clear();
                        profileListAdapter.notifyDataSetChanged();

                        if ( ! error) {

                            JSONArray users = jObj.getJSONArray("users");
                            for(int i = 0; i < users.length(); i++) {

                                JSONObject user =   users.getJSONObject(i);
                                UserItem u      =   new UserItem(user.getInt(SQLiteHandler.KEY_USER_ID),
                                        user.getString(SQLiteHandler.KEY_NAME),
                                        user.getString(SQLiteHandler.KEY_COUNTRY),
                                        user.getString(SQLiteHandler.KEY_THUMBNAIL)
                                );
                                profileListAdapter.insert(u);
                            }

                            profileListAdapter.notifyDataSetChanged();
                            lyt_progress.setVisibility(View.GONE);
                            rv_profiles.setVisibility(View.VISIBLE);

                            if(profileListAdapter.data.size() < 1)
                                ToastManager.handleToast(getApplicationContext(), "No matching result");

                        } else {
                            lyt_progress.setVisibility(View.GONE);
                            ToastManager.handleToast(getApplicationContext(), jObj.getString("error_msg"));
                        }
                    }else{

                        //non viene mostrato il risultato della  ricerca quindi si mostrano i risultati dell'ultima ricerca
                        lyt_progress.setVisibility(View.GONE);
                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                lyt_progress.setVisibility(View.GONE);
                rv_profiles.setVisibility(View.VISIBLE);
                ToastManager.handleVolleyToast(getApplicationContext(), error);
            }
        }) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();
                params.put(AppConfig.TAG,               AppConfig.SEARCH_TAG);
                params.put("strToSearch",               strToSearch);
                params.put(SQLiteHandler.KEY_USER_ID,   String.valueOf(pref.loggedUser()));
                return params;
            }
        };
        AppController.getInstance().addToRequestQueue(strReq,
                AppConfig.SEARCH_TAG,
                getApplicationContext());
    }

    @Override
    public void onBackPressed() {

        if(isUserSearching)
            hideSearchElements();
        else
            super.onBackPressed();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        switch(id)
        {
            case R.id.profile:
                super.onOptionsItemSelected(item);

                Intent intent = new Intent(getApplicationContext(), ProfileActivity.class);

                //indico che il tipo di profilo che sarà visualizzato è quello dell'utente stesso
                intent.putExtra(AppConfig.PROFILE_TYPE_TAG, AppConfig.ProfileType.LOGGED_USER);
                startActivity(intent);

                Utility.startActivityTransition(MainActivity.this, AppConfig.NEW_ACTIVITY_OPENING);
                break;
            case R.id.settings:

                super.onOptionsItemSelected(item);
                startActivityForResult(new Intent(getApplicationContext(),SettingsActivity.class),1);

                Utility.startActivityTransition(MainActivity.this, AppConfig.NEW_ACTIVITY_OPENING);
                break;
        }
        return true;
    }

    /*
     * Evento chiamato quando avviene un click sulla lista mostrata
     * Se la lista mostrata è quella dei risultati di ricerca(isUserSearching) si chiama un'activity per mostrare il profilo dell'utente
     * Se invece la lista mostra le chat disponibili allora si apre la chat
     */
    @Override
    public void onItemClick(View view, int position) {

        Intent intent;

        if( ! isUserSearching){

            //è stata effettuato un click su una chat
            intent = new Intent(getApplicationContext(), ChatActivity.class);

            //viene indicato che non è una nuova chat
            intent.putExtra(AppConfig.IS_NEW_CHAT, false);
            //viene indicato il destinatario della chat(che è l'id della chat stessa) (vedi DB)
            intent.putExtra(SQLiteHandler.KEY_USER_ID, chatListAdapter.data.get(position).getIdRecipient());

            startActivity(intent);
            Utility.startActivityTransition(MainActivity.this, true);

        }else {

            //è stato effettuato un click su un profilo
            intent = new Intent(getApplicationContext(), ProfileActivity.class);

            //viene indicato l'id dell'utente
            intent.putExtra(SQLiteHandler.KEY_USER_ID, profileListAdapter.data.get(position).getIdUser());
            //viene indicato che il tipo di profilo che sarà visualizzato è un nuovo contatto
            intent.putExtra(AppConfig.PROFILE_TYPE_TAG, AppConfig.ProfileType.NEW_CONTACT);

            ActivityOptionsCompat options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                    MainActivity.this,
                    new Pair<View, String>(view.findViewById(R.id.title),       "transition_name"),
                    new Pair<View, String>(view.findViewById(R.id.subtitle),    "transition_country"),
                    new Pair<View, String>(view.findViewById(R.id.img),         "transition_image")
            );
            ActivityCompat.startActivity(MainActivity.this,
                    intent,
                    options.toBundle());
        }
    }

    /*
     * Metodo chiamato quando l'utente preme per un tempo prolungato una chat
     */
    @Override
    public void onLongItemClick(View view, final int position) {

        if( ! isUserSearching) {
            //viene chiesto all'utente se vuole eliminare la chat cliccata
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(R.string.delete_chat)
                    .setMessage(R.string.delete_chat_question)
                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                            pref.removeNotification(chatListAdapter.data.get(position).getIdRecipient());
                            db.deleteChat(chatListAdapter.data.get(position).getIdRecipient());
                            showChatList();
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
    }

    @Override
    protected void onResume() {
        super.onResume();

        Utility.cancelNotification(getApplicationContext());

        LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, new IntentFilter("message"));
        LocalBroadcastManager.getInstance(this).registerReceiver(mBroadcastReceiver, new IntentFilter(AppConfig.NO_INTERNET_CONNECTION));

        if( ! isUserSearching)
            showChatList();
    }


    /*
     * Broadcast receiver che resta in ascolto di intent da parte del gcmPushReceiver
     * Se arriva un intent si aggiorna la lista delle chat
     */
    BroadcastReceiver mBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            if(intent.getAction().equals(AppConfig.SENT_TOKEN_TO_SERVER)){

            }else if(intent.getAction().equals(AppConfig.NO_INTERNET_CONNECTION)){

                //è arrivato un intent che indica la mancanza di connessione
                Snackbar snackbar = Snackbar
                        .make((findViewById(R.id.coordinator_lyt)), R.string.internet_error, Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.retry, new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                registerGCM();
                            }
                        });

                snackbar.setActionTextColor(Color.RED);

                View sbView         =   snackbar.getView();
                TextView textView   =   (TextView)sbView.findViewById(android.support.design.R.id.snackbar_text);
                textView.setTextColor(Color.WHITE);
                snackbar.show();

            }else{

                //è arrivato un nuovo messaggio
                Utility.cancelNotification(getApplicationContext());

                Utility.playNotificationSound(getApplicationContext());
                if( ! isUserSearching)
                    //viene ricreata la lista delle chat in modo da vederle aggiornate
                    showChatList();
            }
        }
    };

    @Override
    protected void onPause() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mBroadcastReceiver);
        super.onPause();
    }

    @Override
    protected void onStop() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mBroadcastReceiver);
        super.onStop();
    }

    /*
     * Metodo che controlla la presenza dei google play service
     */
    private boolean checkPlayServices() {

        GoogleApiAvailability apiAvailability   =   GoogleApiAvailability.getInstance();
        int resultCode                          =   apiAvailability.isGooglePlayServicesAvailable(this);

        if (resultCode != ConnectionResult.SUCCESS) {

            if (apiAvailability.isUserResolvableError(resultCode)) {

                apiAvailability.getErrorDialog(this,
                        resultCode,
                        9000
                ).show();
            }else {

                Toast.makeText(getApplicationContext(),
                        "This device is not supported. Google Play Services not installed!",
                        Toast.LENGTH_LONG
                ).show();
                finish();
            }
            return false;
        }
        return true;
    }

    /*
     * Metodo che fa partire il servizio che si occupa di ottenere il gcm registration id
     */
    private void registerGCM() {

        Intent intent = new Intent(this, GcmIntentService.class);
        intent.putExtra("key", "register");
        startService(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if(requestCode == 1){
            if(resultCode == Activity.RESULT_OK){

                // se l'utente nell'activity settings ha effettuato il logout o ha eliminato l'account e l'operazione è andata a buon fine
                // si ricrea l'activity principale per far vedere la schermata di login/singup
                this.recreate();
            }
        }
    }
}
