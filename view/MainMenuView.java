package view;

/*======================================================================================
   + Filename  : MainMenuView.java
   + Programmer: Nadzalla Diva Asmara Sutedja
   + Date      : 2025-18-10
   + Email     : nadzallad@upi.edu
   + Description: This class is responsible for:
                   * Displaying the main menu UI
                   * Showing player statistics in a table
                   * Handling user interactions (Play, Quit, username input)
                   * Requesting data from the ViewModel (ProsesMainMenu)

                    This class does NOT access the database directly for reading data.
                     All data retrieval is handled by the ViewModel.

=======================================================================================*/

// ===================== APPLICATION LAYER =====================

// Handles main menu logic and database data retrieval
import viewModel.ProsesMainMenu;

// Plays background music and sound effects
import util.AudioPlayer;

// ===================== SWING CORE =====================

// Main window container for Swing applications
import javax.swing.JFrame;

// Utility class for running UI code on the Event Dispatch Thread (EDT)
import javax.swing.SwingUtilities;

// Dialog utilities for showing messages, warnings, and confirmations
import javax.swing.JOptionPane;

// ===================== SWING COMPONENTS =====================

// Base container for grouping UI components
import javax.swing.JPanel;

// Displays text labels
import javax.swing.JLabel;

// Clickable button component
import javax.swing.JButton;

// Displays tabular data
import javax.swing.JTable;

// Single-line text input field
import javax.swing.JTextField;

// Provides scrollable view for components (used for JTable)
import javax.swing.JScrollPane;

// Utility class for creating borders
import javax.swing.BorderFactory;

// Invisible component for spacing (used in BoxLayout)
import javax.swing.Box;

// Layout manager that arranges components vertically or horizontally
import javax.swing.BoxLayout;

// Alignment constants for Swing components
import javax.swing.SwingConstants;

// ===================== TABLE MODEL =====================

// Data model for JTable
import javax.swing.table.DefaultTableModel;

// ===================== AWT GRAPHICS =====================

// Base class for all drawing operations
import java.awt.Graphics;

// Advanced 2D drawing API (shapes, text, gradients, strokes)
import java.awt.Graphics2D;

// Represents images such as background images
import java.awt.Image;

// Defines colors used in UI rendering
import java.awt.Color;

// Represents fonts used to draw text
import java.awt.Font;

// Provides font measurement information
import java.awt.FontMetrics;

// ===================== AWT LAYOUT =====================

// Layout manager that arranges components in five regions
import java.awt.BorderLayout;

// Layout manager that arranges components in a row
import java.awt.FlowLayout;

// Represents width and height values
import java.awt.Dimension;

// ===================== AWT UI UTILITIES =====================

// Used to change mouse cursor appearance
import java.awt.Cursor;

// Used to draw smooth color transitions (gradients)
import java.awt.GradientPaint;

// Defines line thickness and stroke style
import java.awt.BasicStroke;

import javax.swing.ImageIcon;
// ===================== EVENT HANDLING =====================

// Represents an action event (e.g., button click)
import java.awt.event.ActionEvent;

/* 
   It is responsible for displaying the main menu interface
   and showing player data provided by the ViewModel.
*/
public class MainMenuView extends JFrame {

    private ProsesMainMenu prosesMainMenu;
    private JTable dataTable;
    private Image backgroundImage;

    // Thread for background animation
    private Thread animationThread;
    private boolean animating = true;
    private int animationOffset = 0;

    /*
     * Constructor of MainMenuView.
     * Initializes the ViewModel, plays background music,
     * configures the window settings, builds the UI,
     * loads player data, and starts the background animation.
     */
    public MainMenuView() {
        prosesMainMenu = new ProsesMainMenu();
        AudioPlayer.playBGM("assets/audio/GuitarRock_-_Ambient_Space.wav");

        setTitle("HIDE AND SEEK THE CHALLENGE");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        loadImages();
        setupUI();
        tampil();
        startBackgroundAnimation();
        setVisible(true);
    }

