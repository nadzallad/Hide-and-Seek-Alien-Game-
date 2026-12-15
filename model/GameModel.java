package model;

/*=========================================================================
  + Filename : GameModel.java
  + Programer : Nadzalla Diva Asmara Sutedja
  + Date : 2025-19-10
  + Email : nadzallad@upi.edu
  + Deskripsi :  This class represents the MODEL layer of the game.
                 It is responsible for storing game state, handling
                 core game logic, and managing interactions between
                 game objects such as player, aliens, bullets, and rocks.
=========================================================================*/

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

/*
   Acts as the main data and logic controller of the game.
   This class manages game state, object movement, collision
   detection, scoring system, and game flow.
*/
public class GameModel {

   // Game state variables
   private int score;
   private int missedBullets;
   private int remainingBullets;
   private boolean gameOver;
   private boolean gamePaused = false;

   // Player position and size
   private int playerX;
   private int playerY;
   private int playerWidth;
   private int playerHeight;

   // Game objects
   private ArrayList<Alien> aliens;
   private ArrayList<Bullet> alienBullets;
   private ArrayList<Bullet> playerBullets;
   private ArrayList<Rock> rocks;

   // Game environtment
   private int gameWidth;
   private int gameHeight;
   private Random random;

   // Timers
   private int alienShootTimer = 0;
   private static final int ALIEN_SHOOT_INTERVAL = 60;
   private int spawnTimer = 0;
   private static final int SPAWN_INTERVAL = 120;

   // Screen scaling
   private float scaleX;
   private float scaleY;

   // Player shooting direction (in radians)
   private double playerShootAngle = Math.PI / 2; // Default: up (90 degrees)

   // For visual representation of shooting direction
   private int targetX, targetY;
   private boolean showTarget = false;

   /*
    * Constructor
    * Initializes game size, scaling factors, default object sizes,
    * and prepares the initial game state.
    */
   public GameModel(int width, int height) {
      // set the actual game screen dimensions
      this.gameWidth = width;
      this.gameHeight = height;

      /*
       * Calculate scaling factors based on the reference resolution (1920x1080) Used
       * to
       * adapt object sizes and movement to different screen sizes
       */
      this.scaleX = (float) width / 1920.0F;
      this.scaleY = (float) height / 1080.0F;

      // Scale the player dimensions according to screen size
      this.playerWidth = (int) (80.0F * this.scaleX);
      this.playerHeight = (int) (120.0F * this.scaleY);

      // Scale the default bullet size for player and aliens
      Bullet.defaultWidth = (int) (30.0F * this.scaleX);
      Bullet.defaultHeight = (int) (40.0F * this.scaleY);

      // Scale the default alien size and set base speed relative to screen scale
      Alien.defaultWidth = (int) (80.0F * this.scaleX);
      Alien.defaultHeight = (int) (70.0F * this.scaleY);
      Alien.baseSpeed = (int) (2.0F * Math.min(this.scaleX, this.scaleY));

      // Scale the default rock (obstacle) size
      Rock.defaultWidth = (int) (160.0F * this.scaleX);
      Rock.defaultHeight = (int) (100.0F * this.scaleY);

      // Initialize random number generator for spawning and random behavior
      this.random = new Random();

      // Initialize the game state: position player, spawn aliens/rocks, reset scores
      this.initializeGame();
   }

   /*
    * Initializes the game state at the start or after a reset.
    * This method sets default values for the score, bullets,
    * game status, player position, timers, and clears all
    * existing game objects.
    */

   private void initializeGame() {
      // Reset score and bullet counts
      this.score = 0;
      this.missedBullets = 0;
      this.remainingBullets = 0;

      // Reset game status
      this.gameOver = false;
      this.gamePaused = false;

      // Set the player in the center of the screen
      this.playerX = this.gameWidth / 2 - this.playerWidth / 2;
      this.playerY = this.gameHeight / 2 - this.playerHeight / 2;

      // Initialize or clear lists for game objects
      this.aliens = new ArrayList();
      this.alienBullets = new ArrayList();
      this.playerBullets = new ArrayList();
      this.rocks = new ArrayList();

      // Reset timers for alien shooting and spawning
      this.alienShootTimer = 0;
      this.spawnTimer = 0;

      // Spawn initial aliens from the bottom of the screen
      for (int i = 0; i < 3; ++i) {
         this.spawnAlien();
      }

      // Spawn a few random rocks as obstacles
      for (int i = 0; i < 5; i++) {
         spawnRock();
      }
   }

