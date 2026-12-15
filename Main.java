 /*===================================================
   + Filename : Main.java
   + Programer : Nadzalla Diva Asmara Sutedja
   + Date : 2025-12-10
   + Email : nadzallad@upi.edu
   + Deskripsi : Entry point for the application
  ==================================================*/

import view.MainMenuView;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        /*
            Ensures that GUI creation happens on the Event Dispatch Thread (EDT)
        /   which is the correct thread for Swing operations.
        */
        SwingUtilities.invokeLater(() -> {
            new MainMenuView();
        });
    }
}