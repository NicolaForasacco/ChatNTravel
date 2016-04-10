package brickteamdevelopment.chatntravel.model;

public class ChatItem {

    private int idRecipient;
    private String lastMessage;
    private String lastSendedAt;
    private String thumbnail;
    private String recipientName;

    //region Accessor methods

    //region Getters

    public int getIdRecipient() {
        return idRecipient;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getLastSendedAt() {
        return lastSendedAt;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public String getRecipientName() {
        return recipientName;
    }
    //endregion

    //region Setters

    public void setIdRecipient(int idRecipient) {
        this.idRecipient = idRecipient;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public void setLastSendedAt(String lastSendedAt) {
        this.lastSendedAt = lastSendedAt;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    //endregion

    //endregion

    //region Property check

    /*
    * Metodi che controllano la validità delle property
    *
    * */

    public Boolean thumbnailIsNotNull(){ return isStringValid(thumbnail); }

    //endregion

    private Boolean isStringValid(String string){

        if(string != null && string.compareTo("") != 0 && string.compareTo("null") != 0)
            return true;
        else
            return false;
    }
}