   /*
    * Updates the game logic for each frame.
    * This method handles:
    * 1. Moving aliens and checking collisions with rocks.
    * 2. Moving player bullets and checking collisions with aliens and rocks.
    * 3. Moving alien bullets and checking collisions with player and rocks.
    * 4. Spawning new aliens over time.
    * 5. Checking game over conditions.
    */

   public void update() {
      // Only update if the game is not over and not paused
      if (this.gameOver || this.gamePaused)
         return;

      // ================== Move Aliens ==================
      for (Alien alien : aliens) {
         if (!alien.alive)
            continue;

         // Move alien
         alien.move(gameWidth, gameHeight);

         // Check collision with rocks
         boolean hitRock = false;
         for (Rock rock : rocks) {
            if (intersects(alien.x, alien.y, alien.width, alien.height,
                  rock.x, rock.y, rock.width, rock.height)) {
               hitRock = true;
            }
         }
         if (hitRock) {
            alien.alive = false;
         }
      }

      // ================== Alien Shooting ==================
      this.alienShootTimer++;
      if (this.alienShootTimer >= ALIEN_SHOOT_INTERVAL) {
         this.alienShootTimer = 0;
         this.shootRandomAlien();
      }

      // ================== Player Bullets ==================
      for (int i = playerBullets.size() - 1; i >= 0; i--) {
         Bullet b = playerBullets.get(i);
         b.move();

         boolean shouldRemove = false;
         boolean alreadyScoredForThisBullet = false;
         // 1. Check collision with rocks
         for (Rock rock : rocks) {
            if (intersects(b.x, b.y, b.width, b.height,
                  rock.x, rock.y, rock.width, rock.height)) {
               shouldRemove = true;
            }
         }

         // 2. Check collision with aliens (only if bullet didn't hit a rock)
         if (!shouldRemove) {
            for (int j = 0; j < aliens.size(); j++) {
               Alien alien = aliens.get(j);

               if (alien.alive && checkCollision(b, alien)) {
                  alien.alive = false;
                  shouldRemove = true;

                  // add score
                  if (!alreadyScoredForThisBullet) {
                     addScore(100);
                     addRemainingBullets(3);
                     alreadyScoredForThisBullet = true;
                     System.out.println("SCORE ADDED: +100");
                  }
               }
            }
         }

         // 3. Check if bullet is out of bounds
         if (!shouldRemove && b.isOutOfBounds(gameWidth, gameHeight)) {
            shouldRemove = true;
         }

         // 4. Remove bullet if needed
         if (shouldRemove) {
            playerBullets.remove(i);
         }
      }

      // ================== Alien Bullets ==================
      for (int i = alienBullets.size() - 1; i >= 0; i--) {
         Bullet b = alienBullets.get(i);
         b.move();

         // 0 = normal, 1 = hit rock, 2 = hit player, 3 = out of bounds
         int bulletStatus = 0;

         // 1. Check collision with rocks
         for (Rock rock : rocks) {
            if (intersects(b.x, b.y, b.width, b.height,
                  rock.x, rock.y, rock.width, rock.height)) {
               bulletStatus = 1;

            }
         }

         // 2. Check collision with player (only if bullet didn't hit a rock)
         if (bulletStatus == 0 &&
               checkCollision(b, playerX, playerY, playerWidth, playerHeight)) {

            bulletStatus = 2;
            setGameOver(true);
            // Do not return immediately, let the loop finish
         }

         // 3. Check out of bounds
         if (bulletStatus == 0 && b.isOutOfBounds(gameWidth, gameHeight)) {
            bulletStatus = 3;
            addRemainingBullets(1);
            addMissedBullets(1);
            System.out.println("🎯 Alien bullet missed! +1 bullet | Total: " + remainingBullets);
         }

         // 4. Remove bullet if required
         if (bulletStatus == 2) { // Game over → remove all alien bullets
            alienBullets.clear();
            return; // Exit update loop
         } else if (bulletStatus > 0) {
            alienBullets.remove(i);
         }
      }

      // ================== Spawn Aliens ==================
      spawnTimer++;
      if (spawnTimer >= SPAWN_INTERVAL) {
         spawnAlien();
         spawnTimer = 0;
      }

      // ================== Remove dead aliens ==================
      aliens.removeIf(alien -> !alien.alive);

      // ================== Check player-alien collision ==================
      Iterator<Alien> iter = aliens.iterator();
      while (iter.hasNext()) {
         Alien alien = iter.next();
         if (!alien.alive)
            continue;

         if (checkCollision(alien, playerX, playerY, playerWidth, playerHeight)) {
            setGameOver(true);
            break;
         }
      }

      // ================== Spawn Aliens ==================
      spawnTimer++;
      if (spawnTimer >= SPAWN_INTERVAL) {
         spawnAlien();
         spawnTimer = 0;
      }
   }