    /*
     * Retrieves player data from the ViewModel and displays it in the table.
     */
    private void tampil() {
        prosesMainMenu.prosesMainMenu();

        // Update table dengan data
        DefaultTableModel model = (DefaultTableModel) dataTable.getModel();
        model.setRowCount(0); // Clear existing data

        for (int i = 0; i < prosesMainMenu.getSize(); i++) {
            Object[] row = {
                    prosesMainMenu.getUsername(i),
                    prosesMainMenu.getScore(i),
                    prosesMainMenu.getBulletMissed(i),
                    prosesMainMenu.getBulletLeft(i)
            };
            model.addRow(row);
        }

        // Tampilkan di console juga
        System.out.println("Data dari database:");
        System.out.println("Total players: " + prosesMainMenu.getSize());
    }

    /*
     * Loads image resources used in the main menu,
     */
    private void loadImages() {
        try {
            backgroundImage = new ImageIcon("assets/background.png").getImage();

        } catch (Exception e) {
            System.out.println("Error loading images: " + e.getMessage());
        }
    }

    /*
     * Starts a background thread to animate the menu background.
     * The animation updates the offset and repaints the screen
     * at a fixed time interval.
     */
    private void startBackgroundAnimation() {
        animationThread = new Thread(() -> {
            while (animating) {
                animationOffset = (animationOffset + 1) % 100;
                repaint();

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        animationThread.start();
    }

    /*
     * Builds and arranges all user components of the main menu.
     * This method is responsible only for UI creation and layout,
     * including the animated background, title, input field,
     * player statistics table, buttons, and footer.
     */
    private void setupUI() {
        // background panel with custom painting and animation
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Draw animated background
                if (backgroundImage != null) {
                    // Apply scrolling effect
                    int offset = animationOffset % getHeight();
                    g2d.drawImage(backgroundImage, 0, offset, getWidth(), getHeight(), null);
                    g2d.drawImage(backgroundImage, 0, offset - getHeight(), getWidth(), getHeight(), null);
                } else {
                    // Fallback gradient background
                    GradientPaint gradient = new GradientPaint(
                            0, 0, new Color(0, 0, 50),
                            getWidth(), getHeight(), new Color(0, 0, 80));
                    g2d.setPaint(gradient);
                    g2d.fillRect(0, 0, getWidth(), getHeight());

                    // Draw stars
                    g2d.setColor(Color.WHITE);
                    for (int i = 0; i < 100; i++) {
                        int x = (i * 37 + animationOffset) % getWidth();
                        int y = (i * 23 + animationOffset * 2) % getHeight();
                        g2d.fillOval(x, y, 2, 2);
                    }
                }

                // Animated title
                Color[] titleColors = { Color.YELLOW, Color.CYAN, Color.ORANGE, Color.GREEN };
                Color titleColor = titleColors[(animationOffset / 10) % titleColors.length];

                g2d.setColor(titleColor);
                g2d.setFont(new Font("Arial", Font.BOLD, 48));

                String title = "HIDE AND SEEK THE CHALLENGE";
                FontMetrics fm = g2d.getFontMetrics();
                int titleX = (getWidth() - fm.stringWidth(title)) / 2;
                g2d.drawString(title, titleX, 100);

                // Drop shadow effect
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(title, titleX + 2, 102);
            }
        };

        backgroundPanel.setLayout(new BorderLayout());

        // Main content panel - semua komponen di tengah
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(120, 100, 100, 100));

        // Panel untuk input username
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        usernamePanel.setOpaque(false);

        JLabel usernameLabel = new JLabel("Enter Username:");
        usernameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        usernameLabel.setForeground(Color.YELLOW);
        usernamePanel.add(usernameLabel);

        JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameField.setBackground(new Color(0, 0, 0, 200));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.YELLOW);
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.YELLOW, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        usernamePanel.add(usernameField);

        // Panel untuk tabel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);

