package qtouch.net;

import javax.swing.*;
import qtouch.QTouchGUI;
import qtouch.QTouchSplash;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class QTOUCHClient extends JFrame {

	private static final long serialVersionUID = 1L;
	private JTextField userField, serverField, portField;
	private JTextArea logArea;
	private JButton connectBtn, endBtn, newGameBtn, sendGameBtn, receiveGameBtn, runGameBtn;
	private Socket socket;
	private BufferedReader in;
	private PrintWriter out;
	private int clientId;
	private String currentGame = "";
	private String loggedUser;

    public QTOUCHClient() {
        initializeUI();
    }
	
	public QTOUCHClient(String username) {
	    this.loggedUser = username;
	    initializeUI();
	}

    private void initializeUI() {
        setTitle("QTOUCH Client");
        setSize(600, 500);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel banner = new JLabel();
        banner.setHorizontalAlignment(SwingConstants.CENTER);
        
        ImageIcon icon = new ImageIcon("images/QTouchClient.jpg");
        banner.setIcon(icon);
        
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        // Set user field based on whether loggedUser exists
        if (loggedUser != null && !loggedUser.isBlank()) {
            userField = new JTextField(loggedUser, 15);
            userField.setEditable(false);
        } else {
            userField = new JTextField(" ", 15);
        }
        
        serverField = new JTextField("localhost", 8);
        portField = new JTextField("12345", 5);
    
        connectBtn = new JButton("Connect");
        endBtn = new JButton("End");
        newGameBtn = new JButton("New Game");
        sendGameBtn = new JButton("Send Game");
        receiveGameBtn = new JButton("Receive Game");
        runGameBtn = new JButton("Run Game");
        
        // Disable send/receive if logged in
        if (loggedUser != null && !loggedUser.isBlank()) {
            sendGameBtn.setEnabled(false);
            receiveGameBtn.setEnabled(false);
        }

        panel.add(new JLabel("User:"));
        panel.add(userField);
        panel.add(new JLabel("Server:"));
        panel.add(serverField);
        panel.add(new JLabel("Port:"));
        panel.add(portField);
        
        panel.add(connectBtn);
        panel.add(endBtn);
        panel.add(newGameBtn);
        panel.add(sendGameBtn);
        panel.add(receiveGameBtn);
        panel.add(runGameBtn);
        
        // Actions
        connectBtn.addActionListener(e -> connectToServer());
        endBtn.addActionListener(e -> endConnection());
        
        newGameBtn.addActionListener(e -> {
            QTouchSplash splash = new QTouchSplash();
            splash.showSplash();
            
            // Pass callback that updates currentGame
            SwingUtilities.invokeLater(() -> {
                new QTouchGUI(gameData -> {
                    this.currentGame = gameData;
                    logArea.append("✅ Game state updated automatically.\n");
                });
            });
            
            sendGameBtn.setEnabled(true);
            receiveGameBtn.setEnabled(true);
        });

        runGameBtn.addActionListener(e -> {
            QTouchSplash splash = new QTouchSplash();
            splash.showSplash();
            
            SwingUtilities.invokeLater(() -> {
                new QTouchGUI(gameData -> {
                    this.currentGame = gameData;
                    logArea.append("✅ Game state updated automatically.\n");
                });
            });
        });
        
        sendGameBtn.addActionListener(e -> {
            if (out == null) {
                logArea.append("❌ Not connected.\n");
                return;
            }
            if (currentGame == null || currentGame.isEmpty()) {
                logArea.append("❌ No game to send. Create a new game first.\n");
                return;
            }
            out.println(clientId + "#P1#" + currentGame);
            logArea.append("📤 Sent game to server.\n");
        });
        
        receiveGameBtn.addActionListener(e -> {
            if (out == null) {
                logArea.append("❌ Not connected.\n");
                return;
            }
            out.println(clientId + "#P2");
            logArea.append("📥 Requested saved game from server.\n");
        });
        
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setPreferredSize(new Dimension(450, 150));
        
        add(panel, BorderLayout.CENTER);
        add(banner, BorderLayout.NORTH);
        add(scroll, BorderLayout.SOUTH);
        
        setVisible(true);
    }

    private void endConnection() {
    	try {
    		if (out != null) {
    			out.println(clientId + "#P0");
    		}
    		logArea.append("🔌 Connection closed.\n");
    		if (socket != null) socket.close(); 
			dispose();
			System.exit(0);
    	} catch (Exception ex) {
    		logArea.append("❌ Error closing connection.\n");
    	}
	}

	private void connectToServer() {
        try {
        	String host = serverField.getText().trim();
        	int port = Integer.parseInt(portField.getText().trim());
        	
        	socket = new Socket(host, port);
        	in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // First message from server is clientId
            String idMsg = in.readLine();
            clientId = Integer.parseInt(idMsg);
            logArea.append("🔗 Connected to server. Assigned Client ID: " + clientId + "\n");

            // Start listening thread
            new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        logArea.append("📨 Server: " + line + "\n");
                        String[] parts = line.split("#", 2);
                        if (parts.length == 2) {
                            String payload = parts[1];
                            currentGame = payload;
                            logArea.append("💾 Loaded game from server\n");
                        }
                    }
                } catch (IOException ex) {
                    logArea.append("⚠️ Disconnected from server.\n");
                }
            }).start();

        } catch (Exception ex) {
            logArea.append("❌ Error connecting to server.\n");
        }
    }

	public void updateCurrentGame(String gameData) {
	    this.currentGame = gameData;
	    logArea.append("Game updated in client.\n");
	}

	public static void main(String[] args) {
        SwingUtilities.invokeLater(QTOUCHClient::new);
    }
}