   /*
    * Spawn a new alien from random edge of screen
    */
   private void spawnAlien() {
      Random rand = new Random();
      int edge = rand.nextInt(4); // 0=top, 1=right, 2=bottom, 3=left

      int x, y;

      switch (edge) {
         case 0: // Top
            x = rand.nextInt(gameWidth - Alien.defaultWidth);
            y = -Alien.defaultHeight;
            break;
         case 1: // Right
            x = gameWidth;
            y = rand.nextInt(gameHeight - Alien.defaultHeight);
            break;
         case 2: // Bottom
            x = rand.nextInt(gameWidth - Alien.defaultWidth);
            y = gameHeight;
            break;
         default: // Left
            x = -Alien.defaultWidth;
            y = rand.nextInt(gameHeight - Alien.defaultHeight);
            break;
      }

      Alien alien = new Alien(x, y);

      // Give alien movement towards center or random
      int centerX = gameWidth / 2;
      int centerY = gameHeight / 2;

      alien.speedX = (centerX - x) / 100;
      alien.speedY = (centerY - y) / 100;

      // Add some randomness
      alien.speedX += rand.nextInt(3) - 1;
      alien.speedY += rand.nextInt(3) - 1;

      // Add alien to the list of active aliens
      this.aliens.add(alien);
   }

   /*
    * Make a random alive alien shoot
    */
   private void shootRandomAlien() {
      if (!this.aliens.isEmpty()) {
         // Pick a random alien
         int index = this.random.nextInt(this.aliens.size());
         Alien alien = (Alien) this.aliens.get(index);

         // Shoot only if alien is alive
         if (alien.alive) {
            // Sometimes shoot multiple bullets in different directions
            Random rand = new Random();
            int bulletCount = 1;

            // 20% chance for spread shot
            if (rand.nextDouble() < 0.2) {
               bulletCount = 3;
            }

            for (int i = 0; i < bulletCount; i++) {
               this.shootAlienBullet(alien);
            }
         }
      }
   }

   /*
    * Collision check: Bullet vs Alien
    */
   private boolean checkCollision(Bullet bullet, Alien alien) {
      return bullet.x < alien.x + alien.width && bullet.x + bullet.width > alien.x && bullet.y < alien.y + alien.height
            && bullet.y + bullet.height > alien.y;
   }

   /*
    * Collision check: Bullet vs Rectangle
    */
   private boolean checkCollision(Bullet bullet, int x, int y, int width, int height) {
      return bullet.x < x + width && bullet.x + bullet.width > x && bullet.y < y + height
            && bullet.y + bullet.height > y;
   }

   /*
    * Make a random alive alien shoot
    */
   private boolean checkCollision(Alien alien, int x, int y, int width, int height) {
      return alien.x < x + width && alien.x + alien.width > x && alien.y < y + height && alien.y + alien.height > y;
   }

   /*
    * Generic intersection check
    */
   private boolean intersects(int x1, int y1, int w1, int h1,
         int x2, int y2, int w2, int h2) {
      return x1 < x2 + w2 &&
            x1 + w1 > x2 &&
            y1 < y2 + h2 &&
            y1 + h1 > y2;
   }


   /*
    * Getters
    * Methods to retrieve game state or object properties
    */
   public int getScore() {
      return this.score;
   }

   public int getMissedBullets() {
      return this.missedBullets;
   }

   public int getRemainingBullets() {
      return this.remainingBullets;
   }

   public boolean isGameOver() {
      return this.gameOver;
   }

   public boolean isGamePaused() {
      return this.gamePaused;
   }

   public int getPlayerX() {
      return this.playerX;
   }

   public int getPlayerY() {
      return this.playerY;
   }

