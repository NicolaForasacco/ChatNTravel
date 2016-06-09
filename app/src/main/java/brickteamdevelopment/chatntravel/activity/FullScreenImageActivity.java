package brickteamdevelopment.chatntravel.activity;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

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
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.UserItem;

public class FullScreenImageActivity  extends AppCompatActivity {

    private SQLiteHandler   db;
    private SessionManager  session;
    private UserItem        user;
    private ImageView       fullImage;

    @Override
    protected void onCreate( Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fullscreen_image);

        db                                  =   new SQLiteHandler(getApplicationContext());
        session                             =   new SessionManager(getApplicationContext());
        AppConfig.ProfileType profileType   =   (AppConfig.ProfileType)getIntent().getExtras().get(AppConfig.PROFILE_TYPE_TAG);
        fullImage                           =   (ImageView)findViewById(R.id.full_image);

        if(profileType == AppConfig.ProfileType.LOGGED_USER){

            // se l'utente da visualizzare è quello loggato
            (findViewById(R.id.progress_bar)).setVisibility(View.GONE);
            user = db.getUserDetails(session.loggedUser());
        }else {

            // se l'utente da visualizzare non è quello loggato
            int idUser  =   getIntent().getExtras().getInt(SQLiteHandler.KEY_USER_ID);
            // si effettua una richiesta httppost al server per ottenere i dettagli dell'utente
            user        =   db.getUserDetails(idUser);
        }

        getUserImage(user.getIdUser());
        if(user != null)
            showImage();
    }

    /*
     * Metodo che mostra l'immagine dell'utente
     */
    public void showImage(){
       if(user.imageIsNotNull()){
           fullImage.setVisibility(View.VISIBLE);
           fullImage.setImageBitmap(Utility.getBitmap(user.getImage()));
       }else {
           // nel caso in cui non sia presente l'immagine dell'utente si mostra la sua thumbnail
           if(user.thumbnailIsNotNull()){
               fullImage.setVisibility(View.VISIBLE);
               fullImage.setImageBitmap(Utility.getBitmap(user.getThumbnail()));
           }
       }
    }

    /*
     * Metodo che effettua la richiesta httppost al server per ottenere l'immagine richiesta
     */
    public void getUserImage(final int idUser){

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                try {
                    JSONObject jObj =  new JSONObject(response);
                    boolean error   =   jObj.getBoolean("error");

                    if ( ! error) {

                        (findViewById(R.id.progress_bar)).setVisibility(View.GONE);

                        String image = jObj.getString(SQLiteHandler.KEY_IMAGE);
                        user.setImage(image);

                        // Si aggiornano i dati dell'utente nel db locale(ovviamente solo se l'utente è già presnte e quindi solo se si è già creata una chat per questo utente)
                        db.updateUserImage(idUser,image);
                        showImage();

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
                params.put(AppConfig.TAG, AppConfig.GET_IMAGE_TAG);
                params.put(SQLiteHandler.KEY_USER_ID, String.valueOf(idUser));
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq,
                                                        AppConfig.GET_IMAGE_TAG,
                                                        getApplicationContext());
    }
}
