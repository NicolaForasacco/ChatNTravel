package brickteamdevelopment.chatntravel.activity;

import android.content.Intent;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.UserItem;


public class ProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private SQLiteHandler db;
    private SessionManager session;
    private TextView txvName;
    private TextView txvCountry;
    private TextView txvJob;
    private TextView txvAge;
    private TextView txvVisited;
    private TextView txvDescription;
    private ImageView img;
    private Button editBtn;
    private AppConfig.ProfileType profileType;
    private LinearLayout progress;
    private FloatingActionButton fab;
    private UserItem user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        profileType = (AppConfig.ProfileType)getIntent().getExtras().get(AppConfig.PROFILE_TYPE_TAG);
 
        
        if(profileType != AppConfig.ProfileType.LOGGED_USER && profileType != AppConfig.ProfileType.KNOWN_CONTACT)
            //se l'activity è chiamata per mostrare un nuovo utente si mostra il layout con il fabButton
            setContentView(R.layout.details_fab_layout);
        else
            setContentView(R.layout.details_nofab_layout);

        db = new SQLiteHandler(getApplicationContext());
        session = new SessionManager(getApplicationContext());
        componentInit();

        if(profileType == AppConfig.ProfileType.LOGGED_USER){
            
            user = db.getUserDetails(session.loggedUser());
            showDetails();
        }else {
            
            // Se l'utente da visualizzare non è quello loggato
            int idUser = getIntent().getExtras().getInt(SQLiteHandler.KEY_USER_ID);
            getUserDetails(idUser);  // Si effettua una richiesta httppost al server per ottenere i dettagli dell'utente
            user = db.getUserDetails(idUser);  // Si cercano in ogni caso di ottenere dei dati provando a vedere sel nel db sono già presenti dettagli sull'utente

            if(user != null){
                showDetails();
            }else {
                findViewById(R.id.details_layout).setVisibility(View.INVISIBLE);
                progress.setVisibility(View.VISIBLE);
            }
        }
    }

    public void showDetails(){
        
        if(user.nameIsNotNull())
            txvName.setText(user.getName());

        if(user.countryIsNotNull())
            txvCountry.setText(user.getCountry());

        if(user.jobIsNotNull())
            txvJob.setText(user.getJob());

        if(user.descriptionIsNotNull())
            txvDescription.setText(user.getDescription());

        if(user.birthYearIsValid())
            txvAge.setText(String.valueOf(user.getBirthYear()));

        if(user.visitedIsNotNull())
            txvVisited.setText(user.getVisited());

        if(user.thumbnailIsNotNull())
            img.setImageBitmap(Utility.getBitmap(user.getThumbnail()));
        else
            img.setImageResource(R.drawable.hoc);
    }

    @Override
    protected void onResume() {
        super.onResume();
        componentInit();

        if(profileType == AppConfig.ProfileType.LOGGED_USER){

            user = db.getUserDetails(session.loggedUser());
            showDetails();
        }else {

            // Se l'utente da visualizzare non è quello loggato
            int idUser = getIntent().getExtras().getInt(SQLiteHandler.KEY_USER_ID);
            getUserDetails(idUser);  // Si effettua una richiesta httppost al server per ottenere i dettagli dell'utente
            user = db.getUserDetails(idUser);  // Si cercano in ogni caso di ottenere dei dati provando a vedere sel nel db sono già presenti dettagli sull'utente

            if(user != null){
                showDetails();
            }else {
                findViewById(R.id.details_layout).setVisibility(View.INVISIBLE);
                progress.setVisibility(View.VISIBLE);
            }
        }
    }

    public void componentInit(){

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        txvName = (TextView)findViewById(R.id.name);
        txvCountry = (TextView)findViewById(R.id.country);
        txvJob = (TextView)findViewById(R.id.job);
        txvDescription = (TextView)findViewById(R.id.description);
        txvAge = (TextView)findViewById(R.id.age);
        txvVisited = (TextView)findViewById(R.id.visited);
        img = (ImageView)findViewById(R.id.image);

        img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    Intent intent = new Intent(getApplicationContext(),FullScreenImageActivity.class);
                    intent.putExtra(SQLiteHandler.KEY_USER_ID,user.getIdUser());
                    intent.putExtra(AppConfig.PROFILE_TYPE_TAG,profileType);

                    startActivity(intent);
                    Utility.startActivityTransition(ProfileActivity.this, AppConfig.NEW_ACTIVITY_OPENING);


            }
        });

        if( ! (profileType == AppConfig.ProfileType.LOGGED_USER)) {

            progress = (LinearLayout) findViewById(R.id.progress);

            if(profileType == AppConfig.ProfileType.NEW_CONTACT){
                
                // Se è un nuovo utente si inizializza il fab button
                fab = (FloatingActionButton)findViewById(R.id.fab);
                fab.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (user.getIdUser() != 0) {

                            Bundle values = new Bundle();

                            values.putInt(SQLiteHandler.KEY_USER_ID, user.getIdUser());
                            values.putString(SQLiteHandler.KEY_NAME, user.getName());
                            values.putString(SQLiteHandler.KEY_COUNTRY, user.getCountry());
                            values.putString(SQLiteHandler.KEY_JOB, user.getJob());
                            values.putString(SQLiteHandler.KEY_VISITED, user.getVisited());
                            values.putString(SQLiteHandler.KEY_DESCRIPTION, user.getDescription());
                            values.putInt(SQLiteHandler.KEY_BYEAR, user.getBirthYear());
                            values.putInt(SQLiteHandler.KEY_ID_DETAILS, user.getIdDetails());
                            values.putString(SQLiteHandler.KEY_THUMBNAIL, user.getThumbnail());

                            Intent intent = new Intent(getApplicationContext(), ChatActivity.class);
                            intent.putExtra("user", values);
                            intent.putExtra("isNewChat", true);
                            startActivity(intent);
                            Utility.startActivityTransition(ProfileActivity.this, AppConfig.NEW_ACTIVITY_OPENING);
                        }
                    }
                });
            }
        }else {

            editBtn = (Button) findViewById(R.id.edit);
            editBtn.setVisibility(View.VISIBLE);

            editBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(getApplicationContext(), EditProfileActivity.class);
                    startActivity(intent);
                    Utility.startActivityTransition(ProfileActivity.this, AppConfig.NEW_ACTIVITY_OPENING);
                }
            });
        }
    }

    /*
     * Metodo che effettua la richiesta hhtppost al server richiedendo i dettagli dell'utente attualmente visualizzato
     */
    public void getUserDetails(final int idUser){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {

                progress.setVisibility(View.GONE);
                findViewById(R.id.details_layout).setVisibility(View.VISIBLE);

                try {
                    JSONObject jObj = new JSONObject(response);
                    boolean error = jObj.getBoolean("error");

                    if ( ! error) {

                        JSONObject details=jObj.getJSONObject(SQLiteHandler.DETAILS_TABLE);

                        String name = jObj.getString(SQLiteHandler.KEY_NAME);
                        int idDetails = details.getInt(SQLiteHandler.KEY_ID_DETAILS);
                        String description = details.getString(SQLiteHandler.KEY_DESCRIPTION);
                        String job = details.getString(SQLiteHandler.KEY_JOB);
                        String visited = details.getString(SQLiteHandler.KEY_VISITED);
                        String thumbnail = details.getString(SQLiteHandler.KEY_THUMBNAIL);
                        int birthYear = ( ! details.isNull(SQLiteHandler.KEY_BYEAR))? details.getInt(SQLiteHandler.KEY_BYEAR): 0;
                        String country = details.getString(SQLiteHandler.KEY_COUNTRY);

                        user = new UserItem(idUser,
                                idDetails,
                                name,
                                country,
                                description,
                                job, visited,
                                "",
                                thumbnail,
                                birthYear);

                        db.updateDetails(user);  // Se aggiornano i dati dell'utente nel db locale(ovviamente solo se l'utente è già presnte e quindi solo se si è già creata una chat per questo utente)
                        showDetails();

                    } else {
                        String errorMsg = jObj.getString("error_msg");
                        Toast.makeText(getApplicationContext(), errorMsg, Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(),error.getMessage(), Toast.LENGTH_LONG).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<String, String>();
                params.put(AppConfig.TAG,AppConfig.GET_DETAILS_TAG);
                params.put(SQLiteHandler.KEY_USER_ID, String.valueOf(idUser));
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq,AppConfig.GET_DETAILS_TAG, getApplicationContext());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Utility.startActivityTransition(ProfileActivity.this, AppConfig.ACTIVITY_CLOSING);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id)
        {
            case android.R.id.home:
                super.onOptionsItemSelected(item);
                this.finish();
                Utility.startActivityTransition(ProfileActivity.this, AppConfig.ACTIVITY_CLOSING);
                break;
        }
        return true;
    }
}