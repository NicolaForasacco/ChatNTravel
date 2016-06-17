package brickteamdevelopment.chatntravel.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;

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
import brickteamdevelopment.chatntravel.helper.ProgressDialogManager;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.PreferencesManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;

public class SignUpActivity extends AppCompatActivity {

    ProgressDialogManager       dialog;
    private SQLiteHandler       db;
    private PreferencesManager  pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_layout);

        dialog  =   new ProgressDialogManager(SignUpActivity.this);
        db      =   new SQLiteHandler(getApplicationContext());
        pref =   new PreferencesManager(getApplicationContext());

        findViewById(R.id.login).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                finish();
            }
        });

        findViewById(R.id.signUp).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password         =   ((EditText)findViewById(R.id.pwd)).getText().toString();
                String repeatPassword   =   ((EditText)findViewById(R.id.r_pwd)).getText().toString();
                String email            =   ((EditText)findViewById(R.id.email)).getText().toString();

                if (password.compareTo(repeatPassword) == 0
                        && isValidEmail(email)) {
                    
                    // se le password immesse sono uguali e la mail ha un formato valido..
                    signUp(email, password);
                }else{
                    ToastManager.handleToast(getApplicationContext(),getString(R.string.invalid_mail_password));
                }
            }
        });

    }

    private final static boolean isValidEmail(CharSequence target) {
        return !TextUtils.isEmpty(target) && android.util.Patterns.EMAIL_ADDRESS.matcher(target).matches();
    }
    
    /*
     * Funzione che effettua la richiesta httppost per inscrivere l'utente
     */
    public void signUp(final String email,final String pwd){

        // come nome inizialmente viene messo la parte della mail che identifica il nome utente
        final String name = email.substring(0, email.indexOf("@"));

        dialog.setMessage("Signing up");
        dialog.show();

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_SIGNUP, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                dialog.hide();
                try {
                    JSONObject jObj =   new JSONObject(response);
                    boolean error   =   jObj.getBoolean("error");

                    if (!error) {
                        
                        JSONObject user =   jObj.getJSONObject("user");
                        int id          =   user.getInt(SQLiteHandler.KEY_USER_ID);
                        String email    =   user.getString(SQLiteHandler.KEY_EMAIL);
                        
                        //viene impostato nelle sharedpreferences l'id dell'utente
                        pref.setLogin(id, true);
                        
                        //viene aggiunto l'utente al db
                        db.addUser(id,
                                    name,
                                    email);

                        Intent intent = new Intent(SignUpActivity.this, EditProfileActivity.class);
                        // si indica che è il primo edit del profilo
                        intent.putExtra(AppConfig.IS_FIRST_EDIT_TAG,true);

                        startActivityForResult(intent,1);

                    } else {
                        ToastManager.handleToast(getApplicationContext(),"Email already exists");
                    }
                } catch (JSONException e) {}
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                ToastManager.handleVolleyToast(getApplicationContext(), error);
                dialog.hide();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<String, String>();

                params.put(AppConfig.TAG,           AppConfig.SIGNUP_TAG);
                params.put(SQLiteHandler.KEY_EMAIL, email);
                params.put("pwd",                   pwd);
                params.put(SQLiteHandler.KEY_NAME,  name);
                return params;
            }
        };
        AppController.getInstance().addToRequestQueue(strReq,
                                                        AppConfig.SIGNUP_TAG,
                                                        getApplicationContext());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if(requestCode == 1){
            if(resultCode == Activity.RESULT_OK){

                // se l'utente ha finito di modificare il suo profilo viene chiusa questa activity e fatta partire quella principale
                startActivity(new Intent(SignUpActivity.this,MainActivity.class));
                finish();
            }
        }
    }
}
