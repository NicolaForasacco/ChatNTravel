package brickteamdevelopment.chatntravel.activity;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import brickteamdevelopment.chatntravel.helper.ProgressDialogManager;
import brickteamdevelopment.chatntravel.helper.SQLiteHandler;
import brickteamdevelopment.chatntravel.helper.SessionManager;
import brickteamdevelopment.chatntravel.helper.ToastManager;
import brickteamdevelopment.chatntravel.model.UserItem;

public class LoginActivity extends AppCompatActivity {

    private ProgressDialogManager   dialog;
    private SessionManager          session;
    private SQLiteHandler           db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_layout);

        findViewById(R.id.sign_up).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), SignUpActivity.class));
                finish();
            }
        });

        dialog  =   new ProgressDialogManager(LoginActivity.this);
        db      =   new SQLiteHandler(getApplicationContext());
        session =   new SessionManager(getApplicationContext());

        findViewById(R.id.sign_up).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                finish();
            }
        });

        findViewById(R.id.login).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password =   ((EditText)findViewById(R.id.pwd)).getText().toString();
                String email    =   ((EditText)findViewById(R.id.email)).getText().toString();
                login(email, password);
            }
        });
    }
    public void login(final String email,final String pwd){

        dialog.setMessage("Logging");
        dialog.show();

        StringRequest strReq = new StringRequest(Request.Method.POST,
                AppConfig.URL_LOGIN, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                dialog.hide();
                try {
                    JSONObject jObj =   new JSONObject(response);
                    boolean error   =   jObj.getBoolean("error");

                    if ( ! error) {

                        JSONObject user     =   jObj.getJSONObject("user");
                        JSONObject details  =   user.getJSONObject(SQLiteHandler.DETAILS_TABLE);
                        UserItem userItem   =   new UserItem(user.getInt(SQLiteHandler.KEY_USER_ID),
                                                                            details.getInt(SQLiteHandler.KEY_ID_DETAILS),
                                                                            user.getString(SQLiteHandler.KEY_NAME),
                                                                            details.getString(SQLiteHandler.KEY_COUNTRY),
                                                                            details.getString(SQLiteHandler.KEY_DESCRIPTION),
                                                                            details.getString(SQLiteHandler.KEY_JOB),
                                                                            details.getString(SQLiteHandler.KEY_VISITED),
                                                                            "",
                                                                            details.getString(SQLiteHandler.KEY_THUMBNAIL),
                                                                            (! details.isNull(SQLiteHandler.KEY_BYEAR)) ? details.getInt(SQLiteHandler.KEY_BYEAR): 0);
                        db.updateDetails(userItem);
                        session.setLogin(userItem.getIdUser(), true);

                        //viene aggiunto l'utente al db
                        db.addUser(userItem.getIdUser(),
                                    userItem.getName(),
                                    email);

                        db.updateDetails(userItem);

                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(getApplicationContext(),
                                        jObj.getString("error_msg"),
                                        Toast.LENGTH_LONG
                                        ).show();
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

                params.put(AppConfig.TAG,               AppConfig.LOGIN_TAG);
                params.put(SQLiteHandler.KEY_EMAIL,     email);
                params.put("pwd",                       pwd);
                return params;
            }
        };

        AppController.getInstance().addToRequestQueue(strReq,
                                                        AppConfig.LOGIN_TAG,
                                                        getApplicationContext());
    }
}

