package brickteamdevelopment.chatntravel.helper;

public class AppConfig {
    public static String URL_SIGNUP     =   "http://brick86.altervista.org/signup.php";
    public static String URL_DETAILS    =   "http://brick86.altervista.org/details.php";
    public static String URL_SEARCH     =   "http://brick86.altervista.org/search.php";
    public static String URL_SEND       =   "http://brick86.altervista.org/send.php";
    public static String URL_LOGIN      =   "http://brick86.altervista.org/login.php";
 
    public static String ProjId = "64433771869";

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
