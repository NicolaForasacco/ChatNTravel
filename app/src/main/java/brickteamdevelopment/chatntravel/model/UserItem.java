package brickteamdevelopment.chatntravel.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Calendar;

public class UserItem implements Parcelable {

    private int idUser;
    private String name;
    private String country;
    private String description;
    private String job;
    private int birthYear;
    private String visited;
    private String image;
    private String thumbnail;
    private String email;
    private int idDetails;

    protected UserItem(Parcel in) {
        idUser = in.readInt();
        name = in.readString();
        country = in.readString();
        description = in.readString();
        job = in.readString();
        birthYear = in.readInt();
        visited = in.readString();
        image = in.readString();
        thumbnail = in.readString();
        email = in.readString();
        idDetails = in.readInt();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(idUser);
        dest.writeString(name);
        dest.writeString(country);
        dest.writeString(description);
        dest.writeString(job);
        dest.writeInt(birthYear);
        dest.writeString(visited);
        dest.writeString(image);
        dest.writeString(thumbnail);
        dest.writeString(email);
        dest.writeInt(idDetails);
    }

    @SuppressWarnings("unused")
    public static final Parcelable.Creator<UserItem> CREATOR = new Parcelable.Creator<UserItem>() {
        @Override
        public UserItem createFromParcel(Parcel in) {
            return new UserItem(in);
        }

        @Override
        public UserItem[] newArray(int size) {
            return new UserItem[size];
        }
    };

    public UserItem(int idUser,int idDetails,String name,String country,String description,String job,String visited,String image,String thumbnail,int birthYear) {

        this.idUser         =   idUser;
        this.name           =   name;
        this.country        =   country;
        this.description    =   description;
        this.job            =   job;
        this.visited        =   visited;
        this.birthYear      =   birthYear;
        this.image          =   image;
        this.thumbnail      =   thumbnail;
        this.idDetails      =   idDetails;
    }

    public UserItem(int uid,String name,String country,String thumbnail){
        this.idUser     =   uid;
        this.name       =   name;
        this.country    =   country;
        this.thumbnail  =   thumbnail;
    }
    public UserItem(){}

    //region Accessor methods

    //region Getter

    public int getIdUser() { return idUser; }

    public String getName() { return name; }

    public String getCountry() { return country; }

    public String getDescription() { return description; }

    public String getJob() { return job; }

    public String getVisited() { return visited; }

    public String getImage() { return image; }

    public String getThumbnail() { return thumbnail; }

    public String getEmail() { return email; }

    public int getIdDetails() { return idDetails; }

    public int getBirthYear(){ return birthYear; }

    public int getYear(){
        return (birthYear != 0) ? Calendar.getInstance().get(Calendar.YEAR) - birthYear : 0;
    }


    //endregion

    //region Setters

    public void setIdUser(int idUser) { this.idUser = idUser; }

    public void setName(String name) { this.name = name; }

    public void setCountry(String country) { this.country = country; }

    public void setDescription(String description) { this.description = description; }

    public void setJob(String job) { this.job = job; }

    public void setBirthYear(int birthYear) { this.birthYear = birthYear; }

    public void setVisited(String visited) { this.visited = visited; }

    public void setImage(String image) { this.image = image; }

    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public void setEmail(String email) { this.email = email; }

    public void setIdDetails(int idDetails) { this.idDetails = idDetails; }

    //endregion

    //endregion

    //region Property check

    /*
    * Metodi che controllano la validità delle property
    *
    * */

    public Boolean nameIsNotNull(){ return isStringValid(name); }

    public Boolean countryIsNotNull(){ return isStringValid(country); }

    public Boolean jobIsNotNull(){ return isStringValid(job); }

    public Boolean descriptionIsNotNull(){ return isStringValid(description); }

    public Boolean visitedIsNotNull(){ return isStringValid(visited); }

    public Boolean thumbnailIsNotNull(){ return isStringValid(thumbnail); }

    public Boolean imageIsNotNull(){ return isStringValid(image); }

    public Boolean birthYearIsValid(){
        return birthYear > 0;
    }

    //endregion

    private Boolean isStringValid(String string){

        if(string != null &&
                string.compareTo("") != 0 &&
                string.compareTo("null") != 0)

            return true;
        else
            return false;
    }

}
