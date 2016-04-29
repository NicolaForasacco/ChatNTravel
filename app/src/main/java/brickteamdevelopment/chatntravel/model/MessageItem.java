package brickteamdevelopment.chatntravel.model;

import java.util.Date;


public class MessageItem {

    private Boolean     sended;
    private String      text,
                        sendedAt;

    private int         idMessage,
                        idSender,
                        idChat;

    public MessageItem(int idMessage, String text, String sendedAt, int idSender, int idChat, Boolean sended){
        this.idMessage  =   idMessage;
        this.text       =   text;
        this.idSender   =   idSender;
        this.sended     =   sended;
        this.sendedAt   =   sendedAt;
        this.idChat     =   idChat;
    }

    //region Accessor methods

    //region Getters

    public int getIdMessage() {
        return idMessage;
    }

    public String getText() {
        return text;
    }

    public String getSendedAt() {
        return sendedAt;
    }

    public int getIdSender() {
        return idSender;
    }

    public int getIdChat() {
        return idChat;
    }

    public Boolean getSended() {
        return sended;
    }

    //endregion

    //region Setters

    public void setIdMessage(int idMessage) {
        this.idMessage = idMessage;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setSendedAt(String sendedAt) {
        this.sendedAt = sendedAt;
    }

    public void setIdSender(int idSender) {
        this.idSender = idSender;
    }

    public void setIdChat(int idChat) {
        this.idChat = idChat;
    }

    public void setSended(Boolean sended) {
        this.sended = sended;
    }

    //endregion

    //endregion

}
