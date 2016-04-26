package brickteamdevelopment.chatntravel.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.android.volley.toolbox.StringRequest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import brickteamdevelopment.chatntravel.model.ChatItem;
import brickteamdevelopment.chatntravel.model.MessageItem;
import brickteamdevelopment.chatntravel.model.UserItem;

public class SQLiteHandler extends SQLiteOpenHelper {


    private static final String TAG = SQLiteHandler.class.getSimpleName();

    private static final int DATABASE_VERSION = 1;

    private static final String DATABASE_NAME = "ChatNTravelDB";

    //region Key_and_tables

    private static final String USERS_TABLE = "users";
    public static final String DETAILS_TABLE="details";
    private static final String MESSAGES_TABLE = "messages";
    private static final String CHAT_TABLE = "chats";

    public static final String KEY_USER_ID = "idUser";
    public static final String KEY_NAME = "name";
    public static final String KEY_EMAIL = "email";

    public static final String KEY_ID_DETAILS = "idDetails";
    public static final String KEY_IMAGE = "image";
    public static final String KEY_THUMBNAIL = "thumbnail";

    public static final String KEY_DESCRIPTION = "description";
    public static final String KEY_JOB = "job";
    public static final String KEY_BYEAR = "byear";
    public static final String KEY_VISITED = "visited";
    public static final String KEY_COUNTRY = "country";

    private static final String KEY_MESSAGE_ID = "mid";
    public static final String KEY_MESSAGE_TEXT = "text";
    public static final String KEY_SENDED_AT = "sendedAt";
    public static final String KEY_SENDER = "idSender";

    private static final String KEY_CHAT_ID = "idChat";
    public static final String KEY_RECIPIENT = "idRecipient";
    private static final String KEY_LAST_MESSAGE = "lastMessage";
    private static final String KEY_LAST_MESSAGE_DATE = "lastSendedAt";


    //endregion

    public SQLiteHandler(Context context) {
        super(context, 
                DATABASE_NAME, 
                null, 
                DATABASE_VERSION);
    }

    //region constructors

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_DETAILS_TABLE = "CREATE TABLE "+DETAILS_TABLE+"("
                + KEY_ID_DETAILS + " INTEGER PRIMARY KEY,"
                + KEY_IMAGE + " BLOB ,"
                + KEY_THUMBNAIL + " BLOB ,"
                + KEY_DESCRIPTION + " TEXT,"
                + KEY_JOB + " TEXT,"
                + KEY_BYEAR + " INTEGER,"
                + KEY_VISITED + " TEXT,"
                + KEY_COUNTRY+" TEXT "+")";
        db.execSQL(CREATE_DETAILS_TABLE);

        String CREATE_USERS_TABLE = "CREATE TABLE " + USERS_TABLE + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY,"
                + KEY_NAME + " TEXT,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_ID_DETAILS + " INTEGER,"
                +" FOREIGN KEY "+"("+KEY_ID_DETAILS+")"+" REFERENCES "+DETAILS_TABLE+"("+KEY_ID_DETAILS+")"+ ")";
        db.execSQL(CREATE_USERS_TABLE);
 
        String CREATE_MESSAGE_TABLE = "CREATE TABLE "+MESSAGES_TABLE+"("
                +KEY_MESSAGE_ID+" INTEGER PRIMARY KEY, "
                +KEY_MESSAGE_TEXT+" TEXT ,"
                +KEY_CHAT_ID+" INTEGER ,"
                +KEY_SENDER+" INTEGER,"
                +KEY_SENDED_AT+" TEXT ,"
                +" FOREIGN KEY "+"("+KEY_CHAT_ID+")"+" REFERENCES "+CHAT_TABLE+"("+KEY_RECIPIENT+")"+ ")";
        db.execSQL(CREATE_MESSAGE_TABLE);

        String CREATE_CHAT_TABLE = "CREATE TABLE "+CHAT_TABLE+"("
                +KEY_RECIPIENT+" INTEGER PRIMARY KEY,"
                +KEY_LAST_MESSAGE_DATE+" TEXT ,"
                +KEY_LAST_MESSAGE+" TEXT,"
                +" FOREIGN KEY "+"("+KEY_RECIPIENT+")"+" REFERENCES "+USERS_TABLE+"("+KEY_USER_ID+")"+ ")";
        db.execSQL(CREATE_CHAT_TABLE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    /*
        db.execSQL("DROP TABLE IF EXISTS " + USERS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + GROUPS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + USERS_GROUPS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + MESSAGES_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + MESSAGES_GROUPS_TABLE);*/
        onCreate(db);
    }

