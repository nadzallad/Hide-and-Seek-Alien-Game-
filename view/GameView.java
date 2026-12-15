/*========================================================================================
   + Filename  : GameView.java
   + Programmer: Nadzalla Diva Asmara Sutedja
   + Date      : 2025-19-12
   + Email     : nadzallad@upi.edu
   + Description: Main game window and user interface for "Hide and Seek The Challenge".
                  Responsible for rendering game objects, handling player input 
                  (keyboard and mouse), updating UI components (score, bullets, pause),
                  and coordinating with GameViewModel for game logic and state updates.

                  Features include:
                  - Player movement (arrow keys, WASD, diagonal movement)
                  - Shooting mechanics (spacebar, mouse click)
                  - Aiming and rotation (mouse aiming, Q/E/R keys)
                  - Background animation and game overlay (paused/game over)
                  - UI display for score, missed bullets, remaining bullets, and controls
                  - Inner GamePanel class for rendering all visual elements
=========================================================================================*/
  
package view;


// ViewModel
import viewModel.GameViewModel;
import viewModel.GameViewModel.GameObjectView;
import viewModel.GameViewModel.GameStateListener;

// Swing
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Timer;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import javax.swing.InputMap;
import javax.swing.ActionMap;

// AWT
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.BasicStroke;

// AWT Events
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;

// Image
import java.awt.image.BufferedImage;

// Collection
import java.util.List;

// Utility
import util.AudioPlayer;


public class GameView extends JFrame {
    private GameViewModel viewModel;
    private GamePanel gamePanel;
    private JLabel scoreLabel, missedLabel, bulletsLabel, pauseLabel;
    private boolean gameOverHandled = false;
    private int starOffset = 0;
    private int lastAlienBulletCount = 0;

    // mouse variables
    private int mouseX, mouseY;
    private boolean mousePressed = false;
    private boolean mouseAimingEnabled = true;

