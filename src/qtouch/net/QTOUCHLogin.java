package qtouch.net;

import java.awt.*;
import javax.swing.*;

import qtouch.QTOUCHDBConfig;

public class QTOUCHLogin extends JFrame {

    private static final long serialVersionUID = 1L;

    // UI components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton signUpButton;
    private JButton signInButton;
    private JLabel banner;
    private QTOUCHDBConfig confi;

    public QTOUCHLogin() {
    	confi = new QTOUCHDBConfig();   
    	confi.createTables();           


        setupWindow();
        setupBanner();
        setupForm();
        setupActions();
      
    }

    /** Configure main window */
    private void setupWindow() {
        setTitle("Login System");
        setSize(400, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window
        setLayout(new BorderLayout());
    }

    /** Add banner image at the top */
    private void setupBanner() {
        banner = new JLabel("", SwingConstants.CENTER);

        // Load and resize image
        ImageIcon icon = new ImageIcon("images/logo.png");
        Image resizedImage = icon.getImage().getScaledInstance(230, 150, Image.SCALE_SMOOTH);
        banner.setIcon(new ImageIcon(resizedImage));

        add(banner, BorderLayout.NORTH);
    }

    /** Create login form (username, password, buttons) */
    private void setupForm() {
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 10, 10));

        // Username
        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        // Password
        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        // Empty cell for spacing
        formPanel.add(new JLabel(""));

        // LOGIN
        loginButton = new JButton("Login");
        formPanel.add(loginButton);

        // SIGN IN 
        signInButton = new JButton("Sign In");
        formPanel.add(signInButton);

        // SIGN UP 
        signUpButton = new JButton("Sign Up");
        formPanel.add(signUpButton);

        add(formPanel, BorderLayout.CENTER);
    }

    /** Define button actions */
    private void setupActions() {
        loginButton.addActionListener(e -> handleLogin());
        signUpButton.addActionListener(e -> handleSignUp());
        signInButton.addActionListener(e -> handleLogin());
    }

    /** Handle login logic */
    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        boolean check = confi.validateUser(username, password);

        if (check) {
            JOptionPane.showMessageDialog(this, "Login successful!");
            new QTOUCHClient(username);
            dispose();            // close login window
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.");
        }
    }


    /** Handle sign-up logic (placeholder for now) */
    private void handleSignUp() {
    	 String username = usernameField.getText();
         String password = new String(passwordField.getPassword());
         boolean check = confi.insertUser(username, password);
        
        	    if (check) {
        	        JOptionPane.showMessageDialog(this, "User registered successfully!");
        	       
        	    } else {
        	        JOptionPane.showMessageDialog(this, "Sign-up failed. Username may already exist.");
        	    }
        	
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QTOUCHLogin().setVisible(true));
    }
}