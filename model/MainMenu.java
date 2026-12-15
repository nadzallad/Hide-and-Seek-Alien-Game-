
package model;
/*=============================================================
   + Filename : MainMenu.java
   + Programer : Nadzalla Diva Asmara Sutedja
   + Date : 2025-18-10
   + Email : nadzallad@upi.edu
   + Deskripsi : This class represents a single player record 
]                from the database. It stores the player's 
                 username, total score, bullets missed, 
                 and remaining bullets. Used for data access.
===============================================================*/

/*
MainMenu class represents a single player record from the database.
It stores:
 + username         : the player's unique name
 + score            : total score achieved
 + bullet_missed    : number of bullets missed while playing
 + bullet_left      : number of bullets remaining
 
 This model is used by ProsesMainMenu to store data retrieved from the
 tbenefit table and used by MainMenuView to display player statistics.
 Getter: Returns the value of a private field.
 Setter: Sets or updates the value of a private field.
 */

public class MainMenu {
    private String username;
    private int score;
    private int bullet_missed;
    private int bullet_left;

    //constructor
    public MainMenu() {
    }

    // username
    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return this.username;
    }

    // score
    public void setScore(int score) {
        this.score = score;
    }

    public int getScore() {
        return this.score;
    }

    // bullet_missed
    public void setBullet_missed(int bullet_missed) {
        this.bullet_missed = bullet_missed;
    }

    public int getBullet_missed() {
        return this.bullet_missed;
    }

    // bullet_left
    public void setBullet_left(int bullet_left) {
        this.bullet_left = bullet_left;
    }

    public int getBullet_left() {
        return this.bullet_left;
    }
}
