package brickteamdevelopment.chatntravel.model;

import java.util.Date;


public class MessageItem {

    public int idMessage;
    public String text;
    public String sendedAt;
    public int idSender;
    public int idChat;
    public Boolean sended;

    public MessageItem(int idMessage,String text,String sendedAt,int idSender,int idChat,Boolean sended){
        this.idMessage=idMessage;
        this.text=text;
        this.idSender=idSender;
        this.sended=sended;
        this.sendedAt=sendedAt;
        this.idChat=idChat;
    }
}