    //endregion

    public boolean isUserExists(int idUser){
        SQLiteDatabase db = getWritableDatabase();
        
        String query = "SELECT * FROM " 
                        + USERS_TABLE 
                        + " WHERE " 
                        + KEY_USER_ID + "=?";
                        
        Cursor cursor = db.rawQuery(query,
                                    new String[]{
                                        String.valueOf(idUser)
                                        });
        
        cursor.moveToFirst();

        if(cursor.getCount() <= 0) {
            db.close();
            return false;
        }else {
            db.close();
            return true;
        }
    }

    public boolean isChatExists(int idChat){
        SQLiteDatabase db = getWritableDatabase();
        
        String query = "SELECT * FROM " 
                        + CHAT_TABLE 
                        + " WHERE " 
                        + KEY_RECIPIENT + "=?";
                        
        Cursor cursor = db.rawQuery(query,
                                    new String[]{
                                        String.valueOf(idChat)
                                        });
        cursor.moveToFirst();

        if(cursor.getCount() <= 0) {
            db.close();
            return false;
        }else {
            db.close();
            return true;
        }
    }


    public void addUser(int idUsers, String name, String email) {

        SQLiteDatabase db = getWritableDatabase();
        
        String query = "SELECT * FROM " 
                        + USERS_TABLE 
                        + " WHERE " 
                        + KEY_EMAIL + "=?";
                        
        Cursor cursor = db.rawQuery(query,
                                    new String[]{
                                        String.valueOf(email)});

        if(cursor.getCount() <= 0) {

            ContentValues values = new ContentValues();
            
            values.put(KEY_USER_ID,
                        idUsers);
            values.put(KEY_EMAIL,
                        email);
            values.put(KEY_NAME,
                        name);
                    
            values.put(KEY_ID_DETAILS,
                        -1);

            long id = db.insert(USERS_TABLE, 
                                null, 
                                values);
        }
        db.close();
    }

    public void updateDetails(UserItem user){
        SQLiteDatabase db = getWritableDatabase();
        
        ContentValues values = new ContentValues();


        String query = "SELECT * FROM "
                        + USERS_TABLE 
                        + " WHERE " 
                        + KEY_USER_ID + "=?";
                        
        Cursor cursor = db.rawQuery(query, 
                                    new String[]{
                                        Integer.toString(user.getIdUser())
                                        });
                                    
        cursor.moveToFirst();

        if(cursor.getCount() > 0) {    // Solo se è già presente un utente nel db si aggiornano i relativi dettagli

            values.put(KEY_NAME,
                        user.getName());
            
            db.update(USERS_TABLE,
                        values, 
                        KEY_USER_ID + "=?", 
                        new String[]{
                            Integer.toString(user.getIdUser())});

            cursor.moveToFirst();
            int idDet = cursor.getInt(cursor.getColumnIndex(
                                                            KEY_ID_DETAILS
                                                            ));
                                                            
            if(idDet == -1){ // Se non è presente il record dettagli relativo all'utente in questione se ne inserisce uno

                values = new ContentValues();
                
                values.put(KEY_ID_DETAILS,
                            user.getIdDetails());
                values.put(KEY_DESCRIPTION,
                            user.getDescription());
                values.put(KEY_JOB,
                            user.getJob());
                values.put(KEY_VISITED,
                            user.getVisited());
                values.put(KEY_IMAGE,
                            user.getImage());
                values.put(KEY_THUMBNAIL,
                            user.getThumbnail());
                values.put(KEY_BYEAR,
                            user.getBirthYear());
                values.put(KEY_COUNTRY,
                            user.getCountry());

                db.insert(DETAILS_TABLE, 
                            null,
                            values);

                values = new ContentValues();
                values.put(KEY_ID_DETAILS,
                            user.getIdDetails());
                
                db.update(USERS_TABLE,
                            values, 
                            KEY_USER_ID + "=?", 
                            new String[]{
                                Integer.toString(user.getIdUser())
                                });
                
            }else {   //E' già presente un record dettagli per l'utente in questione

                values = new ContentValues();
                
                values.put(KEY_DESCRIPTION,
                            user.getDescription());
                values.put(KEY_JOB,
                            user.getJob());
                values.put(KEY_VISITED,
                            user.getVisited());
                values.put(KEY_IMAGE,
                            user.getImage());
                values.put(KEY_THUMBNAIL,
                            user.getThumbnail());
                values.put(KEY_BYEAR,
                            user.getBirthYear());
                values.put(KEY_COUNTRY, 
                            user.getCountry());
                
                db.update(DETAILS_TABLE,
                            values, 
                            KEY_ID_DETAILS + "=?", 
                            new String[]{
                                Integer.toString(user.getIdDetails())
                                });

                values = new ContentValues();
                values.put(KEY_ID_DETAILS, 
                            user.getIdDetails());
                
                db.update(USERS_TABLE,
                            values, 
                            KEY_USER_ID + "=?", 
                            new String[]{
                                Integer.toString(user.getIdUser())
                                });
            }
        }
        db.close();
    }

