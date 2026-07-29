package qtouch.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QTouchModel {
	private List<Card> cards = new ArrayList<>(52);
	private int discardCard = 0;
	private Board board = new Board();
	private Player player1 = new Player();
	private Player player2 = new Player();
	private Card playedCard ;
	private int currentPlayer = 1;
	private int roll;
	private int win = 0;
	private int copies = 2;
	private String player1Name = "Player 1";
	private String player2Name = "Player 2";
	private String player1Photo = "images/player1.jpg";
	private String player2Photo = "images/player2.jpg";


	public void setCopies(int c) {
	    this.copies = c <= 0 ? 2 : c;
	}

	public int getCopies() {
	    return copies;
	}



	/**
	 * Roll the dice of 50% 1 or 0
	 * @return
	 */
	private int rollBinaryDie() {// check when needed in Controller
		
		return Math.random() < 0.5 ? 0 : 1;

	}

	/**
	 * To add specific Type Card
	 * @param type
	 * @param count
	 */
	private void gameCards(CardType type,int count, String m) {
		for (int i = 0; i < count; i++) {
			Card c = new Card(type);
			c.setImg(m);
			cards.add(c);


		}
	}

	/**
	 * the Cards when game started
	 */
	public boolean setsCards() {
	    cards.clear();
	    player1.getHand().clear();
	    player2.getHand().clear();
	    discardCard = 0;
	    playedCard = null;
	    win = 0;
	    board.setPlace(Position.Pre_Game);

	    // === Repeat ALL EXISTING CARD TYPES using copies ===
	    gameCards(CardType.H, copies, "images/cardH.jpg");
	    gameCards(CardType.S, copies, "images/cardS.jpg");
	    gameCards(CardType.X, copies, "images/cardX.jpg");
	    gameCards(CardType.Y, copies, "images/cardY.jpg");
	    gameCards(CardType.Z, copies, "images/cardZ.jpg");
	    gameCards(CardType.I, copies, "images/cardI.jpg");
	    gameCards(CardType.MS, copies, "images/cardM.jpg");
	    gameCards(CardType.SQ_X, copies, "images/cardR.jpg");

	    // === Add the NEW Mr P card (only 1 copy) ===
	    gameCards(CardType.P, copies, "images/cardp.jpg");

	    return true;
	}


	/**
	 * To draw thw crads for players
	 */
	public void playersCards() {
		Collections.shuffle(cards);
		player1.getHand().clear(); // just to be safe
		player2.getHand().clear();
		for(int i = 0; i < 4;i++) {
			player1.addCard(cards.remove(0));

			player2.addCard(cards.remove(0));

		}
		setPlayingBoard();
	}

	public void setPlayingBoard() {
		roll = rollBinaryDie();
		if (roll == 1) {
			board.setPlace(Position.One);
			board.setImgs("images/qtboard1.jpg");
		} else if (roll == 0) {
			board.setPlace(Position.Zero);
			board.setImgs("images/qtboard0.jpg");
		}
	}

	public String playCard(Card card) {
		playedCard = card;
		
		// === EXAM REQUIREMENT: MR P CARD INSTANT WIN ===
		if (card.getType() == CardType.P) {
		    win = currentPlayer; // instant win
		    playedCard = card;
		    return card.getImg();
		}

		if (currentPlayer == 1 && player1.getHand().contains(card)) {
			player1.playCard(card);
			if (!cards.isEmpty()) player1.addCard(cards.remove(0));
		} else if (currentPlayer == 2 && player2.getHand().contains(card)) {
			player2.playCard(card);
			if (!cards.isEmpty()) player2.addCard(cards.remove(0));
		}
		incrementDiscardCount();
		nextBoard(currentPos(), card);
		if (board.getPlace() == Position.Mins || board.getPlace() == Position.Plus) {
			setPlayingBoard();
		}
		checkWinCondition();
		if (win == 0) nextTurn();
		return card.getImg();

	}


	public void nextBoard(Position w,Card card) {
		switch (w) {
		case One:
			if(card.getType()==CardType.H) {
				if(currentPlayer==1) {
					player1.addTouchdown();
					board.setPlace(Position.Mins);
					board.setImgs("images/qtboardM.jpg");
				}
			} else if(card.getType()==CardType.SQ_X) {
				board.setPlace(Position.Pl_i);
				board.setImgs("images/qtboardI.jpg");
			}else if(card.getType()==CardType.X || card.getType()==CardType.Y) {
				board.setPlace(Position.Zero);
				board.setImgs("images/qtboard0.jpg");
			}else if (card.getType() == CardType.MS) {
				//do nothing
			} 
			// I Card case - does nothing
			else if (card.getType() == CardType.I) {
				// Nothing
			}
			break;
		case Pl_i:
			if(card.getType()==CardType.S) {
				if(currentPlayer==1) {
					player1.addTouchdown();
					board.setPlace(Position.Mins);
					board.setImgs("images/qtboardM.jpg");
				}
			}else if(card.getType()==CardType.X || card.getType()==CardType.Z || card.getType()== CardType.H) {
				board.setPlace(Position.Min_i);
				board.setImgs("images/qtboardJ.jpg");
			} else if(card.getType()==CardType.SQ_X) {
				board.setPlace(Position.Zero);
				board.setImgs("images/qtboard0.jpg");
			}// MS Card case for Pl_i - roll die for One/Zero
			else if (card.getType() == CardType.MS) {
				setPlayingBoard(); // Uses rollBinaryDie() to set to One or Zero
			}
			// I Card case - does nothing
			else if (card.getType() == CardType.I) {
			}
			break;
		case Zero:
			if(card.getType()==CardType.H) {
				if(currentPlayer==2) {
					player2.addTouchdown();
					board.setPlace(Position.Plus);
					board.setImgs("images/qtboardP.jpg");
				}
			}else if(card.getType()==CardType.X || card.getType()==CardType.Y) {
				board.setPlace(Position.One);
				board.setImgs("images/qtboard1.jpg");
			} else if(card.getType()==CardType.SQ_X) {
				board.setPlace(Position.Min_i);
				board.setImgs("images/qtboardJ.jpg");
			} else if (card.getType() == CardType.MS) {
				// Do Nothing
			}
			// I Card case - does nothing
			else if (card.getType() == CardType.I) {

			}
			break;
		case Min_i:
			if(card.getType()==CardType.S) {
				if(currentPlayer==2) {
					player2.addTouchdown();
					board.setPlace(Position.Plus);
					board.setImgs("images/qtboardP.jpg");
				}
			}else if(card.getType()==CardType.X || card.getType()==CardType.Z || card.getType()== CardType.H) {
				board.setPlace(Position.Pl_i);
				board.setImgs("images/qtboardI.jpg");
			} else if(card.getType()==CardType.SQ_X) {
				board.setPlace(Position.One);
				board.setImgs("images/qtboard1.jpg");
			}else if (card.getType() == CardType.MS) {
				setPlayingBoard(); 
			}

			else if (card.getType() == CardType.I) {

			}
			break;
			/** case Mins: // since it is score and will not be in while playing :)
	        	board.setImgs("images/board.jpg");
	        	setPlayingBoard();
	            break;
	        case Plus:
	        	board.setImgs("images/board.jpg");
	        	setPlayingBoard();
	            break;**/
		default:
			board.setImgs("images/board.jpg");
			break;    
		}
	}

	public void checkWinCondition() {
		if (discardCard >= 52 && cards.size() == 0) {
			// Game End! Determine the winner.
			if (player1.getTouchdowns() > player2.getTouchdowns()) {
				win = 1;
			} else if (player2.getTouchdowns() > player1.getTouchdowns()) {
				win = 2;
			} else {
				// Handle a tie (e.g., set win to null or create a specific tie marker)
				win = -1; // No winner in case of a tie
			}
		}else {
			win = 0; // the game still goining
		}
	}

	/**
	 * How many Cards left?
	 * @return
	 */
	public int countDrawPile() {
		return cards.size();
	}

	/**
	 * ADD the dicards cards
	 * 
	 */
	public void incrementDiscardCount() {
		this.discardCard++;
	}



	/**
	 * who is playing?
	 */
	public void nextTurn() {
		currentPlayer = (currentPlayer == 1) ? 2 : 1;
	}

	/**
	 * which player turns is now ?
	 * @return
	 */
	public int getCurrentPlayer() {
		return currentPlayer;
	}



	/**
	 * Where is the token in the board?
	 * @return
	 */
	public Position currentPos() {
		return board.getPlace();

	}


	//------GETTERS and SETTERS------
	public Board getBoard() {return board;}
	public List<Card> getCards() { return cards;} 
	public Player getPlayer1() {return player1;}
	public Player getPlayer2() {return player2;}
	public Card getPlayedCard() {return playedCard;}
	public void setBoard(Board board) {this.board = board;}
	public int getWin() {return win;}
	public int getDiscardCount() { return discardCard;}
	public int getRoll() {return roll;}
	/**
	 * Cards
	 */
	public enum CardType {
		X, H , S, Y, Z, 
		SQ_X, I, MS, P
	}

	/**
	 * Card class for value and image
	 */
	public class Card{
		private CardType type; 
		private String img;

		public Card(CardType t) {
			this.type = t;
		}

		public CardType getType() { return type; }
		public String getImg() { return img; }
		public void setImg(String im) { this.img = im; }


	}

	/**
	 * Boards moves
	 */
	public enum Position {
		Pre_Game, // the pre board when sets to nothing
		Zero, // sets in 0
		One, //board sets in 1
		Min_i, //board sets in -i
		Pl_i, //board sets in i
		Plus, //board sets in +
		Mins //board sets in -
	}
	/**
	 * the position and its image
	 */
	public class Board{

		private Position place;

		private String imgs;

		public Board() {
			this.place = Position.Pre_Game;
			this.imgs ="images/board.jpg";
		}

		public void setImgs(String imgs) {this.imgs = imgs;}
		public Position getPlace() {return place;}
		public String getImgs() {return imgs;}
		public void setPlace(Position place) {this.place = place;}
	}

	/**
	 * player name, scores, cards in hand
	 */
	public class Player {
		private int touchdowns = 0;
		private List<Card> hand = new ArrayList<>(4);


		public void addTouchdown() { touchdowns++; }
		public void addCard(Card card) { hand.add(card); }

		// getters
		public int getTouchdowns() { return touchdowns; }
		public List<Card> getHand() { return hand; }

		public void playCard(Card card) {hand.remove(card);}

		public void setTouchdowns(int td) {
		    this.touchdowns = td;
		}

	}

	public void forceWin(int p) {
	    this.win = p;   // p = 1 or 2
	}

	private static String escape(String s) {
		if(s == null) return "";
	    return s.replace("\\", "\\\\")
	            .replace(";", "\\;")
	            .replace("|", "\\|")
	            .replace("=", "\\=");
	}

	private static String unescape(String s) {
	    if (s == null) return "";
	    return s.replace("\\=", "=")
	            .replace("\\|", "|")
	            .replace("\\;", ";")
	            .replace("\\\\", "\\");
	}
	
	public String toSaveString() {
	    StringBuilder sb = new StringBuilder();

	    // player1
	    sb.append("p1name=").append(escape(player1NameOrDefault())).append(";;");
	    sb.append("p1photo=").append(escape(player1PhotoOrDefault())).append(";;");
	    sb.append("p1TD=").append(player1.getTouchdowns()).append(";;");

	    // player2
	    sb.append("p2name=").append(escape(player2NameOrDefault())).append(";;");
	    sb.append("p2photo=").append(escape(player2PhotoOrDefault())).append(";;");
	    sb.append("p2TD=").append(player2.getTouchdowns()).append(";;");

	    // board
	    sb.append("boardPlace=").append(board.getPlace().name()).append(";;");
	    sb.append("boardImg=").append(escape(board.getImgs())).append(";;");

	    // hands (images)
	    sb.append("p1Hand=");
	    for (int i = 0; i < player1.getHand().size(); i++) {
	        if (i > 0) sb.append("|");
	        sb.append(escape(player1.getHand().get(i).getImg()));
	    }
	    sb.append(";;");

	    sb.append("p2Hand=");
	    for (int i = 0; i < player2.getHand().size(); i++) {
	        if (i > 0) sb.append("|");
	        sb.append(escape(player2.getHand().get(i).getImg()));
	    }
	    sb.append(";;");

	    sb.append("discardCount=").append(discardCard).append(";;");
	    sb.append("drawCount=").append(cards.size()).append(";;");
	    sb.append("currentPlayer=").append(getCurrentPlayer()).append(";;");
	    sb.append("win=").append(getWin());

	    return sb.toString();
	}

	/** Load game into this model (mutates this instance) */
	public boolean loadFromSaveString(String data) {
	    if (data == null || data.isBlank()) return false;

	    // split by ';;'
	    String[] entries = data.split(";;");
	    java.util.Map<String, String> map = new java.util.HashMap<>();
	    for (String e : entries) {
	        if (e.trim().isEmpty()) continue;
	        int idx = e.indexOf('=');
	        if (idx < 0) continue;
	        String key = e.substring(0, idx);
	        String val = e.substring(idx + 1);
	        map.put(key, unescape(val));
	    }

	    try {
	        // players
	        String p1Name = map.getOrDefault("p1name", null);
	        String p1Photo = map.getOrDefault("p1photo", null);
	        if (p1Name != null) setPlayer1NameAndPhoto(p1Name, p1Photo);
	        int p1td = Integer.parseInt(map.getOrDefault("p1TD", "0"));
	        player1.touchdowns = p1td; // make touchdown field accessible or add setter

	        String p2Name = map.getOrDefault("p2name", null);
	        String p2Photo = map.getOrDefault("p2photo", null);
	        if (p2Name != null) setPlayer2NameAndPhoto(p2Name, p2Photo);
	        int p2td = Integer.parseInt(map.getOrDefault("p2TD", "0"));
	        player2.touchdowns = p2td;

	        // board
	        String place = map.getOrDefault("boardPlace", "Pre_Game");
	        board.setPlace(Position.valueOf(place));
	        board.setImgs(map.getOrDefault("boardImg", "images/board.jpg"));

	        // hands
	        player1.getHand().clear();
	        player2.getHand().clear();

	        String p1Hand = map.getOrDefault("p1Hand", "");
	        if (!p1Hand.isBlank()) {
	            String[] p1Items = splitEscaped(p1Hand, '|');
	            for (String s : p1Items) {
	                Card c = new Card(CardType.X); // type unknown — keep X as placeholder
	                c.setImg(s);
	                player1.addCard(c);
	            }
	        }

	        String p2Hand = map.getOrDefault("p2Hand", "");
	        if (!p2Hand.isBlank()) {
	            String[] p2Items = splitEscaped(p2Hand, '|');
	            for (String s : p2Items) {
	                Card c = new Card(CardType.X);
	                c.setImg(s);
	                player2.addCard(c);
	            }
	        }

	        discardCard = Integer.parseInt(map.getOrDefault("discardCount", "0"));
	        // Recreate draw pile: we don't have full deck order, only count — leave cards as-is
	        // Optionally clear deck and create placeholder drawCount entries if needed:
	        int drawCount = Integer.parseInt(map.getOrDefault("drawCount", "0"));
	        
	        cards.clear(); // rebuild draw pile
	        for (int i = 0; i < drawCount; i++) {
	            Card c = new Card(CardType.X);   // placeholder type
	            c.setImg("images/back.png");     // generic back image
	            cards.add(c);
	        }
	        // leave cards size as 0.. or reconstruct minimal placeholders
	        // current player
	        currentPlayer = Integer.parseInt(map.getOrDefault("currentPlayer", "1"));
	        win = Integer.parseInt(map.getOrDefault("win", "0"));

	        return true;
	    } catch (Exception ex) {
	        ex.printStackTrace();
	        return false;
	    }
	}

	/** Utility: split a string on sep but respect backslash-escaped separators */
	private static String[] splitEscaped(String s, char sep) {
	    java.util.List<String> items = new java.util.ArrayList<>();
	    StringBuilder cur = new StringBuilder();
	    boolean esc = false;
	    for (int i = 0; i < s.length(); i++) {
	        char c = s.charAt(i);
	        if (esc) {
	            cur.append(c);
	            esc = false;
	            continue;
	        }
	        if (c == '\\') {
	            esc = true;
	            continue;
	        }
	        if (c == sep) {
	            items.add(cur.toString());
	            cur.setLength(0);
	            continue;
	        }
	        cur.append(c);
	    }
	    items.add(cur.toString());
	    return items.toArray(new String[0]);
	}

	public String getPlayer1Name() { return player1Name; }
	public String getPlayer2Name() { return player2Name; }
	public String getPlayer1Photo() { return player1Photo; }
	public String getPlayer2Photo() { return player2Photo; }


	public void setPlayer1NameAndPhoto(String name, String photo) {
	    if (name != null && !name.isBlank()) player1Name = name;
	    if (photo != null && !photo.isBlank()) player1Photo = photo;
	}

	public void setPlayer2NameAndPhoto(String name, String photo) {
	    if (name != null && !name.isBlank()) player2Name = name;
	    if (photo != null && !photo.isBlank()) player2Photo = photo;
	}

	private String player1NameOrDefault() { return player1Name == null ? "Player 1" : player1Name; }
	private String player2NameOrDefault() { return player2Name == null ? "Player 2" : player2Name; }
	private String player1PhotoOrDefault() { return player1Photo == null ? "images/player1.jpg" : player1Photo; }
	private String player2PhotoOrDefault() { return player2Photo == null ? "images/player2.jpg" : player2Photo; }

}
