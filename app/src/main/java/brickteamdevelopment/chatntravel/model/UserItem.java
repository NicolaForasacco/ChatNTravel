package brickteamdevelopment.chatntravel.model;

public class UserItem {

    public int idUser;
    public String name;
    public String country;
    public String description;
    public String job;
    public int birthYear;
    public String visited;
    public String image;
    public String thumbnail;
    public String email;
    public int idDetails;


    public UserItem(int idUser,int idDetails,String name,String country,String description,String job,String visited,String image,String thumbnail,int birthYear) {

        this.idUser = idUser;
        this.name=name;
        this.country=country;
        this.description=description;
        this.job=job;
        this.visited=visited;
        this.birthYear=birthYear;
        this.image=image;
        this.thumbnail=thumbnail;
        this.idDetails=idDetails;
    }

    public UserItem(int uid,String name,String country,int birthYear){
        this.idUser = uid;
        this.name=name;
        this.country=country;
        this.birthYear=birthYear;
    }
    public UserItem(){}
}
