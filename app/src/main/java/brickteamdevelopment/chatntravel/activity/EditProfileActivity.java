package brickteamdevelopment.chatntravel.activity;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.util.Base64;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import brickteamdevelopment.chatntravel.R;
import brickteamdevelopment.chatntravel.adapter.StringSpinnerAdapter;
import brickteamdevelopment.chatntravel.helper.AppConfig;
import brickteamdevelopment.chatntravel.helper.AppController;
import brickteamdevelopment.chatntravel.helper.ProgressDialogManager;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.UserItem;

public class EditProfileActivity extends AppCompatActivity {

    private SQLiteHandler           db;
    private SessionManager          session;
    private UserItem                user;
    private Toolbar                 toolbar;
    private ImageView               imgView;
    private ProgressDialogManager   dialog;

    private boolean                 isFirstEdit;

    private EditText                edt_name,
                                    edt_description,
                                    edt_job,
                                    edt_visited;

    private Spinner                 spinner_nation,
                                    spinner_year;


    private StringSpinnerAdapter    spinnerNationAdapter,
                                    spinnerBirthAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_profile_layout);

        isFirstEdit         =   getIntent().getExtras().getBoolean(AppConfig.IS_FIRST_EDIT_TAG,false);

        db                  =   new SQLiteHandler(getApplicationContext());
        session             =   new SessionManager(getApplicationContext());
        dialog              =   new ProgressDialogManager(EditProfileActivity.this);
        int idUser          =   session.loggedUser();
        user                =   db.getUserDetails(idUser);

        toolbar             =   (Toolbar)findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        componentInit();
    }

    public void componentInit(){

        edt_name                =   (EditText)findViewById(R.id.name);
        edt_description         =   (EditText)findViewById(R.id.description);
        edt_job                 =   (EditText)findViewById(R.id.job);
        edt_visited             =   (EditText)findViewById(R.id.visited);
        imgView                 =   (ImageView)findViewById(R.id.image);
        spinner_nation          =   (Spinner)findViewById(R.id.spinner_country);;
        spinner_year            =   (Spinner)findViewById(R.id.spinner_birth);

        spinnerNationAdapter    =   new StringSpinnerAdapter(getApplicationContext());
        spinnerBirthAdapter     =   new StringSpinnerAdapter(getApplicationContext());

        spinnerNationAdapter.addItems(getNationsSpinnerData());
        spinner_nation.setAdapter(spinnerNationAdapter);
        spinner_nation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                user.setCountry(spinnerNationAdapter.getTitle(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerBirthAdapter.addItems(getYearSpinnerData());
        spinner_year.setAdapter(spinnerBirthAdapter);
        spinner_year.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                user.setBirthYear(Integer.parseInt(spinnerBirthAdapter.getTitle(position)));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        imgView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadImagefromGallery();
            }
        });

        showDetails();
    }

    /*
     * Metodo che mostra tutti i dettagli dell'utente
     */
    private void showDetails(){

        edt_name.setText(user.getName());
        edt_description.setText(user.getDescription());
        edt_job.setText(user.getJob());
        edt_visited.setText(user.getVisited());

        if(user.countryIsNotNull())
            spinner_nation.setSelection(spinnerNationAdapter.getElementPosition(user.getCountry()));

        if(user.birthYearIsValid())
            spinner_year.setSelection(spinnerBirthAdapter.getElementPosition(String.valueOf(user.getBirthYear())));

        if(user.imageIsNotNull())
            imgView.setImageBitmap(Utility.getBitmap(user.getThumbnail()));
    }

    private static int RESULT_LOAD_IMG = 1;

    /*
     * Metodo che apre la galleria del telefono per selezionare un'immagine
     */
    public void loadImagefromGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, RESULT_LOAD_IMG);
    }

    /*
     * Evento chiamato quando l'utente ha selezionato un'immagine dalla galleria
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            if (requestCode == RESULT_LOAD_IMG
                    && resultCode == RESULT_OK
                    && null != data) {


                Uri selectedImage   =   data.getData();
                Bitmap scaledBitmap =   Utility.createScaledBitmap(getPath(selectedImage),
                                                                    getApplicationContext(),
                                                                    selectedImage);

                user.setImage(Utility.getImageStringFromScaledBitmap(scaledBitmap));
                user.setThumbnail(Utility.getThumbnailStringFromScaledBitmap(scaledBitmap));
                imgView.setImageBitmap(Utility.getBitmap(user.getThumbnail()));

            } else {
                Toast.makeText(this, "You haven't picked Image", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG).show();
        }
    }

    public String getPath(Uri uri) {
        // just some safety built in
        if( uri == null ) {
            // TODO perform some logging or show user feedback
            return null;
        }
        // try to retrieve the image from the media store first
        // this will only work for images selected from gallery
        String[] projection = { MediaStore.Images.Media.DATA };
        Cursor cursor = managedQuery(uri, projection, null, null, null);
        if( cursor != null ){
            int column_index = cursor
                    .getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            return cursor.getString(column_index);
        }
        // this is our fallback here
        return uri.getPath();
    }

    /*
     * Metodo che effettua una richesta httppost che invia i dati relativi all'utente
     */
    public void updateDetails(){

        dialog.setMessage("udateDetails");
        dialog.show();

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                dialog.hide();
                try {

                    JSONObject jObj = new JSONObject(response);
                    boolean error   = jObj.getBoolean("error");

                    if (!error) {

                        user       =   new UserItem(user.getIdUser(),
                                                    user.getName(),
                                                    jObj.getString(SQLiteHandler.KEY_COUNTRY),
                                                    jObj.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                    jObj.getString(SQLiteHandler.KEY_JOB),
                                                    jObj.getString(SQLiteHandler.KEY_VISITED),
                                                    user.getImage(),
                                                    jObj.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                    jObj.getInt(SQLiteHandler.KEY_BYEAR));

                        db.updateDetails(user);

                        if(isFirstEdit){
                            Intent returnIntent = new Intent();
                            setResult(Activity.RESULT_OK,returnIntent);
                        }

                        finish();
                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                ToastManager.handleVolleyToast( getApplicationContext(), error);
                dialog.hide();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();
                params.put(AppConfig.TAG,                   AppConfig.UPDATE_DETAILS_TAG);
                params.put( SQLiteHandler.KEY_USER_ID,      String.valueOf(user.getIdUser()));
                params.put( SQLiteHandler.KEY_NAME,         user.getName());
                params.put( SQLiteHandler.KEY_IMAGE,        user.getImage());
                params.put( SQLiteHandler.KEY_THUMBNAIL,    user.getThumbnail());
                params.put( SQLiteHandler.KEY_DESCRIPTION,  user.getDescription());
                params.put( SQLiteHandler.KEY_JOB,          user.getJob());
                params.put( SQLiteHandler.KEY_BYEAR,        String.valueOf(user.getBirthYear()));
                params.put( SQLiteHandler.KEY_VISITED,      user.getVisited());
                params.put( SQLiteHandler.KEY_COUNTRY,      user.getCountry());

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
            public void retry(VolleyError error) throws VolleyError {}
        });

        AppController.getInstance().addToRequestQueue(strReq,
                                                        AppConfig.UPDATE_DETAILS_TAG,
                                                        getApplicationContext());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_one, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        switch (id)
        {
            case R.id.done:

                // se viene premuto l'opzione ok presente nel menu
                if (!user.imageIsNotNull())
                    user.setImage("");

                user.setName(((EditText)findViewById(R.id.name)).getText().toString());
                user.setDescription(((EditText)findViewById(R.id.description)).getText().toString());
                user.setJob(((EditText)findViewById(R.id.job)).getText().toString());
                user.setVisited(((EditText)findViewById(R.id.visited)).getText().toString());

                updateDetails();

                break;
            case android.R.id.home:

                if(!isFirstEdit){
                    super.onOptionsItemSelected(item);
                    this.finish();

                    Utility.startActivityTransition(EditProfileActivity.this,AppConfig.ACTIVITY_CLOSING);
                }

                break;
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Utility.startActivityTransition(EditProfileActivity.this, AppConfig.ACTIVITY_CLOSING);
    }

    private List<String> getYearSpinnerData(){

        int year                =   Calendar.getInstance().get(Calendar.YEAR);
        List<String> yearList   =   new ArrayList<String>();

        for(int i = year; i > year - 100; i--)
            yearList.add(String.valueOf(i));

        return yearList;
    }

    private List<String> getNationsSpinnerData() {

        List<String> list   =   new ArrayList<>();
        String[] countries  =   getResources().getStringArray(R.array.Country);

        for(int i = 0; i < countries.length; i++)
            list.add(countries[i]);

        return list;
    }
}
