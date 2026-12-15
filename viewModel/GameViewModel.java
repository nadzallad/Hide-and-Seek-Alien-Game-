/*===================================================
   + Filename  : GameViewModel.java
   + Programmer: Nadzalla Diva Asmara Sutedja
   + Date      : 2025-19-10
   + Email     : nadzallad@upi.edu
   + Description: ViewModel in MVVM pattern for the game.
                  - Interacts with the Model (GameModel) for game logic.
                  - Exposes data and state to the View.
                  - Manages game state, player input, and database persistence.
===================================================*/

package viewModel;

import model.GameModel;
import model.GameModel.Rock;
import model.MainMenu;
import model.TabelMainMenu;

import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class GameViewModel {
    private GameModel model; // The game logic and data (Model)
    private String username; // Current player
    private Timer gameLoopTimer; // Timer for the game loop
    private boolean gameRunning = false;
    private boolean gameOver = false;
    private boolean gamePaused = false;
    private ArrayList<Rock> rocks = new ArrayList<>();

    // Listeners for notifying the View about game state changes
    private List<GameStateListener> listeners = new ArrayList<>();

    // Interface for the View to listen to changes
    public interface GameStateListener {
        void onGameStateChanged(); // Called every game update

        void onGameOver(); // Called when game ends

        void onGamePaused(boolean paused); // Called when game is paused/unpaused
    }

    // Simple data structure for the View to render objects
    public static class GameObjectView {
        public int x, y, width, height;
        public boolean isPlayer;
        public String type; // "player", "alien", "rock", "playerBullet", "alienBullet"

        public GameObjectView(int x, int y, int width, int height,
                boolean isPlayer, String type) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.isPlayer = isPlayer;
            this.type = type;
        }
    }

    // Constructor: initializes the game model and loads player data from DB
    public GameViewModel(String username, int initialBullets, int screenWidth, int screenHeight) {
        this.username = username;
        this.model = new GameModel(screenWidth, screenHeight);

        try {
            // Ambil data player dari Model (TabelMainMenu)
            model.TabelMainMenu db = new model.TabelMainMenu();
            MainMenu playerData = db.getPlayerData(username); // method di Model

            if (playerData != null) {
                this.model.setScore(playerData.getScore());
                this.model.setMissedBullets(playerData.getBullet_missed());
                this.model.setRemainingBullets(playerData.getBullet_left());
            } else {
                // New user: start with default bullets
                this.model.setRemainingBullets(initialBullets > 0 ? initialBullets : 0);
            }

        } catch (Exception e) {
            // Fallback jika error
            this.model.setRemainingBullets(initialBullets > 0 ? initialBullets : 0);
        }
    }

    // Listener management View updates
    public void addGameStateListener(GameStateListener listener) {
        listeners.add(listener);
    }

    public void removeGameStateListener(GameStateListener listener) {
        listeners.remove(listener);
    }

    private void notifyGameStateChanged() {
        for (GameStateListener l : listeners)
            l.onGameStateChanged();
    }

    private void notifyGameOver() {
        gameOver = true;
        for (GameStateListener l : listeners)
            l.onGameOver();
    }

    private void notifyGamePaused() {
        for (GameStateListener l : listeners)
            l.onGamePaused(gamePaused);
    }

    // Game loop management
    public void startGameLoop() {
        if (gameRunning)
            return;
        gameRunning = true;
        gameOver = false;
        gamePaused = false;

        gameLoopTimer = new Timer(16, e -> updateGame());
        gameLoopTimer.start();
    }

    private void updateGame() {
        if (!gameOver && !gamePaused) {
            model.update(); // Update game logic
            notifyGameStateChanged(); // Notify the View

            if (model.isGameOver()) {
                notifyGameOver(); // Game ended
                stopGame();
            }
        }
    }

    public void stopGame() {
        if (gameLoopTimer != null && gameLoopTimer.isRunning())
            gameLoopTimer.stop();
        gameRunning = false;
    }

    // Player actions
    public void movePlayer(int dx, int dy) {
        if (!gameOver && !gamePaused) {
            model.movePlayer(dx, dy);
            notifyGameStateChanged();
        }
    }

    public void shootPlayerBullet() {
        if (!gameOver && !gamePaused) {
            model.shootPlayerBullet();
            notifyGameStateChanged();
        }
    }

    // Pause
    public void togglePause() {
        if (gameOver)
            return;
        gamePaused = !gamePaused;
        model.setGamePaused(gamePaused);
        notifyGamePaused();
        notifyGameStateChanged();
    }

    // restart
    public void restartGame() {
        stopGame();
        model.resetGame();
        gameOver = false;
        gamePaused = false;
        startGameLoop();
        notifyGameStateChanged();
    }

    // Getters for View
    public int getScore() {
        return model.getScore();
    }

    public int getMissedBullets() {
        return model.getMissedBullets();
    }

    public int getRemainingBullets() {
        return model.getRemainingBullets();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isPaused() {
        return gamePaused;
    }

    public String getUsername() {
        return username;
    }

    public int getGameWidth() {
        return model.getGameWidth();
    }

    public int getGameHeight() {
        return model.getGameHeight();
    }

    // Provide a list of objects for rendering
    public List<GameObjectView> getGameObjects() {
        List<GameObjectView> objects = new ArrayList<>();
        objects.add(new GameObjectView(model.getPlayerX(), model.getPlayerY(),
                model.getPlayerWidth(), model.getPlayerHeight(), true, "player"));

        for (GameModel.Alien alien : model.getAliens())
            if (alien.alive)
                objects.add(new GameObjectView(alien.x, alien.y, alien.width, alien.height, false, "alien"));

        for (GameModel.Bullet bullet : model.getPlayerBullets())
            objects.add(new GameObjectView(bullet.x, bullet.y, bullet.width, bullet.height, false, "playerBullet"));

        for (GameModel.Bullet bullet : model.getAlienBullets())
            objects.add(new GameObjectView(bullet.x, bullet.y, bullet.width, bullet.height, false, "alienBullet"));

        for (GameModel.Rock rock : model.getRocks())
            objects.add(new GameObjectView(rock.x, rock.y, rock.width, rock.height, false, "rock"));

        return objects;
    }

    public GameObjectView getPlayerObject() {
        return new GameObjectView(model.getPlayerX(), model.getPlayerY(),
                model.getPlayerWidth(), model.getPlayerHeight(), true, "player");
    }

    // Save player progress to DB
    public void saveGameData() {
        try {
            TabelMainMenu db = new TabelMainMenu();
            db.updateGameData(
                    username,
                    model.getScore(),
                    model.getMissedBullets(),
                    model.getRemainingBullets());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Player shooting direction control
    public void setShootDirection(int targetX, int targetY) {
        model.setShootDirection(targetX, targetY);
        notifyGameStateChanged();
    }

    public void setShootAngle(double angleDegrees) {
        double angleRadians = Math.toRadians(angleDegrees);
        model.setShootAngle(angleRadians);
        notifyGameStateChanged();
    }

    public void shootAtTarget(int targetX, int targetY) {
        if (!gameOver && !gamePaused) {
            model.shootAtTarget(targetX, targetY);
            notifyGameStateChanged();
        }
    }

    // Getter for shooting info
    public double getShootAngleDegrees() {
        return model.getShootAngleDegrees();
    }

    public int getTargetX() {
        return model.getTargetX();
    }

    public int getTargetY() {
        return model.getTargetY();
    }

    public boolean isShowTarget() {
        return model.isShowTarget();
    }

    public void setShowTarget(boolean show) {
        model.setShowTarget(show);
        notifyGameStateChanged();
    }

    // ... rest of code ...

    // DEBUG
    // public void printGameState() {
    // System.out.println("=== GAME STATE ===");
    // System.out.println("Score: " + getScore());
    // System.out.println("Remaining Bullets: " + getRemainingBullets());
    // System.out.println("Missed Bullets: " + getMissedBullets());
    // System.out.println("Aliens alive: " + model.getAliens().size());
    // System.out.println("Player bullets: " + model.getPlayerBullets().size());
    // System.out.println("Alien bullets: " + model.getAlienBullets().size());
    // System.out.println("Game Over: " + isGameOver());
    // System.out.println("Game Paused: " + isPaused());
    // System.out.println("==================");
    // }
}