    // Images
    private Image playerImg, alienImg, rockImg, bulletPlayerImg, bulletAlienImg;

/*
    GameView Contructor
*/
    public GameView(String username, int initialBullets) {
        // Get screen size
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = (int) screenSize.getWidth();
        int screenHeight = (int) screenSize.getHeight();

        // Initialize ViewModel
        viewModel = new GameViewModel(username, initialBullets, screenWidth, screenHeight);

        // Setup frame
        setupFrame();

        // Load images
        loadImages();

        // Initialize components
        initComponents();

        // Setup key bindings
        setupKeyBindings();

        // Setup mouse listeners
        setupMouseListeners();

        // Add game state listener
        viewModel.addGameStateListener(new GameStateListener() {
            @Override
            public void onGameStateChanged() {
                updateUI();
                gamePanel.repaint();
            }

            @Override
            public void onGameOver() {
                handleGameOver();
                gamePanel.repaint();
            }

            @Override
            public void onGamePaused(boolean paused) {
                updatePauseLabel(paused);
                gamePanel.repaint();
            }
        });


        // START GAME LOOP
        viewModel.startGameLoop();

        // Start UI update timer
        startUIUpdateTimer();

        // Start background animation
        startBackgroundAnimation();

        setVisible(true);
    }

 
/* 
    Configure the main game window properties.
    This sets up a fullscreen, undecorated JFrame for the game.
 */
    private void setupFrame() {
        setTitle("Hide and Seek The Challenge - Game");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

/*  
    Loads all game images from the assets folder.
    If any image fails to load, creates a fallback colored image as a placeholder.
 */
    private void loadImages() {
        try {
            // Load player, alien, rock, and bullet images from assets
            playerImg = new ImageIcon("assets/player.png").getImage();
            alienImg = new ImageIcon("assets/alien.png").getImage();
            rockImg = new ImageIcon("assets/rock.png").getImage();
            bulletPlayerImg = new ImageIcon("assets/bullet_player.png").getImage();
            bulletAlienImg = new ImageIcon("assets/bullet_alien.png").getImage();
        } catch (Exception e) {
            // If loading fails, create simple colored rectangles as placeholders
            playerImg = createColoredImage(Color.GREEN, 40, 60);
            alienImg = createColoredImage(Color.RED, 40, 40);
            rockImg = createColoredImage(Color.GRAY, 60, 40);
            bulletPlayerImg = createColoredImage(Color.YELLOW, 5, 10);
            bulletAlienImg = createColoredImage(Color.ORANGE, 5, 10);
        }
    }


/*  
    Sets up all mouse-related event listeners for the game.
    Handles aiming, shooting.
 */
    private void setupMouseListeners() {
        System.out.println("Setting up mouse listeners...");

        //the game panel can receive mouse events
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();

        // Mouse motion listener for aiming
        gamePanel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                // Only update if aiming is enabled and game is active
                if (mouseAimingEnabled && !viewModel.isGameOver() && !viewModel.isPaused()) {
                    mouseX = e.getX();
                    mouseY = e.getY();

                    System.out.println("Mouse moved to: " + mouseX + ", " + mouseY);

                    // Update shooting direction
                    viewModel.setShootDirection(mouseX, mouseY);
                    viewModel.setShowTarget(true);

                    // Update mouse position di GamePanel jika perlu
                    if (gamePanel instanceof GamePanel) {
                        // Jika GamePanel punya method untuk update mouse position
                        gamePanel.repaint();
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                // Update aiming while dragging
                if (mouseAimingEnabled && !viewModel.isGameOver() && !viewModel.isPaused()) {
                    mouseX = e.getX();
                    mouseY = e.getY();
                    viewModel.setShootDirection(mouseX, mouseY);
                    gamePanel.repaint();
                }
            }
        });

        // Mouse click untuk shooting
        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Only respond if aiming is enabled and game is active
                if (mouseAimingEnabled && !viewModel.isGameOver() && !viewModel.isPaused()) {
                    if (e.getButton() == MouseEvent.BUTTON1) { // Left click
                        mousePressed = true;
                        mouseX = e.getX();
                        mouseY = e.getY();

                        // Shoot at mouse position
                        viewModel.shootAtTarget(mouseX, mouseY);

                        // Play sound
                        AudioPlayer.playSFX("assets/audio/shoot.wav");

                        System.out.println("After shooting - Remaining Bullets: " + viewModel.getRemainingBullets());
                        System.out.println("=== END MOUSE CLICK ===");

                        // Refresh the GamePanel
                        gamePanel.repaint();
                    }
                } else {
                    // Ignore clicks if the game is over, paused, or aiming is disabled
                    System.out.println("Mouse click ignored - GameOver: " + viewModel.isGameOver() +
                            ", Paused: " + viewModel.isPaused() +
                            ", AimingEnabled: " + mouseAimingEnabled);
                }
            }

            @Override
            // Reset mousePressed flag on release
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    mousePressed = false;
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                System.out.println("Mouse entered game panel");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                System.out.println("Mouse exited game panel");
            }
        });

        //Add mouse listener to the JFrame for debugging
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                System.out.println("FRAME Mouse click at: " + e.getX() + ", " + e.getY());
            }
        });
    }


/* 
   Creates a simple colored image with a black border.
   This is used as a fallback when the actual image cannot be loaded.
 */
    private Image createColoredImage(Color color, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(color);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(0, 0, width - 1, height - 1);
        g2d.dispose();
        return img;
    }


/* 
   Start a simple background animation using a Swing Timer.
   This creates a "moving stars" effect in the game panel.
*/
    private void startBackgroundAnimation() {
        Timer animationTimer = new Timer(30, e -> {
            starOffset = (starOffset + 1) % 1000;
            gamePanel.repaint();
        });
        animationTimer.start();
    }

  
