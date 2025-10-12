package brickteamdevelopment.chatntravel.helper;

import android.content.Context;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;

import brickteamdevelopment.chatntravel.R;

public class ToastManager {

    public static void handleToast(Context context,String message){
        Toast.makeText(context,
                        message,
                        Toast.LENGTH_SHORT
                        ).show();
    }

    public static void handleVolleyToast(Context context,VolleyError error){

        if (error instanceof TimeoutError || error instanceof NoConnectionError) {
            Toast.makeText(context, R.string.internet_error,
                    Toast.LENGTH_LONG).show();
        } else if (error instanceof ServerError) {
            //TODO
        } else if (error instanceof NetworkError) {
            Toast.makeText(context, R.string.internet_error,
                    Toast.LENGTH_LONG).show();
        } else if (error instanceof ParseError) {
            //TODO
        }
    }
}
