package qtouch.controller;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.Timer;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import qtouch.model.QTouchModel;
import qtouch.view.QTouchView;

public class QTouchController implements ActionListener {
	QTouchView view;
	QTouchModel model;
	
	// ADD THIS - Callback for game state updates
	private Consumer<String> gameUpdateCallback;

	// --- Turn Timer Fields ---
	private Timer turnTimer;
	private int remainingSeconds;
	private boolean isPlaying = false;

	
	private enum GameState {
		DESIGN_MODE, PLAY_MODE
	}

	private GameState currentState = GameState.DESIGN_MODE;

	public QTouchController(QTouchModel model, QTouchView view) {
	    this.model = model;
	    this.view = view;
	}

	// ADD THIS METHOD - Setter for callback
	public void setGameUpdateCallback(Consumer<String> callback) {
	    this.gameUpdateCallback = callback;
	}
	
	// ADD THIS METHOD - Notify when game state changes
	private void notifyGameUpdate() {
	    if (gameUpdateCallback != null) {
	        String gameState = model.toSaveString();
	        gameUpdateCallback.accept(gameState);
	    }
	}

	// --- View Update Methods ---
	private void updateView(String lastPlayedImg) {
		view.updateGameView(
				model.getBoard().getImgs(),
				model.getPlayer1().getTouchdowns(),
				model.getPlayer2().getTouchdowns(),
				model.countDrawPile(),
				model.getDiscardCount(),
				model.getCurrentPlayer(),
				model.getPlayer1().getHand(),
				model.getPlayer2().getHand(),
				lastPlayedImg,
				this::onCardPlayed
				);
		updateDiceDisplay();
		updateTurnColors();
	}

	private void updateTurnColors() {
		view.getPlayer1NameLabel().setForeground(model.getCurrentPlayer() == 1 ? Color.RED : Color.BLUE);
		view.getPlayer2NameLabel().setForeground(model.getCurrentPlayer() == 2 ? Color.RED : Color.BLUE);
	}

	/**
	 * Configures the Roll Dice button and prevents duplicate ActionListeners.
	 */
	private void DiceButton() {
	    // Remove any previous listeners to prevent double dialogs
	    for (ActionListener listener : view.getRollDiceButton().getActionListeners()) {
	        view.getRollDiceButton().removeActionListener(listener);
	    }

	    view.getRollDiceButton().addActionListener(e -> JOptionPane.showMessageDialog(
	        view,
	        """
	        🎲 Roll dice clicked!
	        Dice automatically rolls when:
	        1️⃣ The game starts
	        2️⃣ A player scores a touchdown
	        3️⃣ A 'Measurement' card is played
	        """,
	        "Draw Pile", JOptionPane.INFORMATION_MESSAGE
	    ));
	}