/* 
   Initialize and layout all main UI components of the game.
*/
    private void initComponents() {
        // Use BorderLayout for the main frame
        setLayout(new BorderLayout());

        // Panel at the top to display score, missed bullets, remaining bullets, and pause status
        JPanel infoPanel = new JPanel(new GridLayout(1, 4));
        infoPanel.setBackground(Color.BLACK);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

         // Create labels with styled text
        scoreLabel = createStyledLabel("Skor: " + viewModel.getScore(), Color.YELLOW);
        missedLabel = createStyledLabel("Meleset: " + viewModel.getMissedBullets(), Color.ORANGE);
        bulletsLabel = createStyledLabel("Peluru: " + viewModel.getRemainingBullets(), Color.CYAN);
        pauseLabel = createStyledLabel("PAUSE: P", Color.WHITE);

         // Add labels to info panel
        infoPanel.add(scoreLabel);
        infoPanel.add(missedLabel);
        infoPanel.add(bulletsLabel);
        infoPanel.add(pauseLabel);

        // Add info panel to the top of the frame
        add(infoPanel, BorderLayout.NORTH);

        // Game panel
        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setBackground(Color.BLACK);
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Styled HTML label for controls instructions
        JLabel controlLabel = new JLabel(
                "<html><font color='yellow'>Controls: </font>" +
                        "<font color='white'>Arrow Keys = Move | SPACE = Shoot | P = Pause | ESC = Menu</font></html>");
        controlLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        controlPanel.add(controlLabel);

        // Add control panel to the bottom of the frame
        add(controlPanel, BorderLayout.SOUTH);
    }


/*
    Create a JLabel with a specific text and color, styled consistently for the game UI.
*/
    private JLabel createStyledLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(color);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

/*  
    Start a timer to periodically update the UI labels (score, bullets, missed).
    The timer fires every 33 milliseconds (~30 FPS) to keep the UI responsive.
*/

    private void startUIUpdateTimer() {
        Timer uiTimer = new Timer(33, e -> updateUI());
        uiTimer.start();
    }

/*  
    Update the game UI labels (score, missed bullets, remaining bullets) and play sound effects.
    Called periodically by a Swing Timer to keep the interface in sync with the game state.
*/
    private void updateUI() {
        // Update score and missed bullets labels
        scoreLabel.setText("Skor: " + viewModel.getScore());
        missedLabel.setText("Meleset: " + viewModel.getMissedBullets());

        // Get the remaining bullets for the player
        int bullets = viewModel.getRemainingBullets();

        // Count current alien bullets on screen
        int currentAlienBullets = 0;
        for (GameObjectView obj : viewModel.getGameObjects()) {
            if ("alienBullet".equals(obj.type)) {
                currentAlienBullets++;
            }
        }

        // Play laser sound if a new alien bullet has appeared
        if (currentAlienBullets > lastAlienBulletCount) {
            AudioPlayer.playSFX("assets/audio/laser.wav");
        }
        lastAlienBulletCount = currentAlienBullets;

        // Update bullets label with color warning
        if (bullets <= 0) {
            bulletsLabel.setForeground(Color.RED);
            bulletsLabel.setText("Peluru: 0 (Tunggu alien menembak!)");
        } else if (bullets < 5) {
            bulletsLabel.setForeground(Color.ORANGE);
            bulletsLabel.setText("Peluru: " + bullets);
        } else {
            bulletsLabel.setForeground(Color.CYAN);
            bulletsLabel.setText("Peluru: " + bullets);
        }
    }

/*
   Update the pause label on the UI based on the game's paused state.
*/
    private void updatePauseLabel(boolean paused) {
        if (paused) {
            pauseLabel.setForeground(Color.RED);
            pauseLabel.setText("PAUSED");
        } else {
            pauseLabel.setForeground(Color.WHITE);
            pauseLabel.setText("PAUSE: P");
        }
    }

/*  
    Handle the game over state.
    Ensures that the game over process is executed only once.
*/
    private void handleGameOver() {
        if (!gameOverHandled) {
            gameOverHandled = true;
            // Save current game data (score, bullets)
            viewModel.saveGameData();
            SwingUtilities.invokeLater(() -> showGameOverDialog());
        }
    }

/*  
    Display the Game Over dialog and handle user choice.
    Stops the game loop and prompts the player to restart or return to the main menu.
*/
    private void showGameOverDialog() {
        // Stop the game loop and any ongoing game processes
        viewModel.stopGame();

        // Show a confirmation dialog with final game stats
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Game Over!\nSkor Akhir: " + viewModel.getScore() +
                        "\nPeluru Meleset: " + viewModel.getMissedBullets() +
                        "\nPeluru Tersisa: " + viewModel.getRemainingBullets() +
                        "\n\nMain lagi?",
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            // Restart the game with the same remaining bullets
            String username = viewModel.getUsername();
            int currentBullets = viewModel.getRemainingBullets();
            dispose();
            new GameView(username, currentBullets);
        } else {
            // Return to main menu if player chooses "No"
            returnToMainMenu();
        }
    }

