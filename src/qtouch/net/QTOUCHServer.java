package qtouch.net;

import javax.swing.*;

import qtouch.QTOUCHDBConfig;

import java.awt.*;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class QTOUCHServer extends JFrame{
	
	private JButton 	 btnStart;
	private JButton	 	 btnCreateDB;
	private JButton 	 btnShowDB;;
	private JButton      btnEnd;
	private JButton      btnFinalize;
	private JTextArea    logArea;
	private JTextField   portField;
	private ServerSocket serverSocket;
	private boolean isRunning = false;
	private int clientCounter = 0;
	private java.util.List<QTOUCHClientHandler> clientHandlers = new java.util.ArrayList<>();

	@SuppressWarnings("unused")
	public QTOUCHServer () {
		
		setTitle("QOTUCH Server");
		setSize(550,450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        JLabel banner = new JLabel();
        banner.setHorizontalAlignment(SwingConstants.CENTER);
        
        ImageIcon icon = new ImageIcon("images/QTouchServer.jpg");
        banner.setIcon(icon);
        
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        panel.add(new JLabel("Port: "));
        portField = new JTextField("12345",5);
        panel.add(portField);
        
        btnStart    = new JButton("Start");
        btnCreateDB = new JButton("Create DB");
        btnShowDB   = new JButton("Show DB");
        btnFinalize = new JButton("Finalize");
        btnEnd      = new JButton("End");
        
		QTOUCHDBConfig db = new QTOUCHDBConfig();

		btnStart.addActionListener(e -> startServer());
		btnCreateDB.addActionListener(e -> {
			db.createTables();
			getLogArea().append("DataBase tables created.\n");
		});
		btnShowDB.addActionListener(e -> {
			String data = db.showAllData();
			getLogArea().append(data+"\n");
		});
		btnFinalize.addActionListener(e -> finalizeClients());
		btnEnd.addActionListener(e -> endServer());
        
        panel.add(btnStart);
        panel.add(btnCreateDB);
        panel.add(btnShowDB);
        panel.add(btnFinalize);
        panel.add(btnEnd);
        
        setLogArea(new JTextArea());
        getLogArea().setEditable(false);
        getLogArea().setLineWrap(true);
        getLogArea().setWrapStyleWord(true);
        
        JScrollPane scroll = new JScrollPane(getLogArea());
        scroll.setPreferredSize(new Dimension(450,150));
        
        add(panel,BorderLayout.CENTER);
        add(banner,BorderLayout.NORTH);
        add(scroll,BorderLayout.SOUTH);
        setVisible(true);

	}
	
	private void startServer() {
		try {
			int port = Integer.parseInt(portField.getText());
			serverSocket = new ServerSocket(port);
			isRunning = true;
			
			getLogArea().append("Server Started on port "+ port +"\n");
			
			new Thread(() -> {
				while(isRunning) {
					try {
						Socket client = serverSocket.accept();
						
						clientCounter++;
						
						int clientId = clientCounter;
						
						getLogArea().append("Client #" + clientId + " connected.\n");
						
	                    PrintWriter out = new PrintWriter(client.getOutputStream(), true);
						out.println(clientId);
						
						QTOUCHClientHandler handler = new QTOUCHClientHandler(client, clientId, this);
						clientHandlers.add(handler);
						handler.start();
						
					} catch (Exception ex) {
						if (isRunning) {
	                        getLogArea().append("Error accepting client.\n");
	                    }
					}
				}
			}).start();
			
		} catch (Exception ex) {
			ex.printStackTrace();
			getLogArea().append("Error Starting Server.\n");
		}
	}
	
	private void endServer() {
		try {
			isRunning = false;
			
			if (serverSocket != null && !serverSocket.isClosed()) {
				serverSocket.close();
			}
			
			getLogArea().append("Server stopped.\n");
			
			dispose();
			
			System.exit(0);
		} catch (Exception e) {
	        getLogArea().append("Error stopping server.\n");
	    }
	}
	
	private void finalizeClients() {
		try {
			isRunning = false;
			
			if (serverSocket != null && !serverSocket.isClosed()) {
				serverSocket.close();
			}
			
			for (QTOUCHClientHandler handler: clientHandlers) {
				handler.closeConnection();
			}
			
			getLogArea().append("All client threads finalized.\n");
			
		} catch (Exception e) {
	        getLogArea().append("Error during finalize.\n");
	    }
	}
	public static void main(String[] args) {
		SwingUtilities.invokeLater(QTOUCHServer::new);
	}

	public JTextArea getLogArea() {
		return logArea;
	}

	public void setLogArea(JTextArea logArea) {
		this.logArea = logArea;
	}
}
