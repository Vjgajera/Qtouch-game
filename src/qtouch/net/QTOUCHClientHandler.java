package qtouch.net;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import qtouch.QTOUCHDBConfig;

public class QTOUCHClientHandler extends Thread {

	private Socket 		 socket;
	private int 		 clientId;
	private QTOUCHServer server;
	private QTOUCHDBConfig db = new QTOUCHDBConfig();

	public QTOUCHClientHandler(Socket socket, int clientId, QTOUCHServer server) {
		// TODO Auto-generated constructor stub
		this.socket  	= socket;
		this.clientId	= clientId;
		this.server 	= server;
	}

	public void run() {
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			PrintWriter out = new PrintWriter(socket.getOutputStream(),true);
			
			String msg;
			
			while ((msg = in.readLine()) != null) {
				server.getLogArea().append("Client " + clientId + ": " + msg + "\n");
				
				String[] parts = msg.split("#");
				
				String protocol = parts[1];
				
				if (protocol.equals("P0")) {
					server.getLogArea().append("Client "+ clientId + " Ended Connection.\n");
					closeConnection();
					break;
				}
				
				else if(protocol.equals("P1")) {
					String gameData = parts[2];
					db.saveGame(clientId, gameData);
					server.getLogArea().append("Game Saved For Client" + clientId + ".\n");
				}
				
				else if(protocol.equals("P2")) {
					String savedGame = db.loadGame(clientId);
	                if (savedGame == null) savedGame = "NO_GAME";

	                out.println(clientId + "#" + savedGame);
	                server.getLogArea().append("Sent Saved game to Client "+ clientId + ".\n");
				}
			}
		} catch (Exception ex) {
			server.getLogArea().append("Client "+ clientId + " disconnectd.\n");
		}
	}

	public void closeConnection() {
		// TODO Auto-generated method stub
		try {
			if (socket != null && !socket.isClosed()) {
				socket.close();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