/*  
    Setup all key bindings and key listeners for the game.
    Handles movement, shooting, aiming, rotation, pause, menu, and diagonal movement.
*/

    private void setupKeyBindings() {

    InputMap inputMap = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    ActionMap actionMap = gamePanel.getActionMap();

    inputMap.clear();
    
    // ================== ARROW KEYS MOVEMENT ==================
    
    // UP Arrow
    inputMap.put(KeyStroke.getKeyStroke("UP"), "MOVE_UP");
    actionMap.put("MOVE_UP", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("UP pressed");
            viewModel.movePlayer(0, -15);
        }
    });

    // DOWN Arrow
    inputMap.put(KeyStroke.getKeyStroke("DOWN"), "MOVE_DOWN");
    actionMap.put("MOVE_DOWN", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("DOWN pressed");
            viewModel.movePlayer(0, 15);
        }
    });

    // LEFT Arrow
    inputMap.put(KeyStroke.getKeyStroke("LEFT"), "MOVE_LEFT");
    actionMap.put("MOVE_LEFT", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("LEFT pressed");
            viewModel.movePlayer(-15, 0);
        }
    });

    // RIGHT Arrow
    inputMap.put(KeyStroke.getKeyStroke("RIGHT"), "MOVE_RIGHT");
    actionMap.put("MOVE_RIGHT", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("RIGHT pressed");
            viewModel.movePlayer(15, 0);
        }
    });

    // ================== WASD KEYS MOVEMENT ==================
    
    // W = UP
    inputMap.put(KeyStroke.getKeyStroke("W"), "MOVE_W");
    actionMap.put("MOVE_W", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("W pressed");
            viewModel.movePlayer(0, -15);
        }
    });

    // A = LEFT
    inputMap.put(KeyStroke.getKeyStroke("A"), "MOVE_A");
    actionMap.put("MOVE_A", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("A pressed");
            viewModel.movePlayer(-15, 0);
        }
    });

    // S = DOWN
    inputMap.put(KeyStroke.getKeyStroke("S"), "MOVE_S");
    actionMap.put("MOVE_S", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("S pressed");
            viewModel.movePlayer(0, 15);
        }
    });

    // D = RIGHT
    inputMap.put(KeyStroke.getKeyStroke("D"), "MOVE_D");
    actionMap.put("MOVE_D", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("D pressed");
            viewModel.movePlayer(15, 0);
        }
    });

    // ================== SHOOTING ==================
    
    // SPACE = Shoot
    inputMap.put(KeyStroke.getKeyStroke("SPACE"), "SHOOT");
    actionMap.put("SHOOT", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("SPACE pressed - SHOOTING");
            viewModel.shootPlayerBullet();
            AudioPlayer.playSFX("assets/audio/shoot.wav");
        }
    });

    // ================== AIMING/ROTATION ==================
    
    // Q = Rotate Left
    inputMap.put(KeyStroke.getKeyStroke("Q"), "ROTATE_LEFT");
    actionMap.put("ROTATE_LEFT", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("Q pressed - Rotate left");
            double currentAngle = viewModel.getShootAngleDegrees();
            viewModel.setShootAngle(currentAngle - 15);
            gamePanel.repaint();
        }
    });

    // E = Rotate Right
    inputMap.put(KeyStroke.getKeyStroke("E"), "ROTATE_RIGHT");
    actionMap.put("ROTATE_RIGHT", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("E pressed - Rotate right");
            double currentAngle = viewModel.getShootAngleDegrees();
            viewModel.setShootAngle(currentAngle + 15);
            gamePanel.repaint();
        }
    });

    // R = Reset Angle
    inputMap.put(KeyStroke.getKeyStroke("R"), "RESET_ANGLE");
    actionMap.put("RESET_ANGLE", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("R pressed - Reset angle");
            viewModel.setShootAngle(90);
            gamePanel.repaint();
        }
    });

    // ================== GAME CONTROLS ==================
    
    // P = Pause/Unpause
    inputMap.put(KeyStroke.getKeyStroke("P"), "PAUSE");
    actionMap.put("PAUSE", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("P pressed - Toggle pause");
            viewModel.togglePause();
        }
    });

    // ESCAPE = Return to Menu
    inputMap.put(KeyStroke.getKeyStroke("ESCAPE"), "MENU");
    actionMap.put("MENU", new AbstractAction() {
        public void actionPerformed(ActionEvent e) {
            System.out.println("ESC pressed - Return to menu");
            returnToMainMenu();
        }
    });
    
    // ================== DIAGONAL MOVEMENT SUPPORT ==================
    // Untuk kombinasi tombol (W+A, W+D, S+A, S+D) kita bisa gunakan KeyListener
    
    // Tambahkan KeyListener untuk multiple key press
    gamePanel.addKeyListener(new KeyAdapter() {
        private boolean wPressed = false;
        private boolean aPressed = false;
        private boolean sPressed = false;
        private boolean dPressed = false;
        
        @Override
        public void keyPressed(KeyEvent e) {
            int keyCode = e.getKeyCode();
            
            switch (keyCode) {
                case KeyEvent.VK_W:
                    wPressed = true;
                    break;
                case KeyEvent.VK_A:
                    aPressed = true;
                    break;
                case KeyEvent.VK_S:
                    sPressed = true;
                    break;
                case KeyEvent.VK_D:
                    dPressed = true;
                    break;
            }
            
            // Handle diagonal movement
            handleDiagonalMovement();
        }
        
        @Override
        public void keyReleased(KeyEvent e) {
            int keyCode = e.getKeyCode();
            
            switch (keyCode) {
                case KeyEvent.VK_W:
                    wPressed = false;
                    break;
                case KeyEvent.VK_A:
                    aPressed = false;
                    break;
                case KeyEvent.VK_S:
                    sPressed = false;
                    break;
                case KeyEvent.VK_D:
                    dPressed = false;
                    break;
            }
            
            handleDiagonalMovement();
        }
        
        private void handleDiagonalMovement() {
            int dx = 0;
            int dy = 0;
            
            if (wPressed) dy -= 15;
            if (sPressed) dy += 15;
            if (aPressed) dx -= 15;
            if (dPressed) dx += 15;
            
            // Normalize diagonal speed
            if (dx != 0 && dy != 0) {
                dx = (int)(dx * 0.707); // 0.707 = 1/√2
                dy = (int)(dy * 0.707);
            }
            
            if (dx != 0 || dy != 0) {
                viewModel.movePlayer(dx, dy);
            }
        }
    });
    
    // Pastikan gamePanel bisa menerima key events
    gamePanel.setFocusable(true);
    gamePanel.requestFocusInWindow();
    
    // Debug: print semua registered keystrokes
    System.out.println("=== Registered Key Bindings ===");
    KeyStroke[] keys = inputMap.allKeys();
    if (keys != null) {
        for (KeyStroke ks : keys) {
            System.out.println("Key: " + ks.toString() + " -> " + inputMap.get(ks));
        }
    }
    System.out.println("================================");
}