   public int getPlayerWidth() {
      return this.playerWidth;
   }

   public int getPlayerHeight() {
      return this.playerHeight;
   }

   public int getGameWidth() {
      return this.gameWidth;
   }

   public int getGameHeight() {
      return this.gameHeight;
   }

   public ArrayList<Alien> getAliens() {
      return this.aliens;
   }

   public ArrayList<Bullet> getAlienBullets() {
      return this.alienBullets;
   }

   public ArrayList<Bullet> getPlayerBullets() {
      return this.playerBullets;
   }

   public ArrayList<Rock> getRocks() {
      return this.rocks;
   }

   /*
    * State Modifiers
    * Methods to modify game state
    */
   public void addScore(int points) {
      this.score += points;
   }

   public void addMissedBullets(int count) {
      this.missedBullets += count;
   }

   public void setRemainingBullets(int count) {
      this.remainingBullets = count;
   }

   public void addRemainingBullets(int count) {
      this.remainingBullets += count;
   }

   public void setGameOver(boolean gameOver) {
      this.gameOver = gameOver;
   }

   public void setGamePaused(boolean paused) {
      this.gamePaused = paused;
   }

   public void setScore(int score) {
      this.score = score;
   }

   public void setMissedBullets(int missed) {
      this.missedBullets = missed;
   }

   /*
    * Player bullet management
    */
   public boolean useBullet() {
      if (this.remainingBullets > 0) {
         --this.remainingBullets;
         return true;
      } else {
         return false;
      }
   }

   /*
    * Player movement
    */
   public void movePlayer(int dx, int dy) {
      int nextX = playerX + dx;
      int nextY = playerY + dy;

      // the player is within the screen boundaries
      nextX = Math.max(0, Math.min(nextX, gameWidth - playerWidth));
      nextY = Math.max(0, Math.min(nextY, gameHeight - playerHeight - 100));

      // Check collision with rocks; cancel movement if overlapping
      for (Rock rock : rocks) {
         if (intersects(
               nextX, nextY, playerWidth, playerHeight,
               rock.x, rock.y, rock.width, rock.height)) {
            return; // movement canceled
         }
      }

      // Safe to move
      playerX = nextX;
      playerY = nextY;
   }

   // Ensure player stays within the horizontal bounds of the game screen
   public void setPlayerX(int x) {
      this.playerX = Math.max(0, Math.min(x, this.gameWidth - this.playerWidth));
   }

   // Ensure player stays within the vertical bounds of the game screen
   public void setPlayerY(int y) {
      this.playerY = Math.max(0, Math.min(y, this.gameHeight - this.playerHeight - 100));
   }

  
   /*
    * Shooting Methods
    */
   // Shoot a bullet from the player in current direction
   public void shootPlayerBullet() {
      // Only shoot if the player has bullets available
      if (this.useBullet()) {
         // Calculate bullet starting position (centered on the player)
         int playerCenterX = this.playerX + this.playerWidth / 2 - Bullet.defaultWidth / 2;
         int playerCenterY = this.playerY + this.playerHeight / 2 - Bullet.defaultHeight / 2;

         // Create bullet with current angle
         Bullet bullet = new Bullet(playerCenterX, playerCenterY, playerShootAngle);

         // Add a new bullet to the playerBullets list
         this.playerBullets.add(bullet);

         // Optional: add slight recoil effect
         this.playerX -= (int) (Math.cos(playerShootAngle) * 3);
         this.playerY -= (int) (Math.sin(playerShootAngle) * 3);

         // Keep player in bounds after recoil
         setPlayerX(this.playerX);
         setPlayerY(this.playerY);
      }
   }

   //shoot towards specific coordinates
   public void shootAtTarget(int targetX, int targetY) {
      if (this.useBullet()) {
         setShootDirection(targetX, targetY);
         shootPlayerBullet();
      }
   }

   /*
 * Getters for shooting direction visualization
 */
   public int getTargetX() {
      return targetX;
   }

   public int getTargetY() {
      return targetY;
   }

   public boolean isShowTarget() {
      return showTarget;
   }

   public void setShowTarget(boolean show) {
      this.showTarget = show;
   }

   /*
    * Shoot a bullet from a specific alien
    */

