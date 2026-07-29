package qtouch;

import java.sql.*;


/**
 * Database configuration for QTOUCH A6.
 * Handles Users table and Games table.
 */
public class QTOUCHDBConfig {
	
	private static final String DB_URL = "jdbc:sqlite:qcs.db";
	
	private Connection connect() throws SQLException {
		return DriverManager.getConnection(DB_URL);
	}
	
	public void createTables() {

        String users = "CREATE TABLE IF NOT EXISTS Users ("
                + "username TEXT PRIMARY KEY, "
                + "password TEXT NOT NULL"
                + ");";

        String games = "CREATE TABLE IF NOT EXISTS Games ("
                + "clientId INTEGER, "
                + "game TEXT"
                + ");";
        
        
		try (Connection con = connect();
			Statement stmt = con.createStatement()) {
			
			stmt.execute(users);
			stmt.execute(games);
			
			System.out.println("QTOUCH: Tables crated.");
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	public boolean insertUser(String User,String Pass) {
		String sql = "INSERT INTO Users(Username, password) VALUES (?, ?)";
		
		try (Connection conn = connect();
			PreparedStatement p = conn.prepareStatement(sql)) {
			
			p.setString(1, User);
			p.setString(2, Pass);
			
			p.executeUpdate();
			
			return true;
		} catch (SQLException e) {
			return false;
		}
	}
	
	public boolean validateUser(String User,String Pass) {
		String sql = "SELECT * FROM Users WHERE Username=? AND password=?";
		
		try (Connection conn = connect();
			PreparedStatement p = conn.prepareStatement(sql)) {
				
				p.setString(1, User);
				p.setString(2, Pass);
				
				ResultSet rs = p.executeQuery();
				
				return rs.next();
				
			} catch (SQLException e) {
				return false;
		}
	}
	
	public void saveGame(int clientId,String game) {
		String sql = "INSERT INTO Games(clientId, game) VALUES (?, ?)";
		
		try (Connection conn = connect();
			PreparedStatement p = conn.prepareStatement(sql)) {
				
				p.setInt(1, clientId);
				p.setString(2, game);
				
				p.executeUpdate();
				
				
			} catch (SQLException e) {
				e.printStackTrace();
		}
	}
	
	public String loadGame(int clientId) {
		String sql = "SELECT game FROM Games WHERE clientId=?";
		
		try (Connection conn = connect();
			PreparedStatement p = conn.prepareStatement(sql)) {
				
				p.setInt(1, clientId);				
				ResultSet rs = p.executeQuery();
				
				if(rs.next()) return rs.getString("game");
				
			} catch (SQLException e) {
			    e.printStackTrace();;
			}
		return null;
	}
	
	public String showAllData() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("========Users========\n");
		try(Connection conn = connect();
			Statement stmt = conn.createStatement();
			ResultSet rs = stmt.executeQuery("SELECT * FROM Users")) {
			
			while(rs.next()) {
				sb.append("User: ").append(rs.getString("username"))
				.append("| Password: ").append(rs.getString("password"))
				.append("\n");
			}
		} catch (SQLException e) {
	        sb.append("Error reading Users table.\n");
	    }
		
		sb.append("========Games========\n");

		try(Connection conn = connect();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery("SELECT * FROM Games")) {
				
				while(rs.next()) {
					sb.append("Client ID: ").append(rs.getString("clientId"))
					.append("| Game: ").append(rs.getString("game"))
					.append("\n");
				}
		} catch (SQLException e) {
		     sb.append("Error reading Games table.\n");
		}
		
		return sb.toString();
	}
}