package brickteamdevelopment.chatntravel.helper;

public class AppConfig {
    public static String URL_SIGNUP     =   "https://your-server.example.com/signup.php";
    public static String URL_DETAILS    =   "https://your-server.example.com/details.php";
    public static String URL_SEARCH     =   "https://your-server.example.com/search.php";
    public static String URL_SEND       =   "https://your-server.example.com/send.php";
    public static String URL_LOGIN      =   "https://your-server.example.com/login.php";
 
    public static String ProjId = "YOUR_GCM_PROJECT_ID";

    public static String SENT_TOKEN_TO_SERVER   =   "sent_token_to_server";
    public static String REGISTRATION_COMPLETE  =   "registration_complete";
    public static String NO_INTERNET_CONNECTION =   "No internet connection";

    public static String TAG                =   "tag";
    public static String SIGNUP_TAG         =   "signup";
    public static String DELETE_USER_TAG    =   "deleteUser";

    public static String LOGIN_TAG          =   "login";
    public static String SEARCH_TAG         =   "search";
    public static String GET_DETAILS_TAG    =   "getUserDetails";
    public static String UPDATE_DETAILS_TAG =   "updateDetails";
    public static String SEND_TAG           =   "send";
    public static String GET_IMAGE_TAG      =   "getUserImage";

    public static Boolean NEW_ACTIVITY_OPENING  =   true;
    public static Boolean ACTIVITY_CLOSING      =   false;
    public static String IS_NEW_CHAT            =   "isNewChat";
    public static String PROFILE_TYPE_TAG       =   "profileType";
    public static String IS_FIRST_EDIT_TAG         =   "isFirstEdit";

    public enum ProfileType{
        NEW_CONTACT,
        KNOWN_CONTACT,
        LOGGED_USER
    }
}