   // Shoot a bullet from a specific alien with direction towards player
   public void shootAlienBullet(Alien alien) {
      // Calculate bullet starting position (centered on the alien)
      int x = alien.x + alien.width / 2 - Bullet.defaultWidth / 2;
      int y = alien.y + alien.height / 2 - Bullet.defaultHeight / 2;

      // Create bullet with special constructor for alien bullets with direction
      Bullet bullet = new Bullet(x, y, false);

      // Optional: Make some bullets aim at player
      Random rand = new Random();
      if (rand.nextDouble() < 0.3) { // 30% chance to aim at player
         aimAtPlayer(bullet, alien);
      }

      // Add a new bullet to the alienBullets list
      this.alienBullets.add(bullet);
   }

   // Make bullet aim towards player position
   private void aimAtPlayer(Bullet bullet, Alien alien) {
      // Calculate direction vector from alien to player
      int dx = playerX - alien.x;
      int dy = playerY - alien.y;

      // Normalize the vector (make length = 1)
      double distance = Math.sqrt(dx * dx + dy * dy);
      if (distance > 0) {
         double speed = 8.0;
         bullet.speedX = (int) ((dx / distance) * speed);
         bullet.speedY = (int) ((dy / distance) * speed);
      }
   }

   /*
    * Check if the new rock overlaps with any existing rocks
    */
   private boolean isRockOverlapping(Rock newRock) {
      int padding = 10; // Extra spacing to avoid rocks being too close

      // Iterate through all existing rocks
      for (Rock r : rocks) {
         // Check if the bounding box of newRock intersects with this rock, including
         // padding
         if (newRock.x < r.x + r.width + padding &&
               newRock.x + newRock.width + padding > r.x &&
               newRock.y < r.y + r.height + padding &&
               newRock.y + newRock.height + padding > r.y) {
            return true; // Collision detected, overlapping
         }
      }
      return false; // No overlap, safe to spawn
   }

   /*
    * Attempt to spawn a new rock at a random position
    * Ensures the new rock does not overlap existing rocks
    */
   private void spawnRock() {
      int maxTry = 50; // Maximum attempts to find a free spot

      for (int i = 0; i < maxTry; i++) {
         // Generate random coordinates within the game area
         int rx = random.nextInt(gameWidth - Rock.defaultWidth);
         int ry = random.nextInt(gameHeight - Rock.defaultHeight - 100);

         Rock newRock = new Rock(rx, ry);

         // Check for overlapping with existing rocks
         if (!isRockOverlapping(newRock)) {
            rocks.add(newRock); // Safe position, add rock
            return; // Exit after successfully adding
         }
      }
   }
   /*
    * Reset the entire game state to initial conditions
    */

   public void resetGame() {
      // Save current remaining bullets
      int savedBullets = this.remainingBullets;

      // Reset all other game variables
      this.score = 0;
      this.missedBullets = 0;
      this.gameOver = false;
      this.gamePaused = false;

      // Restore the saved remaining bullets
      this.remainingBullets = savedBullets;

      // Reset player position to center
      this.playerX = this.gameWidth / 2 - this.playerWidth / 2;
      this.playerY = this.gameHeight / 2 - this.playerHeight / 2;

      // Clear all game objects
      this.aliens.clear();
      this.alienBullets.clear();
      this.playerBullets.clear();
      this.rocks.clear();

      // Reset timers
      this.alienShootTimer = 0;
      this.spawnTimer = 0;

      // Spawn initial aliens
      for (int i = 0; i < 3; ++i) {
         this.spawnAlien();
      }

      // Spawn initial rocks
      for (int i = 0; i < 5; i++) {
         spawnRock();
      }
   }

  
    /*
    * Set player shooting direction based on target coordinates
    */
   public void setShootDirection(int targetX, int targetY) {
      this.targetX = targetX;
      this.targetY = targetY;
      this.showTarget = true;

      // Calculate angle from player center to target
      int playerCenterX = playerX + playerWidth / 2;
      int playerCenterY = playerY + playerHeight / 2;

      double dx = targetX - playerCenterX;
      double dy = targetY - playerCenterY;

      // Calculate angle in radians (0 to 2π)
      this.playerShootAngle = Math.atan2(dy, dx);
   }

   /*
    * Set player shooting direction directly with angle
    */
   public void setShootAngle(double angleRadians) {
      this.playerShootAngle = angleRadians;
   }

   /*
    * Get current shoot angle in degrees (for display)
    */
   public double getShootAngleDegrees() {
      return Math.toDegrees(playerShootAngle);
   }

