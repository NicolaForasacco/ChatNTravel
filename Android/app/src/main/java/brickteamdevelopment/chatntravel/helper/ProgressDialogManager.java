package brickteamdevelopment.chatntravel.helper;

import android.app.ProgressDialog;
import android.content.Context;

public class ProgressDialogManager {

    private static ProgressDialog pDialog;

    public ProgressDialogManager(Context context){
        pDialog = new ProgressDialog(context);
    }

    public void setMessage(String message){
        pDialog.setMessage(message);
    }

    public void show() {
        if (!pDialog.isShowing())
            pDialog.show();
    }

    public void hide() {
        if (pDialog.isShowing())
            pDialog.dismiss();
    }
}
