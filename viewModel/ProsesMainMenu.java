/*=========================================================================
   + Filename  : ProsesMainMenu.java
   + Programmer: Nadzalla Diva Asmara Sutedja
   + Date      : 2025-18-10
   + Email     : nadzallad@upi.edu
   + Description: Acts as the ViewModel for the Main Menu.
                  Responsible for retrieving player data from the database,
                  populating Model objects, updating player statistics,
                  and providing processed data to the View.

==========================================================================*/

package viewModel;

import java.util.ArrayList;
import model.TabelMainMenu;
import model.MainMenu;

public class ProsesMainMenu {
    // Stores any error message encountered
    private String error;                    

    // Object for database access
    private TabelMainMenu tabelmainmenu;  

    // List to store player data from DB
    private ArrayList<MainMenu> data;        

/*
    Constructor – initializes data and attempts to connect to database
*/
    public ProsesMainMenu() {

         // Initialize the data list
        data = new ArrayList<>();           
        error = null;
        
        try {
            // Connect to DB
            tabelmainmenu = new TabelMainMenu(); 
            System.out.println("ProsesMainMenu initialized successfully");
        } catch (Exception e) {
            error = e.toString();
            System.err.println("ERROR initializing ProsesMainMenu: " + e.getMessage());
            tabelmainmenu = null;
        }
    }

    // Fetches all player data from the database
    public void prosesMainMenu() {
        try {
            if (tabelmainmenu == null) {
                throw new Exception("Database connection failed. TabelMainMenu is null.");
            }
            
            tabelmainmenu.getMainMenu();            // Execute SELECT query
            var result = tabelmainmenu.getResult(); // Get ResultSet
            
            if (result == null) {
                throw new Exception("ResultSet is null. Query may have failed.");
            }
            
            data.clear(); // Clear any previous data
            
            // Iterate through ResultSet and populate MainMenu objects
            while (result.next()) {
                MainMenu mainMenu = new MainMenu();
                mainMenu.setUsername(result.getString("username"));
                mainMenu.setScore(result.getInt("score"));
                mainMenu.setBullet_missed(result.getInt("bullet_missed"));
                mainMenu.setBullet_left(result.getInt("bullet_left"));
                
                data.add(mainMenu);
                System.out.println("Data loaded: " + mainMenu.getUsername() + 
                                 " - Score: " + mainMenu.getScore());
            }
            
            tabelmainmenu.closeResult();      // Close ResultSet
            tabelmainmenu.closeConnection();  // Close DB connection
            
            System.out.println("Total data loaded: " + data.size());
            
        } catch (Exception e) {
            error = e.toString();
            System.err.println("ERROR in prosesMainMenu: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean createNewUser(String username) {
        try {
            TabelMainMenu tabel = new TabelMainMenu();
            return tabel.insertNewUser(username);
        } catch (Exception e) {
            return false;
        }
    }


/*
    Update a player's score and bullet stats in the database
*/
    public boolean updateScore(String username, int score, int missed, int left) {
        try {
            TabelMainMenu tabel = new TabelMainMenu();
            return tabel.updatePlayer(username, score, missed, left);
        } catch (Exception e) {
            return false;
        }
    }

    
/*
    Getter methods with bounds checks
*/
    public String getUsername(int i) {
        if (data != null && i >= 0 && i < data.size()) {
            return data.get(i).getUsername();
        }
        return "N/A";
    }

    public int getScore(int i) {
        if (data != null && i >= 0 && i < data.size()) {
            return data.get(i).getScore();
        }
        return 0;
    }

    public int getBulletMissed(int i) {
        if (data != null && i >= 0 && i < data.size()) {
            return data.get(i).getBullet_missed();
        }
        return 0;
    }

    public int getBulletLeft(int i) {
        if (data != null && i >= 0 && i < data.size()) {
            return data.get(i).getBullet_left();
        }
        return 0;
    }

    public int getSize() {
        if (data != null) {
            return data.size();
        }
        return 0;
    }

    public String getError() {
        return error; // Returns last error message
    }
}
