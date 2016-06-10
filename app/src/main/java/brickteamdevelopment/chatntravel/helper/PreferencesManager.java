package brickteamdevelopment.chatntravel.helper;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {

    private static String TAG = PreferencesManager.class.getSimpleName();

    SharedPreferences           pref;
    SharedPreferences.Editor    editor;
    Context                     _context;

    int PRIVATE_MODE = 0;

    private static final String PREF_NAME          = "ChatNTravelLogin";
    private static final String KEY_USER_ID        = "uid";
    private static final String KEY_IS_LOGGEDIN    = "isLoggedIn";

    public PreferencesManager(Context context) {
        this._context    = context;
        pref             = _context.getSharedPreferences(PREF_NAME, PRIVATE_MODE);
        editor           = pref.edit();
    }

    public void setLogin(int uid,boolean isLoggedIn) {

        editor.putBoolean(KEY_IS_LOGGEDIN, isLoggedIn);
        editor.putInt(KEY_USER_ID, uid);
        editor.commit();
        return;
    }

    public void logout() {

        editor.putBoolean(KEY_IS_LOGGEDIN, false);
        editor.putInt(KEY_USER_ID, -1);
        editor.commit();
        return;
    }

    public void setNotification(int idChat,int notificationNum){
        editor.putInt(String.valueOf(idChat), notificationNum);
        editor.commit();

    }

    public void addNotification(int idChat){
        int n = getNotificationNumber(idChat);
        if(n == 0)
            setNotification(idChat, 1);
        else 
            setNotification(idChat, n + 1);
        
    }

    public void removeNotification(int idChat){
        editor.remove(String.valueOf(idChat));
        editor.commit();
    }

    public int getNotificationNumber(int idChat){
        return pref.getInt(String.valueOf(idChat), 0);
    }

    public boolean isLoggedIn(){
        return pref.getBoolean(KEY_IS_LOGGEDIN, false);
    }

    public int loggedUser(){
        return pref.getInt(KEY_USER_ID, -1);
    }
}