    public void updateUserImage(int idUser,String image){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values;


        String query = "SELECT * FROM " 
                        + USERS_TABLE 
                        + " WHERE " 
                        + KEY_USER_ID + "=?";
                        
        Cursor cursor = db.rawQuery(query,
                                    new String[]{
                                        Integer.toString(idUser)
                                        });
        cursor.moveToFirst();

        if(cursor.getCount() > 0) {    // Solo se è già presente un utente nel db si aggiornano i relativi dettagli

            int idDet = cursor.getInt(cursor.getColumnIndex(KEY_ID_DETAILS));

            values = new ContentValues();
            values.put(KEY_IMAGE,
                        image);
                        
            db.update(DETAILS_TABLE, 
                        values, 
                        KEY_ID_DETAILS + "=?", 
                        new String[]{
                            Integer.toString(idDet)
                            });

        }
        db.close();
    }

    public UserItem getUserDetails(int idUser){

        SQLiteDatabase db = getWritableDatabase();
        String query = "SELECT * FROM " 
                        + USERS_TABLE 
                        + " WHERE " 
                        + KEY_USER_ID + "=?";
                        
        Cursor cursor = db.rawQuery(query,
                                    new String[]{
                                        Integer.toString(idUser)
                                        });

        cursor.moveToFirst();
        if(cursor.getCount() > 0) {

            UserItem user = new UserItem();
            user.setName(cursor.getString(
                            cursor.getColumnIndex(
            KEY_NAME)));

            user.setIdUser(idUser);

            query = "SELECT * FROM " 
                    + DETAILS_TABLE 
                    + " WHERE " 
                    + KEY_ID_DETAILS + "=?";
                    
            cursor = db.rawQuery(query,
                                    new String[]{
                                        String.valueOf(cursor.getInt(
                                                        cursor.getColumnIndex(
                                                            KEY_ID_DETAILS)))
                                        });

            if (cursor.moveToFirst()) {

                user.setBirthYear( cursor.getInt( cursor.getColumnIndex( 
                                                                    KEY_BYEAR)));
                user.setVisited( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_VISITED)));
                user.setCountry( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_COUNTRY)));
                user.setDescription( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_DESCRIPTION)));
                user.setJob( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_JOB)));
                user.setCountry( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_COUNTRY)));
                user.setImage( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_IMAGE)));
                user.setThumbnail( cursor.getString( cursor.getColumnIndex( 
                                                                    KEY_THUMBNAIL))); 
            }
            return user;
        }
        db.close();

        return null;
    }

    public void createChat(int idRecipient,String lastMessage){
        SQLiteDatabase db = getWritableDatabase();
        
        String query = "SELECT * FROM " 
                        + CHAT_TABLE 
                        + " WHERE " 
                        + KEY_RECIPIENT + "=?";
                        
        Cursor cursor = db.rawQuery(query, 
                                    new String[]{
                                        String.valueOf(idRecipient)
                                        });
        cursor.moveToFirst();

        if(cursor.getCount() <= 0){

            ContentValues values = new ContentValues();
            values.put(KEY_RECIPIENT, 
                        idRecipient);
            values.put(KEY_LAST_MESSAGE, 
                        lastMessage);
            
            db.insert(CHAT_TABLE, 
                        null, 
                        values);
        }

        db.close();
    }
 
    public void updateChat(int idChat, String lastMessage, String date){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(KEY_LAST_MESSAGE, 
                    lastMessage);
        values.put(KEY_LAST_MESSAGE_DATE, 
                    date);
        
        db.update(CHAT_TABLE,
                    values,
                    KEY_RECIPIENT + "=?", 
                    new String[]{
                        Integer.toString(idChat)
                        });
                
        db.close();
    }

    public int insertMessage(int idSender, UserItem recipient, String message, String date){
        SQLiteDatabase db = getWritableDatabase();

        String query = "SELECT * FROM " 
                        + USERS_TABLE 
                        + " WHERE " 
                        + KEY_USER_ID + "=?";
                        
        Cursor cursor = db.rawQuery(query, 
                                        new String[]{
                                            String.valueOf(recipient.getIdUser())
                                            });
        cursor.moveToFirst();

        if(cursor.getCount() <= 0) {  //Se non è presente l'utente nel db
            addUser(recipient.getIdUser(), 
                    recipient.getName(), 
                    recipient.getEmail());
                    
            updateDetails(recipient);
            createChat(recipient.getIdUser(), 
                        message);  //Si crea una chat il cui destinatario è l'utente in questione
        }

        int lastMessageId = insertMessage(idSender, 
                                            recipient.getIdUser(), 
                                            message, 
                                            date);
                                        
        updateChat(recipient.getIdUser(), 
                    message, 
                    date);

        db.close();

        return lastMessageId;

    }

    public int insertMessage(int idSender, int chatId, String message, String date){

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_CHAT_ID, 
                    chatId);
        values.put(KEY_MESSAGE_TEXT, 
                    message);
        values.put(KEY_SENDED_AT, 
                    date);
        values.put(KEY_SENDER, 
                    idSender);

        db.insert(MESSAGES_TABLE, 
                    null,
                    values);

        String query = "SELECT last_insert_rowid()";
        Cursor cursor = db.rawQuery(query, 
                                    null);
        cursor.moveToFirst();
        int lastMessageId = cursor.getInt(0);
        
        updateChat(chatId,
                    message,
                    date);

        db.close();

        return lastMessageId;
    }
    
    public List<MessageItem> getChatMessages(int idChat){    
        List<MessageItem> messageList = new ArrayList<MessageItem>();

        SQLiteDatabase db = getWritableDatabase();
        String query = "SELECT * FROM " 
                        + MESSAGES_TABLE 
                        + " WHERE " 
                        + KEY_CHAT_ID + "=?";

        Cursor cursor = db.query(MESSAGES_TABLE,
                                    null, 
                                    KEY_CHAT_ID + "=?", 
                                    new String[]{
                                        Integer.toString(idChat)
                                        }, 
                                    null,
                                    null, 
                                    KEY_SENDED_AT + " ASC",
                                    null);


        while (cursor.moveToNext()) {
            //Per ogni messaggio presente si aggiunge un nuovo oggetto MessageItem alla lista
            messageList.add(new MessageItem(
                            cursor.getInt(cursor.getColumnIndex(
                                                            KEY_MESSAGE_ID)),
                            cursor.getString(cursor.getColumnIndex(
                                                            KEY_MESSAGE_TEXT)),
                            cursor.getString(cursor.getColumnIndex(
                                                            KEY_SENDED_AT)),
                            cursor.getInt(cursor.getColumnIndex(
                                                            KEY_SENDER)),
                            idChat,
                            true));
        }


        db.close();

        return messageList;

    }

    public ChatItem getChat(int idRecipient){

        ChatItem chat = new ChatItem();
        SQLiteDatabase db = getWritableDatabase();
        String query = "SELECT * FROM " 
                        + CHAT_TABLE 
                        + " WHERE " 
                        + KEY_RECIPIENT + "=?";
                        
        Cursor cursor = db.query(CHAT_TABLE,
                                    null, 
                                    KEY_RECIPIENT + "=?", 
                                    new String[]{
                                        Integer.toString(idRecipient)
                                        },
                                    null,
                                    null,
                                    KEY_LAST_MESSAGE_DATE + " ASC",
                                    null);

        if(cursor.moveToNext()) {
            chat.setIdRecipient(idRecipient);
            chat.setLastMessage(cursor.getString(cursor.getColumnIndex(
                                                                    KEY_LAST_MESSAGE)));
            
            UserItem recipient = getUserDetails(idRecipient);
            chat.setThumbnail( recipient.getThumbnail());
            chat.setRecipientName( recipient.getName());
            chat.setLastSendedAt(cursor.getString(cursor.getColumnIndex(
                                                                    KEY_LAST_MESSAGE_DATE)));
        }


        db.close();

        return chat;
    }

    public List<ChatItem> getChatList(){
        List<ChatItem> chatList = new ArrayList<ChatItem>();

        SQLiteDatabase db = getWritableDatabase();
        String query = "SELECT * FROM " + CHAT_TABLE;
        
        Cursor cursor = db.query(CHAT_TABLE,
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    null);

        while (cursor.moveToNext())
            chatList.add( getChat( cursor.getInt( cursor.getColumnIndex(
                                                                    KEY_RECIPIENT))));
        
        db.close();

        return chatList;
    }
}