	/**
	 * Initializes the design mode — sets up all menu actions, button listeners,
	 * and play/pause functionality for the game.
	 * This method should be called only once from initialize().
	 */
	public void designMode() {
	    // ===== Language Switching =====
	    view.getEnglish().addActionListener(e -> view.switchLanguage(Locale.ENGLISH));
	    view.getFrench().addActionListener(e -> view.switchLanguage(Locale.FRENCH));

	    // ===== Look and Feel =====
	    view.getMetal().addActionListener(e -> view.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel"));
	    view.getNimbus().addActionListener(e -> view.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"));
	    view.getMotif().addActionListener(e -> view.setLookAndFeel("com.sun.java.swing.plaf.motif.MotifLookAndFeel"));
	    view.getWindows0().addActionListener(e -> view.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel"));

	    // ===== Custom Colors =====
	    view.getCustomColor().addActionListener(e -> view.customCol());

	    // ===== About =====
	    view.getAbout().addActionListener(e -> view.showAboutDialog());

	    // ===== Save and Finish =====
	    view.getSave().addActionListener(e -> handleSaveGame());
	    view.getLoad().addActionListener(e -> handleLoadGame());

	    view.getFinish().addActionListener(e -> {
	        stopTurnTimer();
	        JOptionPane.showMessageDialog(view, "🏁 Game finished. Thanks for playing!");
	        System.exit(0);
	    });

	    // ===== Play / Pause Button =====
	    // Remove any existing listeners to prevent double-dialog bug
	    for (var listener : view.getPlayPauseButton().getActionListeners()) {
	        view.getPlayPauseButton().removeActionListener(listener);
	    }

	    // Add a single clean listener
	    view.getPlayPauseButton().addActionListener(e -> {
	        if (!isPlaying) {
	            // ---- Start Game ----
	            isPlaying = true;
	            view.showPauseIcon();
	            currentState = GameState.PLAY_MODE;

	            // Only call playMode() (it already starts timer)
	            playMode();

	            // Show one non-blocking dialog
	            javax.swing.SwingUtilities.invokeLater(() ->
	                JOptionPane.showMessageDialog(view, "🎮 Game Started!"));
	        } else {
	            // ---- Pause Game ----
	            isPlaying = false;
	            view.showPlayIcon();
	            currentState = GameState.DESIGN_MODE;

	            stopTurnTimer();
	            javax.swing.SwingUtilities.invokeLater(() ->
	                JOptionPane.showMessageDialog(view, "⏸️ Game Paused!"));
	        }
	    });
	    enablePlayerEditing();
	}

	/**
	 * Allows editing player names and photos only in Design Mode.
	 */
	private void enablePlayerEditing() {
		if (currentState == GameState.DESIGN_MODE) {
		    view.getPlayer1ImageLabel().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		    view.getPlayer2ImageLabel().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		    view.getPlayer1NameLabel().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		    view.getPlayer2NameLabel().setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		} else {
		    view.getPlayer1ImageLabel().setCursor(java.awt.Cursor.getDefaultCursor());
		    view.getPlayer2ImageLabel().setCursor(java.awt.Cursor.getDefaultCursor());
		    view.getPlayer1NameLabel().setCursor(java.awt.Cursor.getDefaultCursor());
		    view.getPlayer2NameLabel().setCursor(java.awt.Cursor.getDefaultCursor());
		}

	    // === Player 1 image click ===
	    view.getPlayer1ImageLabel().addMouseListener(new java.awt.event.MouseAdapter() {
	        @Override
	        public void mouseClicked(java.awt.event.MouseEvent e) {
	            if (currentState == GameState.DESIGN_MODE) {
	                view.changePic(e, view.getPlayer1ImageLabel());
	            } else {
	                JOptionPane.showMessageDialog(view,
	                    "🛑 You can only change player photos in Design Mode!",
	                    "Edit Disabled", JOptionPane.WARNING_MESSAGE);
	            }
	        }
	    });

	    // === Player 2 image click ===
	    view.getPlayer2ImageLabel().addMouseListener(new java.awt.event.MouseAdapter() {
	        @Override
	        public void mouseClicked(java.awt.event.MouseEvent e) {
	            if (currentState == GameState.DESIGN_MODE) {
	                view.changePic(e, view.getPlayer2ImageLabel());
	            } else {
	                JOptionPane.showMessageDialog(view,
	                    "🛑 You can only change player photos in Design Mode!",
	                    "Edit Disabled", JOptionPane.WARNING_MESSAGE);
	            }
	        }
	    });

	    // === Player 1 name click ===
	    view.getPlayer1NameLabel().addMouseListener(new java.awt.event.MouseAdapter() {
	        @Override
	        public void mouseClicked(java.awt.event.MouseEvent e) {
	            if (currentState == GameState.DESIGN_MODE) {
	                view.changeName(e, view.getPlayer1NameLabel());
	            }
	        }
	    });

	    // === Player 2 name click ===
	    view.getPlayer2NameLabel().addMouseListener(new java.awt.event.MouseAdapter() {
	        @Override
	        public void mouseClicked(java.awt.event.MouseEvent e) {
	            if (currentState == GameState.DESIGN_MODE) {
	                view.changeName(e, view.getPlayer2NameLabel());
	            }
	        }
	    });
	}

	public void playMode() {
	    currentState = GameState.PLAY_MODE;

	    if (model.getPlayer1().getHand().isEmpty() && model.getDiscardCount() == 0) {
	        model.setsCards();
	        model.playersCards();
	    }

	    updateView(null);
	    notifyGameUpdate(); // ADDED - Notify when game starts
	    startTurnTimer();
	}

	public void setPlayerCard() {
		updateView(null);
	}

	private void onCardPlayed(QTouchModel.Card card) {
		if (currentState != GameState.PLAY_MODE || model.getWin() != 0) return;
		
		// can play the card ?
		int cardOwner = 0;
		if (model.getPlayer1().getHand().contains(card)) {
			cardOwner = 1;
		} else if (model.getPlayer2().getHand().contains(card)) {
			cardOwner = 2;
		}

		// 
		if (cardOwner != model.getCurrentPlayer()) {
			JOptionPane.showMessageDialog(view, "It is Player " + model.getCurrentPlayer() + "'s turn!", "Wrong Turn", JOptionPane.WARNING_MESSAGE);
			return; // Stop execution if it's the wrong player
		}

		model.playCard(card); // handles discard + draw replacement

		updateView(model.getPlayedCard() != null ? model.getPlayedCard().getImg() : null);

	    notifyGameUpdate(); // ADDED - Notify after card played

		stopTurnTimer();  // stop current timer (player finished)
		startTurnTimer(); // start fresh timer for the next player

		if (model.getDiscardCount() >= 52 || model.getWin() != 0) {
			handleGameOver();
		}
	}

	private void updateDiceDisplay() {
		int result = model.getRoll();
		view.setDiceValue(result); 
	}

	private void handleGameOver() {
		stopTurnTimer();

		int winner = model.getWin();
		String message;

		if (winner > 0) {
			message = "CONGRATULATION!\nPlayer " + winner + " Wins!";
		} else {
			message = "GAME OVER! It's a Tie!";
		}

		view.updateStatus(message, winner);
		currentState = GameState.DESIGN_MODE;
		view.setTitle("Qubit TouchDown - Congrats!! ->"+ (winner == 1? view.getPlayer1NameLabel().getText():view.getPlayer2NameLabel().getText()));
		view.getStart().setText("Restart Game");
		
		notifyGameUpdate(); // ADDED - Notify when game ends
	}
	
	/**
	 * Starts a 20-second countdown for the current player's turn.
	 */
	public void startTurnTimer() {
	    remainingSeconds = 20;
	    view.updateTimerLabel(remainingSeconds);

	    if (turnTimer != null && turnTimer.isRunning()) {
	        turnTimer.stop();
	    }

	    turnTimer = new Timer(1000, (ActionEvent e) -> {
	        remainingSeconds--;
	        view.updateTimerLabel(remainingSeconds);

	        if (remainingSeconds <= 0) {
	            ((Timer)e.getSource()).stop();
	            view.showTimeUpMessage();
	            skipTurn();
	        }
	    });

	    turnTimer.start();
	}

	/**
	 * Stops the timer.
	 */
	public void stopTurnTimer() {
	    if (turnTimer != null && turnTimer.isRunning()) {
	        turnTimer.stop();
	    }
	}

	/**
	 * Automatically skips the turn if the timer reaches 0 seconds.
	 */
	public void skipTurn() {
	    model.nextTurn();
	    updateView(model.getPlayedCard() != null ? model.getPlayedCard().getImg() : null);
	    notifyGameUpdate(); // ADDED - Notify when turn is skipped
	    startTurnTimer();
	}

	public void initialize() {
	    designMode();
	    DiceButton();
	}

	public String exportGameState() {
	    return model.toSaveString();
	}

	public boolean importGameState(String saved) {
	    boolean ok = model.loadFromSaveString(saved);
	    if (ok) {
	        String lastPlayed = model.getPlayedCard() != null ? model.getPlayedCard().getImg() : null;
	        view.updateGameView(
	            model.getBoard().getImgs(),
	            model.getPlayer1().getTouchdowns(),
	            model.getPlayer2().getTouchdowns(),
	            model.countDrawPile(),
	            model.getDiscardCount(),
	            model.getCurrentPlayer(),
	            model.getPlayer1().getHand(),
	            model.getPlayer2().getHand(),
	            lastPlayed,
	            this::onCardPlayed
	        );
	        view.getPlayer1NameLabel().setText(model.getPlayer1Name());
	        view.getPlayer2NameLabel().setText(model.getPlayer2Name());

	        if (model.getPlayer1Photo() != null)
	            view.getPlayer1ImageLabel().setIcon(new ImageIcon(model.getPlayer1Photo()));

	        if (model.getPlayer2Photo() != null)
	            view.getPlayer2ImageLabel().setIcon(new ImageIcon(model.getPlayer2Photo()));
	        
	        notifyGameUpdate(); // ADDED - Notify when game is loaded
	    }
	    return ok;
	}

	private void handleSaveGame() {
	    try {
	        String data = model.toSaveString();

	        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
	        chooser.setDialogTitle("Save QTouch Game");
	        int result = chooser.showSaveDialog(view);

	        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
	            java.io.File file = chooser.getSelectedFile();
	            java.nio.file.Files.writeString(file.toPath(), data);
	            JOptionPane.showMessageDialog(view, "Game saved successfully!");
	        }

	    } catch (Exception ex) {
	        ex.printStackTrace();
	        JOptionPane.showMessageDialog(view, "Error saving game: " + ex.getMessage());
	    }
	}

	private void handleLoadGame() {
	    try {
	        javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
	        chooser.setDialogTitle("Load QTouch Game");
	        int result = chooser.showOpenDialog(view);

	        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
	            java.io.File file = chooser.getSelectedFile();
	            String data = java.nio.file.Files.readString(file.toPath());

	            boolean ok = importGameState(data);
	            if (ok) {
	                JOptionPane.showMessageDialog(view, "Game loaded successfully!");
	            } else {
	                JOptionPane.showMessageDialog(view, "Could not load the game — corrupted file!");
	            }
	        }

	    } catch (Exception ex) {
	        ex.printStackTrace();
	        JOptionPane.showMessageDialog(view, "Error loading game: " + ex.getMessage());
	    }
	}

	@Override
	public void actionPerformed(ActionEvent e) {
	}
}