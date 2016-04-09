package brickteamdevelopment.chatntravel.activity;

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
import brickteamdevelopment.chatntravel.helper.Utility;
import brickteamdevelopment.chatntravel.model.UserItem;

public class EditProfileActivity extends AppCompatActivity {

    private Toolbar toolbar;

    private SQLiteHandler db;
    private SessionManager session;
    private EditText edt_name;
    private EditText edt_description;
    private EditText edt_job;
    private EditText edt_visited;
    private Spinner spinner_nation;
    private ImageView imgView;
    private UserItem user;

    private ProgressDialogManager dialog;
    private Spinner spinner_year;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_profile_layout);

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        session=new SessionManager(getApplicationContext());

        Intent intent=getIntent();
        int idUser=session.loggedUser();

        dialog=new ProgressDialogManager(EditProfileActivity.this);

        db=new SQLiteHandler(getApplicationContext());

        user=db.getUserDetails(idUser);
        componentInit();

    }

    public void componentInit(){

        final StringSpinnerAdapter spinnerNationAdapter = new StringSpinnerAdapter(getApplicationContext());
        spinnerNationAdapter.addItems(getNationsSpinnerData());

        spinner_nation = (Spinner)findViewById(R.id.spinner_country);
        spinner_nation.setAdapter(spinnerNationAdapter);
        spinner_nation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                user.country = spinnerNationAdapter.getTitle(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });



        final StringSpinnerAdapter spinnerBirthAdapter = new StringSpinnerAdapter(getApplicationContext());
        spinnerBirthAdapter.addItems(getYearSpinnerData());

        spinner_year=(Spinner)findViewById(R.id.spinner_birth);
        spinner_year.setAdapter(spinnerBirthAdapter);
        spinner_year.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                user.birthYear=Integer.parseInt(spinnerBirthAdapter.getTitle(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        edt_name=(EditText)findViewById(R.id.name);
        edt_description = (EditText) findViewById(R.id.description);
        edt_job=(EditText)findViewById(R.id.job);
        edt_visited=(EditText)findViewById(R.id.visited);

        edt_name.setText(user.name);
        edt_description.setText(user.description);
        edt_job.setText(user.job);
        edt_visited.setText(user.visited);

        if(user.country!=null) {
            spinner_nation.setSelection(spinnerNationAdapter.getElementPosition(user.country));
        }

        if(user.birthYear!=0){
            spinner_year.setSelection(spinnerBirthAdapter.getElementPosition(String.valueOf(user.birthYear)));
        }

        imgView=(ImageView)findViewById(R.id.image);
        imgView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadImagefromGallery(v);
            }
        });

        if(user.image!=null&&user.image.compareTo("")!=0) {
            imgView.setImageBitmap(Utility.getBitmap(user.image));
        }
    }

    private static int RESULT_LOAD_IMG = 1;

    public void loadImagefromGallery(View view) {
        // Create intent to Open Image applications like Gallery, Google Photos
        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        // Start the Intent
        startActivityForResult(galleryIntent, RESULT_LOAD_IMG);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        try {
            // When an Image is picked
            if (requestCode == RESULT_LOAD_IMG && resultCode == RESULT_OK
                    && null != data) {
                // Get the Image from data

                Uri selectedImage = data.getData();
                String[] filePathColumn = { MediaStore.Images.Media.DATA };

                // Get the cursor
                Cursor cursor = getContentResolver().query(selectedImage,
                        filePathColumn, null, null, null);
                // Move to first row
                cursor.moveToFirst();

                int columnIndex = cursor.getColumnIndex(filePathColumn[0]);
                String imgDecodableString = cursor.getString(columnIndex);
                cursor.close();

                Bitmap scaledBitmap=Utility.createScaledBitmap(imgDecodableString);
                // Set the Image in ImageView after decoding the String
                imgView.setImageBitmap(scaledBitmap);


                user.image=Utility.getImageStringFromScaledBitmap(scaledBitmap);
                user.thumbnail=Utility.getThumbnailStringFromScaledBitmap(scaledBitmap);

            } else {
                Toast.makeText(this, "You haven't picked Image",
                        Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_LONG)
                    .show();
        }

    }

    public void updateDetails(){
        final int idUser=session.loggedUser();
        final String tag_string_req = "updateDetails";
        //generate random code number
        dialog.setMessage("udateDetails");

        dialog.show();

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_DETAILS, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                dialog.hide();
                try {
                    JSONObject jObj = new JSONObject(response);
                    boolean error = jObj.getBoolean("error");
                    if (!error) {
                        JSONObject details=jObj.getJSONObject(SQLiteHandler.DETAILS_TABLE);

                        user.idDetails=details.getInt(SQLiteHandler.KEY_ID_DETAILS);
                        user.description=details.getString(SQLiteHandler.KEY_DESCRIPTION);
                        user.job=details.getString(SQLiteHandler.KEY_JOB);
                        user.visited=details.getString(SQLiteHandler.KEY_VISITED);
                        user.birthYear=details.getInt(SQLiteHandler.KEY_BYEAR);
                        user.country=details.getString(SQLiteHandler.KEY_COUNTRY);
                        user.thumbnail=details.getString(SQLiteHandler.KEY_THUMBNAIL);


                        db.updateDetails(user);
                        startActivity(new Intent(EditProfileActivity.this,MainActivity.class));
                        finish();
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
                dialog.hide();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();
                params.put("tag", tag_string_req);
                params.put(SQLiteHandler.KEY_USER_ID,String.valueOf(idUser));
                params.put(SQLiteHandler.KEY_NAME,user.name);

                params.put(SQLiteHandler.KEY_IMAGE,user.image);
                params.put(SQLiteHandler.KEY_THUMBNAIL,user.thumbnail);

                params.put(SQLiteHandler.KEY_DESCRIPTION,user.description);
                params.put(SQLiteHandler.KEY_JOB,user.job);
                params.put(SQLiteHandler.KEY_BYEAR,String.valueOf(user.birthYear));
                params.put(SQLiteHandler.KEY_VISITED,user.visited);
                params.put(SQLiteHandler.KEY_COUNTRY,user.country);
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
        AppController.getInstance().addToRequestQueue(strReq, tag_string_req, getApplicationContext());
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

                user.name=((EditText)findViewById(R.id.name)).getText().toString();
                user.description=((EditText)findViewById(R.id.description)).getText().toString();
                user.job=((EditText)findViewById(R.id.job)).getText().toString();
                user.visited=((EditText)findViewById(R.id.visited)).getText().toString();
                updateDetails();

                break;
            case android.R.id.home:
                super.onOptionsItemSelected(item);
                this.finish();

                Utility.startActivityTransition(EditProfileActivity.this,AppConfig.ACTIVITY_CLOSING);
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
        int year=Calendar.getInstance().get(Calendar.YEAR);
        List<String> yearList=new ArrayList<String>();

        for(int i=year;i>year-100;i--)
            yearList.add(String.valueOf(i));

        return yearList;
    }

    private List<String> getNationsSpinnerData() {
        List<String> list=new ArrayList<>();
        String[] countries=getResources().getStringArray(R.array.Country);

        for(int i=0;i<countries.length;i++)
            list.add(countries[i]);

        return list;
    }


}
