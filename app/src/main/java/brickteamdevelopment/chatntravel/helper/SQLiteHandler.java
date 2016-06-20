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

    private static final String USERS_TABLE           = "users";
    private static final String MESSAGES_TABLE        = "messages";
    private static final String CHAT_TABLE            = "chats";

    public  static final String KEY_USER_ID           = "idUser";
    public  static final String KEY_NAME              = "name";
    public  static final String KEY_EMAIL             = "email";

    public  static final String KEY_IMAGE             = "image";
    public  static final String KEY_THUMBNAIL         = "thumbnail";

    public  static final String KEY_DESCRIPTION       = "description";
    public  static final String KEY_JOB               = "job";
    public  static final String KEY_BYEAR             = "byear";
    public  static final String KEY_VISITED           = "visited";
    public  static final String KEY_COUNTRY           = "country";

    public  static final String KEY_MESSAGE_ID        = "mid";
    public  static final String KEY_MESSAGE_TEXT      = "text";
    public  static final String KEY_SENDED_AT         = "sendedAt";
    public  static final String KEY_SENDER            = "idSender";

    private static final String KEY_CHAT_ID           = "idChat";
    public  static final String KEY_RECIPIENT         = "idRecipient";
    private static final String KEY_LAST_MESSAGE      = "lastMessage";
    private static final String KEY_LAST_MESSAGE_DATE = "lastSendedAt";
    private static final String KEY_IS_SENDED         = "isSended";

    public SQLiteHandler(Context context) {
        super(context, 
                DATABASE_NAME, 
                null, 
                DATABASE_VERSION);
    }

    //region constructors

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_USERS_TABLE = "CREATE TABLE " + USERS_TABLE + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY,"
                + KEY_NAME + " TEXT,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_IMAGE + " BLOB ,"
                + KEY_THUMBNAIL + " BLOB ,"
                + KEY_DESCRIPTION + " TEXT,"
                + KEY_JOB + " TEXT,"
                + KEY_BYEAR + " INTEGER,"
                + KEY_VISITED + " TEXT,"
                + KEY_COUNTRY+" TEXT "+ ")";
        db.execSQL(CREATE_USERS_TABLE);
 
        String CREATE_MESSAGE_TABLE = "CREATE TABLE " + MESSAGES_TABLE+"("
                +KEY_MESSAGE_ID + " INTEGER PRIMARY KEY, "
                +KEY_MESSAGE_TEXT + " TEXT ,"
                +KEY_CHAT_ID + " INTEGER ,"
                +KEY_SENDER + " INTEGER,"
                +KEY_SENDED_AT + " TEXT ,"
                +KEY_IS_SENDED + " INTEGER DEFAULT 0,"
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

        db.execSQL("DROP TABLE IF EXISTS " + USERS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + MESSAGES_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + CHAT_TABLE);

        onCreate(db);
    }

    public void removeAllData(){
        SQLiteDatabase db   =   getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + USERS_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + MESSAGES_TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + CHAT_TABLE);

        onCreate(db);
    }

    //endregion

    public boolean isUserExists(int idUser){
        Boolean exist       =   false;
        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                                    + USERS_TABLE
                                    + " WHERE "
                                    + KEY_USER_ID + "=?";

        Cursor cursor       =   db.rawQuery(query,
                                            new String[]{
                                                    String.valueOf(idUser)
                                            });
        cursor.moveToFirst();

        if(cursor.getCount() > 0)
            exist = true;

        db.close();
        return exist;
    }

    public boolean isChatExists(int idChat){
        Boolean exist       =   false;
        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                                    + CHAT_TABLE
                                    + " WHERE "
                                    + KEY_RECIPIENT + "=?";

        Cursor cursor       =   db.rawQuery(query,
                                            new String[]{
                                                    String.valueOf(idChat)
                                            });
        cursor.moveToFirst();

        if(cursor.getCount() > 0)
            exist = true;

        db.close();
        return exist;
    }

    /*
     * Metodo per aggiungere un utente al db e le sue informazione di base
     */
    public void addUser(int idUsers, String name, String email) {

        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                                    + USERS_TABLE
                                    + " WHERE "
                                    + KEY_EMAIL + "=?";

        Cursor cursor       =   db.rawQuery(query,
                                            new String[]{
                                                    String.valueOf(email)
                                            });

        if(cursor.getCount() <= 0) {

            // se non ci sono utenti con la stessa mail
            ContentValues values = new ContentValues();
            
            values.put(KEY_USER_ID,     idUsers);
            values.put(KEY_EMAIL,       email);
            values.put(KEY_NAME,        name);

            db.insert(USERS_TABLE,
                        null,
                        values);
        }
        db.close();
    }

    public void updateDetails(UserItem user){
        SQLiteDatabase db       =   getWritableDatabase();
        ContentValues values    =   new ContentValues();
        String query            =   "SELECT * FROM "
                                        + USERS_TABLE
                                        + " WHERE "
                                        + KEY_USER_ID + "=?";
                        
        Cursor cursor           =   db.rawQuery(query,
                                                new String[]{
                                                        Integer.toString(user.getIdUser())
                                                });
                                    
        cursor.moveToFirst();

        if(cursor.getCount() > 0) {

            // solo se è già presente un utente nel db si aggiornano i relativi dettagli
            values.put(KEY_NAME, user.getName());
            values.put(KEY_DESCRIPTION, user.getDescription());
            values.put(KEY_JOB,         user.getJob());
            values.put(KEY_VISITED,     user.getVisited());
            values.put(KEY_IMAGE,       user.getImage());
            values.put(KEY_THUMBNAIL,   user.getThumbnail());
            values.put(KEY_BYEAR,       user.getBirthYear());
            values.put(KEY_COUNTRY,     user.getCountry());

            db.update(USERS_TABLE,
                        values,
                        KEY_USER_ID + "=?",
                        new String[]{
                                Integer.toString(user.getIdUser())
                        });
        }
        db.close();
    }

    public void updateUserImage(int idUser,String image){
        SQLiteDatabase db       =   getWritableDatabase();
        ContentValues values    =   new ContentValues();
        String query            =   "SELECT * FROM "
                                        + USERS_TABLE
                                        + " WHERE "
                                        + KEY_USER_ID + "=?";
                        
        Cursor cursor           =   db.rawQuery(query,
                                                new String[]{
                                                        Integer.toString(idUser)
                                                });
        cursor.moveToFirst();

        if(cursor.getCount() > 0) {

            // Solo se è già presente un utente nel db si aggiornano la relativa imamgine
            values.put(KEY_IMAGE, image);
                        
            db.update(USERS_TABLE,
                        values, 
                        KEY_USER_ID + "=?",
                        new String[]{
                            Integer.toString(idUser)
                        });

        }
        db.close();
    }

    public UserItem getUserDetails(int idUser){

        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                                    + USERS_TABLE
                                    + " WHERE "
                                    + KEY_USER_ID + "=?";
                        
        Cursor cursor       =   db.rawQuery(query,
                                            new String[]{
                                                    Integer.toString(idUser)
                                            });

        cursor.moveToFirst();
        if(cursor.getCount() > 0) {

            UserItem user = new UserItem();
            user.setName(cursor.getString(cursor.getColumnIndex(        KEY_NAME)));
            user.setIdUser(idUser);
            user.setBirthYear(cursor.getInt(cursor.getColumnIndex(      KEY_BYEAR)));
            user.setVisited(cursor.getString(cursor.getColumnIndex(     KEY_VISITED)));
            user.setCountry(cursor.getString(cursor.getColumnIndex(     KEY_COUNTRY)));
            user.setDescription(cursor.getString(cursor.getColumnIndex( KEY_DESCRIPTION)));
            user.setJob(cursor.getString(cursor.getColumnIndex(         KEY_JOB)));
            user.setCountry(cursor.getString(cursor.getColumnIndex(     KEY_COUNTRY)));
            user.setImage(cursor.getString(cursor.getColumnIndex(       KEY_IMAGE)));
            user.setThumbnail(cursor.getString(cursor.getColumnIndex(   KEY_THUMBNAIL)));

            return user;
        }
        db.close();
        return null;
    }

    public void createChat(int idRecipient,String lastMessage){
        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                                    + CHAT_TABLE
                                    + " WHERE "
                                    + KEY_RECIPIENT + "=?";
                        
        Cursor cursor       =   db.rawQuery(query,
                                            new String[]{
                                                    String.valueOf(idRecipient)
                                            });
        cursor.moveToFirst();

        if(cursor.getCount() <= 0){

            ContentValues values = new ContentValues();
            values.put(KEY_RECIPIENT,       idRecipient);
            values.put(KEY_LAST_MESSAGE,    lastMessage);
            
            db.insert(CHAT_TABLE, 
                        null, 
                        values);
        }

        db.close();
    }

    /*
     * Metodo che permette di aggiornare la chat con ultimo messaggio e la relativa data di ricezione/invio
     */
    public void updateChat(int idChat, String lastMessage, String date){
        SQLiteDatabase db       = getWritableDatabase();
        ContentValues values    = new ContentValues();

        values.put(KEY_LAST_MESSAGE,        lastMessage);
        values.put(KEY_LAST_MESSAGE_DATE,   date);
        
        db.update(CHAT_TABLE,
                    values,
                    KEY_RECIPIENT + "=?", 
                    new String[]{
                        Integer.toString(idChat)
                    });
                
        db.close();
    }

    /*
     * Metodo che si occupa di:
     * creare un utente e una chat per il destinatario se non presente
     * inserire il messaggio nel DB
    */
    public int insertMessage(int idSender, UserItem recipient, String message, String date,Boolean sended){

        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                                    + USERS_TABLE
                                    + " WHERE "
                                    + KEY_USER_ID + "=?";
                        
        Cursor cursor       =   db.rawQuery(query,
                                            new String[]{
                                                    String.valueOf(recipient.getIdUser())
                                            });
        cursor.moveToFirst();

        if(cursor.getCount() <= 0) {

            // se non è presente l'utente nel db
            addUser(recipient.getIdUser(),
                    recipient.getName(), 
                    recipient.getEmail());
                    
            updateDetails(recipient);

            // si crea una chat il cui destinatario è l'utente in questione
            createChat(recipient.getIdUser(), message);
        }

        int lastMessageId = insertMessage(idSender,
                                            recipient.getIdUser(),
                                            message, 
                                            date,
                                            sended);
        updateChat(recipient.getIdUser(),
                    message, 
                    date);
        db.close();
        return lastMessageId;
    }

    /*
     * Metodo che inserisce nel db il messaggio passato come parametro
     */
    public int insertMessage(int idSender, int chatId, String message, String date,Boolean sended){

        SQLiteDatabase db       =   getWritableDatabase();
        ContentValues values    =   new ContentValues();

        values.put(KEY_CHAT_ID,         chatId);
        values.put(KEY_MESSAGE_TEXT,    message);
        values.put(KEY_SENDED_AT,       date);
        values.put(KEY_SENDER,          idSender);
        values.put(KEY_IS_SENDED,       (sended) ? 1 : 0);

        db.insert(MESSAGES_TABLE, 
                    null,
                    values);

        String query        =  "SELECT last_insert_rowid()";
        Cursor cursor       =  db.rawQuery(query, null);
        cursor.moveToFirst();
        int lastMessageId   =   cursor.getInt(0);
        
        updateChat(chatId,
                    message,
                    date);
        db.close();
        return lastMessageId;
    }
    
    public List<MessageItem> getChatMessages(int idChat){    
        List<MessageItem> messageList   =   new ArrayList<MessageItem>();
        SQLiteDatabase db               =   getWritableDatabase();
        Cursor cursor                   =   db.query(MESSAGES_TABLE,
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
                            cursor.getInt(cursor.getColumnIndex(KEY_MESSAGE_ID)),
                            cursor.getString(cursor.getColumnIndex(KEY_MESSAGE_TEXT)),
                            cursor.getString(cursor.getColumnIndex(KEY_SENDED_AT)),
                            cursor.getInt(cursor.getColumnIndex(KEY_SENDER)),
                            idChat,
                            cursor.getInt(cursor.getColumnIndex(KEY_IS_SENDED))==1));
        }

        db.close();
        return messageList;
    }

    public List<MessageItem> getUnsendedMessages(){

        List<MessageItem> messageList   =   new ArrayList<MessageItem>();
        SQLiteDatabase db   =   getWritableDatabase();
        String query        =   "SELECT * FROM "
                + MESSAGES_TABLE
                + " WHERE "
                + KEY_IS_SENDED + "=?";

        Cursor cursor       =   db.rawQuery(query,
                new String[]{
                        String.valueOf(0)
                });
        cursor.moveToFirst();

        while (cursor.moveToNext()) {
            //Per ogni messaggio presente si aggiunge un nuovo oggetto MessageItem alla lista
            messageList.add(new MessageItem(
                    cursor.getInt(cursor.getColumnIndex(KEY_MESSAGE_ID)),
                    cursor.getString(cursor.getColumnIndex(KEY_MESSAGE_TEXT)),
                    cursor.getString(cursor.getColumnIndex(KEY_SENDED_AT)),
                    cursor.getInt(cursor.getColumnIndex(KEY_SENDER)),
                    cursor.getInt(cursor.getColumnIndex(KEY_CHAT_ID)),
                    cursor.getInt(cursor.getColumnIndex(KEY_IS_SENDED))==1));
        }

        db.close();
        return messageList;
    }

    public void setMessageSended(int idMessage){

        SQLiteDatabase db       = getWritableDatabase();
        ContentValues values    = new ContentValues();

        values.put(KEY_IS_SENDED,1);

        db.update(MESSAGES_TABLE,
                values,
                KEY_MESSAGE_ID + "=?",
                new String[]{
                        Integer.toString(idMessage)
                });

        db.close();
    }

    public ChatItem getChat(int idRecipient){

        ChatItem chat        =  new ChatItem();
        SQLiteDatabase db    =  getWritableDatabase();
        Cursor cursor        =  db.query(CHAT_TABLE,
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
            UserItem recipient  =   getUserDetails(idRecipient);
            chat                =   new ChatItem(idRecipient,
                                                    cursor.getString(cursor.getColumnIndex( KEY_LAST_MESSAGE)),
                                                    cursor.getString(cursor.getColumnIndex( KEY_LAST_MESSAGE_DATE)),
                                                    recipient.getThumbnail(),
                                                    recipient.getName());
        }

        db.close();
        return chat;
    }

    public List<ChatItem> getChatList(){
        List<ChatItem> chatList =   new ArrayList<ChatItem>();
        SQLiteDatabase db       =   getWritableDatabase();
        Cursor cursor           =   db.query(CHAT_TABLE,
                                                null,
                                                null,
                                                null,
                                                null,
                                                null,
                                                null);

        while (cursor.moveToNext())
            chatList.add(this.getChat(cursor.getInt(cursor.getColumnIndex( KEY_RECIPIENT))));
        
        db.close();

        return chatList;
    }

    /*
     * Metodo che elimina una chat dal db e tutti i messaggi in essa inviati
     */
    public void deleteChat(int chatId){
        SQLiteDatabase db=getReadableDatabase();

        db.delete(MESSAGES_TABLE, KEY_CHAT_ID + "=?",new String[]{Integer.toString(chatId)});
        db.delete(CHAT_TABLE, KEY_RECIPIENT + "=?",new String[]{Integer.toString(chatId)});
        db.delete(USERS_TABLE, KEY_USER_ID + "=?",new String[]{Integer.toString(chatId)});
    }
}