        // Table untuk data player
        String[] columnNames = { "Username", "Score", "Bullets Missed", "Bullets Left" };
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        dataTable = new JTable(tableModel);
        dataTable.setFont(new Font("Arial", Font.PLAIN, 14));
        dataTable.setRowHeight(30);
        dataTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        dataTable.setForeground(Color.WHITE);
        dataTable.setBackground(new Color(0, 0, 0, 150));
        dataTable.setOpaque(false);
        dataTable.setSelectionBackground(new Color(255, 255, 255, 100));
        dataTable.setSelectionForeground(Color.YELLOW);
        dataTable.setGridColor(new Color(255, 255, 255, 50));

        // Style table header
        dataTable.getTableHeader().setBackground(new Color(0, 0, 0, 200));
        dataTable.getTableHeader().setForeground(Color.YELLOW);

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.YELLOW, 2),
                "PLAYER STATISTICS",
                0, 0,
                new Font("Arial", Font.BOLD, 16),
                Color.YELLOW));
        scrollPane.setPreferredSize(new Dimension(600, 300));

        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Panel untuk tombol-tombol
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        // Play Button
        JButton playButton = createButton("PLAY", new Color(0, 180, 0));
        playButton.addActionListener((ActionEvent e) -> {
            handlePlayButtonClick(usernameField.getText().trim());
        });

        // Quit Button
        JButton quitButton = createButton("QUIT", new Color(200, 0, 0));
        quitButton.addActionListener((ActionEvent e) -> {
            handleQuitButtonClick();
        });

        buttonPanel.add(playButton);
        buttonPanel.add(quitButton);

        // Tambahkan semua komponen ke centerPanel secara berurutan
        centerPanel.add(usernamePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(tablePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(buttonPanel);

        backgroundPanel.add(centerPanel, BorderLayout.CENTER);

        // Footer
        JLabel footerLabel = new JLabel(
                "© 2025 Hide & Seek The Challenge | Use Arrow Keys to Move | SPACE to Pause Game | ESC to Quit");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        footerLabel.setForeground(Color.LIGHT_GRAY);
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        footerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        backgroundPanel.add(footerLabel, BorderLayout.SOUTH);

        add(backgroundPanel);
    }

    /*
     * method to handle Play button click action
     */
    private void handlePlayButtonClick(String username) {

        // validate user input
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a username!",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean userExists = false;
        int bullets = 0;

        //check if the user already exist 
        for (int i = 0; i < prosesMainMenu.getSize(); i++) {
            if (prosesMainMenu.getUsername(i).equals(username)) {
                userExists = true;
                bullets = prosesMainMenu.getBulletLeft(i);
            }
        }

        // If the user does not exist, request the ViewModel to create a new user
        if (!userExists) {
            boolean success = prosesMainMenu.createNewUser(username);
            if (!success) {
                JOptionPane.showMessageDialog(this,
                        "Failed to create user",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            bullets = 0;
            tampil(); // refresh tabel
        }

        // Close the current view and open the Game View
        dispose();
        new GameView(username, bullets);
    }

    /*
     * Handles Quit button click action
     * Displays a confirmation dialog and exits the application if confirmed
     */
    private void handleQuitButtonClick() {
        int confirm = JOptionPane.showConfirmDialog(
                MainMenuView.this,
                "Are you sure you want to exit the game?",
                "Exit Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            animating = false;
            if (animationThread != null) {
                animationThread.interrupt();
            }
            System.exit(0);
        }
    }

    /*
     * Creates a custom styled JButton.
     * This method is used to avoid code duplication when creating buttons
     * with the same appearance in the main menu.
     */
    private JButton createButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();

                // Button background with gradient
                GradientPaint gradient = new GradientPaint(
                        0, 0, baseColor,
                        0, getHeight(), baseColor.darker());
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Button border
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);

                // Button text
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), x, y);

                g2d.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(200, 50);
            }
        };

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setToolTipText("Click to " + text.toLowerCase());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setToolTipText(null);
            }
        });

        return button;
    }

    /*
     * Stops the background animation thread and releases all UI resources.
     * This method ensures that the animation is properly terminated
     * before the window is disposed.
     */
    @Override
    public void dispose() {
        animating = false;
        if (animationThread != null) {
            animationThread.interrupt();
        }
        super.dispose();
    }

    /*
     * Starts the application and displays the Main Menu
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenuView());
    }
}