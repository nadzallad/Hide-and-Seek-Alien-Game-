package model;

/*===================================================
   + Filename : TabelMainMenu.java
   + Programer : Nadzalla Diva Asmara Sutedja
   + Date : 2025-18-10
   + Email : nadzallad@upi.edu
   + Deskripsi : package for data access
===================================================*/

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TabelMainMenu extends DB {

    // Constructor – calls the DB constructor to establish connection
    public TabelMainMenu() throws Exception, SQLException {
        super();
        System.out.println("TabelMainMenu constructor called");
    }

    // Retrieves all data from the tbenefit table
    public void getMainMenu() {
        try {
            System.out.println("Executing getMainMenu()...");
            String query = "SELECT * FROM tbenefit ORDER BY score DESC";
            createQuery(query);
            System.out.println("Query executed: " + query);
        } catch (Exception e) {
            System.err.println("Error in getMainMenu: " + e.toString());
            e.printStackTrace();
        }
    }

    /*
     * // Inserts a new player into the database with initial score and bullet stats
    */
    public boolean insertNewUser(String username) {
        try {
            System.out.println("Attempting to insert new user: " + username);

            // SQL query untuk insert user baru
            String query = String.format(
                    "INSERT INTO tbenefit (username, score, bullet_missed, bullet_left) " +
                            "VALUES ('%s', 0, 0, 0)",
                    username);

            System.out.println("Insert query: " + query);
            createUpdate(query); // Executes the insert query
            System.out.println("User inserted successfully: " + username);

            return true;
        } catch (Exception e) {
            System.err.println("Error inserting user '" + username + "': " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /*
     * Checks if a username already exists in the database
     */
    public boolean isUsernameExists(String username) {
        try {
            System.out.println("Checking if username exists: " + username);
            String query = "SELECT COUNT(*) as count FROM tbenefit WHERE username = '" + username + "'";
            createQuery(query); // Executes the query

            ResultSet rs = getResult();
            if (rs != null && rs.next()) {
                int count = rs.getInt("count"); // Count of rows matching username
                System.out.println("Username '" + username + "' count: " + count);
                closeResult(); // Close the result set
                return count > 0; // Return true if username exists
            }
            closeResult();
            return false; // Username does not exist
        } catch (Exception e) {
            System.err.println("Error checking username: " + e.getMessage());
            return false;
        }
    }

    /*
     * Updates player stats (score, bullets missed, bullets left) for a specific
     * username
     */
    public boolean updatePlayer(String username, int score, int bullet_missed, int bullet_left) {
        try {
            System.out.println("Updating player: " + username);
            String query = String.format(
                    "UPDATE tbenefit SET " +
                            "score = score + %d, " +
                            "bullet_missed = bullet_missed + %d, " +
                            "bullet_left = %d " +
                            "WHERE username = '%s'",
                    score, bullet_missed, bullet_left, username);

            System.out.println("Update query: " + query);
            createUpdate(query); // Executes the update query
            System.out.println("Player updated successfully: " + username);

            return true;
        } catch (Exception e) {
            System.err.println("Error updating player: " + e.getMessage());
            return false;
        }
    }

    public MainMenu getPlayerData(String username) {
        MainMenu playerData = new MainMenu(); // pakai constructor default
        playerData.setUsername(username); // set username secara manual

        try {
            createQuery("SELECT score, bullet_missed, bullet_left FROM tbenefit WHERE username = '" + username + "'");
            var rs = getResult();
            if (rs != null && rs.next()) {
                playerData.setScore(rs.getInt("score"));
                playerData.setBullet_missed(rs.getInt("bullet_missed"));
                playerData.setBullet_left(rs.getInt("bullet_left"));
            }
            closeResult();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return playerData;
    }

    public boolean updateGameData(String username, int score, int missed, int bullets) {
        try {
            String query = String.format(
                    "UPDATE tbenefit SET score = %d, bullet_missed = %d, bullet_left = %d WHERE username = '%s'",
                    score, missed, bullets, username);

            createUpdate(query);
            closeConnection();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}