   /*
    * Get current shoot angle in radians
    */
   public double getShootAngle() {
      return playerShootAngle;
   }


    /*
   * Class representing a bullet, either from player or alien
   */
   // ==================== INNER CLASSES ====================

   public static class Bullet {
      // Current position
      public int x;
      public int y;

      // Size of the bullet
      public int width;
      public int height;

      // Movement speed in X and Y direction
      public double speedX;
      public double speedY;

      // Direction angle in radians
      public double angle;

      // True if bullet belongs to player
      public boolean isPlayerBullet;
      public static int defaultWidth = 5;
      public static int defaultHeight = 10;

      // Base bullet speed
      private static final double BASE_SPEED = 15.0;

      // Constructor 1: For player bullets with angle
      public Bullet(int x, int y, double angle) {
         this.x = x;
         this.y = y;
         this.isPlayerBullet = true;
         this.angle = angle;
         this.width = defaultWidth;
         this.height = defaultHeight;

         // Calculate speed based on angle
         this.speedX = Math.cos(angle) * BASE_SPEED;
         this.speedY = Math.sin(angle) * BASE_SPEED;
      }

      // Constructor 2: For alien bullets (kept for backward compatibility)
      public Bullet(int x, int y, boolean isPlayerBullet) {
         this.x = x;
         this.y = y;
         this.isPlayerBullet = isPlayerBullet;
         this.width = defaultWidth;
         this.height = defaultHeight;

         if (isPlayerBullet) {
            // Default player bullet: straight up
            this.angle = Math.PI / 2; // 90 degrees
            this.speedX = 0;
            this.speedY = -BASE_SPEED;
         } else {
            // Alien bullet: random or downward
            Random random = new Random();
            double angle = (Math.PI / 2) + (random.nextDouble() - 0.5) * Math.PI / 4;
            this.speedX = Math.cos(angle) * 8;
            this.speedY = Math.sin(angle) * 8;
         }
      }

      // Move bullet according to its speed
      public void move() {
         this.x += (int) this.speedX;
         this.y += (int) this.speedY;
      }

      // Check if bullet is outside the screen
      public boolean isOutOfBounds(int gameWidth, int gameHeight) {
         return this.x < -50 || this.x > gameWidth + 50 ||
               this.y < -50 || this.y > gameHeight + 50;
      }
   }

  
   /*
    * Class representing an alien
    */
   public static class Alien {
      // Current position
      public int x;
      public int y;

      // size of the alien
      public int width;
      public int height;

      // Movement speed in X and Y direction
      public int speedX;
      public int speedY;

      // True if alien is alive
      public boolean alive = true;
      public static int defaultWidth = 40;
      public static int defaultHeight = 40;

      // Base speed for movement
      public static int baseSpeed = 2;

      // Constructor: initialize position and random speed
      public Alien(int x, int y) {
         this.x = x;
         this.y = y;
         this.width = defaultWidth;
         this.height = defaultHeight;

         // Random horizontal speed
         this.speedX = (int) ((Math.random() * 3.0 + 1.0) * (Math.random() > 0.5 ? 1 : -1));

         // Random vertical speed
         this.speedY = -((int) (Math.random() * 2.0 + 1.0));
      }

      /*
       * Move alien and reflect off screen boundaries
       */
      public void move(int gameWidth, int gameHeight) {
         this.x += this.speedX;
         this.y += this.speedY;

         // Bounce horizontally at screen edges
         if (this.x <= 0 || this.x >= gameWidth - this.width) {
            this.speedX = -this.speedX;
            this.x = Math.max(0, Math.min(this.x, gameWidth - this.width));
         }

         // Bounce horizontally at screen edges
         if (this.y <= 0 || this.y >= gameHeight - this.height) {
            this.speedY = -this.speedY;
            this.y = Math.max(0, Math.min(this.y, gameHeight - this.height));
         }
      }
   }

   /*
    * Class representing a rock obstacle
    */
   public static class Rock {

      // position
      public int x;
      public int y;

      // size
      public int width;
      public int height;
      public static int defaultWidth = 100;
      public static int defaultHeight = 100;

      // set position and size
      public Rock(int x, int y) {
         this.x = x;
         this.y = y;
         this.width = defaultWidth;
         this.height = defaultHeight;
      }
   }
}