/*  
    Stops the current game, saves the game data, closes the game window,
    and returns the player to the main menu.
 */
    private void returnToMainMenu() {
        viewModel.saveGameData();
        viewModel.stopGame();
        dispose();
        new MainMenuView();
    }

/*
    Inner GamePanel class responsible for rendering the game
*/
    class GamePanel extends JPanel {

        //constructor
        public GamePanel() {
            setBackground(Color.BLACK);
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            drawBackground(g2d);
            drawGameObjects(g2d);
            drawPlayer(g2d);
            drawAimingLine(g2d);
            drawStatusOverlay(g2d);
        }

        // Draws the aiming line and crosshair from player to mouse cursor
        private void drawAimingLine(Graphics2D g2d) {

            if (mouseAimingEnabled && !viewModel.isGameOver() && !viewModel.isPaused()) {
                GameObjectView player = viewModel.getPlayerObject();
                int playerCenterX = player.x + player.width / 2;
                int playerCenterY = player.y + player.height / 2;

                // Draw a semi-transparent yellow line from player to mouse
                g2d.setColor(new Color(255, 255, 0, 150)); // Kuning transparan
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(playerCenterX, playerCenterY, mouseX, mouseY);

                // Draw a red target circle at mouse position
                g2d.setColor(Color.RED);
                g2d.fillOval(mouseX - 5, mouseY - 5, 10, 10);
                g2d.setColor(Color.WHITE);
                g2d.drawOval(mouseX - 5, mouseY - 5, 10, 10);

                // Draw crosshair lines
                g2d.drawLine(mouseX - 8, mouseY, mouseX + 8, mouseY);
                g2d.drawLine(mouseX, mouseY - 8, mouseX, mouseY + 8);
            }
        }

        // Draw background elements: space, stars, ground
        private void drawBackground(Graphics2D g2d) {
            // Background space
            g2d.setColor(new Color(0, 0, 30));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // Stars
            g2d.setColor(Color.WHITE);
            for (int i = 0; i < 100; i++) {
                int x = (i * 37 + starOffset) % getWidth();
                int y = (i * 23 + starOffset) % getHeight();
                g2d.fillOval(x, y, 2, 2);
            }

            // Ground
            g2d.setColor(new Color(50, 30, 10));
            g2d.fillRect(0, getHeight() - 50, getWidth(), 50);
        }

        // Draw all game objects except player (aliens, bullets, rocks)
        private void drawGameObjects(Graphics2D g2d) {
            List<GameObjectView> objects = viewModel.getGameObjects();

            for (GameObjectView obj : objects) {
                if (obj.type.equals("player"))
                    continue;

                Image img = null;

                switch (obj.type) {
                    case "alien":
                        img = alienImg;
                        break;
                    case "playerBullet":
                        img = bulletPlayerImg;
                        break;
                    case "alienBullet":
                        img = bulletAlienImg;
                        break;
                    case "rock":
                        img = rockImg;
                        break;
                }

                if (img != null) {
                    g2d.drawImage(img, obj.x, obj.y, obj.width, obj.height, null);
                } else {
                    switch (obj.type) {
                        case "alien":
                            g2d.setColor(Color.RED);
                            g2d.fillOval(obj.x, obj.y, obj.width, obj.height);
                            break;
                        case "playerBullet":
                            g2d.setColor(Color.YELLOW);
                            g2d.fillRect(obj.x, obj.y, obj.width, obj.height);
                            break;
                        case "alienBullet":
                            g2d.setColor(Color.ORANGE);
                            g2d.fillRect(obj.x, obj.y, obj.width, obj.height);
                            break;
                        case "rock":
                            g2d.setColor(Color.GRAY);
                            g2d.fillRect(obj.x, obj.y, obj.width, obj.height);
                            break;
                    }
                }
            }
        }

        // Draw the player character
        private void drawPlayer(Graphics2D g2d) {
            GameObjectView player = viewModel.getPlayerObject();

            if (playerImg != null) {
                g2d.drawImage(playerImg, player.x, player.y,
                        player.width, player.height, null);
            } else {
                g2d.setColor(Color.GREEN);
                g2d.fillRect(player.x, player.y, player.width, player.height);
            }
        }

        // Draw overlay for "PAUSED" or "GAME OVER"
        private void drawStatusOverlay(Graphics2D g2d) {
            if (viewModel.isGameOver()) {
                g2d.setColor(new Color(0, 0, 0, 180));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(Color.RED);
                g2d.setFont(new Font("Arial", Font.BOLD, 48));
                String text = "GAME OVER";
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = getHeight() / 2;
                g2d.drawString(text, x, y);
            }

            if (viewModel.isPaused()) {
                g2d.setColor(new Color(0, 0, 0, 150));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(Color.YELLOW);
                g2d.setFont(new Font("Arial", Font.BOLD, 48));
                String text = "PAUSED";
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = getHeight() / 2;
                g2d.drawString(text, x, y);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GameView("Player1", 50);
        });
    }

}


/*
kREDIT ASSETS

player bullet - https://pin.it/3R7BMmM1E
alien bullet - https://pin.it/XNo1VFoTs
player - https://pin.it/1rkzeULHU
alien - https://pin.it/2uo9zNox6
background - https://pin.it/42Vih4P2H
rock - https://pin.it/5ZVX2gXLt
audio - https://pixabay.com/sound-effects/
*/
