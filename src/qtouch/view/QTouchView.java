package qtouch.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import qtouch.model.QTouchModel.Card;


/**
 * view class to represent the gui qtouch game
 * @author Vishva and Muna
 */
public class QTouchView extends JFrame{

	/**
	 * Constant
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * Resource bundle for internationalization and localization of messages.
	 */
	private ResourceBundle messages;

	/**
	 * All Panels in the game 
	 */
	private JPanel player1Panel, player2Panel, boardPanel, statusPanel,
	player1CardsPanel, player2CardsPanel,
	player1InfoPanel, player2InfoPanel,
	turnPanel, dicePanel,
	statusWrapper, horizontalWrapper,
	drawPileBox, centerWrapper, discardPileBox, statusContent;

	/**
	 * Button to roll the dice during gameplay.
	 */
	private JButton rollDiceButton,cardButton,playPauseButton ;

	/**
	 * menu bar
	 */
	private JMenuBar menuBar;
	/**
	 * Menu options
	 */
	private JMenu gameMenu, settingsMenu, helpMenu, languageMenu, appearanceMenu, colorsMenu;


	/**
	 * menu items for game, look and feel, colors,and info.
	 */
	private JMenuItem start,pause, save, finish,
	english, french,
	metal, nimbus, motif, windows,
	customColor,
	readme, about, load;

	/**
	 * for colors changing..
	 */
	private Color chosen;

	/**
	 *  images used in game view
	 */
	private Image boardBackground, d2,scaled1, scaled2, d1;


	/**
	 * Image icons used throughout the game interface, including board visuals, player avatars,
	 * draw and discard piles, and other decorative or functional UI elements.
	 */
	private ImageIcon drawpile, discardpile, boardIcon, icon1, icon2, playIconScaled , pauseIconScaled;

	/**
	 * all labels used throughout the game interface, including player names, scores, avatars,
	 * turn indicator, card piles, and dice value display.
	 */
	private JLabel player1TouchdownLabel, player2TouchdownLabel,
	player1NameLabel, player2NameLabel,
	player1ImageLabel, player2ImageLabel,
	currentPlayerLabel,
	drawPileLabel, discardPileLabel,
	drawPileImage, discardPileImage,
	turnTimerLabel;
	//diceValueLabel;
	private boolean isPlaying = false;


	/**
	 * deafult constractor
	 */
	public QTouchView() {

		// the deafult language is english
		messages = ResourceBundle.getBundle("resources.QGameMessages", Locale.ENGLISH);

		setTitle("Qubit TouchDown");
		setSize(1400, 900);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());
		setResizable(true);
		revalidate();
		repaint();


		// create new panels
		player1Panel = new JPanel();
		player2Panel = new JPanel();
		statusPanel = new JPanel();

		// Grid to fits the cards
		player1CardsPanel = new JPanel(new java.awt.GridLayout(2, 2, 5, 5));
		player1CardsPanel.setToolTipText("Choose a card to play");
		player2CardsPanel = new JPanel(new java.awt.GridLayout(2, 2, 5, 5));
		player2CardsPanel.setToolTipText("It is player1 turn..");




		// add the board image
		boardIcon = new ImageIcon("images/board.jpg");
		boardBackground = boardIcon.getImage().getScaledInstance(900, 400, Image.SCALE_SMOOTH);


		boardPanel = new JPanel() {

			/**
			 * private constant
			 */
			private static final long serialVersionUID = 1L;

			/**
			 * paint methods takes @param - Graphics g
			 */
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);

				int imageWidth = boardBackground.getWidth(this);
				int imageHeight = boardBackground.getHeight(this);

				int x = (getWidth() - imageWidth) / 2;
				int y = (getHeight() - imageHeight) / 2;

				g.drawImage(boardBackground, x, y, this);
			}

		};


		// set color for border
		boardPanel.setBorder(BorderFactory.createLineBorder(Color.RED, 2));

		// panel Dimensions
		player1Panel.setPreferredSize(new Dimension(220, 600));
		player2Panel.setPreferredSize(new Dimension(220, 600));
		boardPanel.setPreferredSize(new Dimension(960, 500));
		statusPanel.setPreferredSize(new Dimension(1400, 300));

		player1Panel.setLayout(new BoxLayout(player1Panel, BoxLayout.Y_AXIS));
		player2Panel.setLayout(new BoxLayout(player2Panel, BoxLayout.Y_AXIS));
		boardPanel.setLayout(new BoxLayout(boardPanel, BoxLayout.Y_AXIS));
		statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));

		// panel Titles
		player1Panel.setBorder(BorderFactory.createTitledBorder("Player 1"));
		player2Panel.setBorder(BorderFactory.createTitledBorder("Player 2"));
		boardPanel.setBorder(BorderFactory.createTitledBorder("Game Board"));
		statusPanel.setBorder(BorderFactory.createTitledBorder("Status"));

		// Player 1 Image and Name
		player1InfoPanel = new JPanel(new BorderLayout());
		player1NameLabel = new JLabel("Taylor Swift", JLabel.CENTER);
		icon1 = new ImageIcon("images/player1.jpg");
		scaled1 = icon1.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
		player1ImageLabel = new JLabel(new ImageIcon(scaled1));
		player1ImageLabel.setToolTipText("Player1 profile ");// description mouse
		player1NameLabel.setFont(new Font("Arial", Font.BOLD, 16));
		player1NameLabel.setForeground(Color.RED); // red if the player one turn

		player1InfoPanel.add(player1NameLabel, BorderLayout.NORTH);
		player1InfoPanel.add(player1ImageLabel, BorderLayout.CENTER);

		// TouchDown Label Player 1
		player1TouchdownLabel = new JLabel(messages.getString("label.touchdown") + ": 0", JLabel.CENTER);
		player1TouchdownLabel.setFont(new Font("Arial", Font.BOLD, 14));
		player1TouchdownLabel.setForeground(Color.BLACK);
		player1TouchdownLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Player 2 Image and Name
		player2InfoPanel = new JPanel(new BorderLayout());
		player2NameLabel = new JLabel("Ryan Reinalds", JLabel.CENTER);
		icon2 = new ImageIcon("images/player2.jpg");
		scaled2 = icon2.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
		player2ImageLabel = new JLabel(new ImageIcon(scaled2));
		player2ImageLabel.setToolTipText("Player2 profile ");
		player2NameLabel.setFont(new Font("Arial", Font.BOLD, 16));
		player2NameLabel.setForeground(Color.BLUE);// blue since it is not player 2 turn

		// TouchDown Label Player 2
		player2TouchdownLabel = new JLabel(messages.getString("label.touchdown") + ": 0", JLabel.CENTER);
		player2TouchdownLabel.setFont(new Font("Arial", Font.BOLD, 14));
		player2TouchdownLabel.setForeground(Color.BLACK);
		player2TouchdownLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// applay the lables for the players
		player2InfoPanel.add(player2NameLabel, BorderLayout.NORTH);
		player2InfoPanel.add(player2ImageLabel, BorderLayout.CENTER);

		player1Panel.add(player1InfoPanel);
		player2Panel.add(player2InfoPanel);
		player1Panel.add(player1TouchdownLabel);
		player2Panel.add(player2TouchdownLabel);

		player1Panel.add(player1CardsPanel);
		player2Panel.add(player2CardsPanel);

		boardPanel.setPreferredSize(new Dimension(1000, 800));

		// create menu bar and menu item
		menuBar = new JMenuBar();
		gameMenu = new JMenu(messages.getString("menu.game"));
		gameMenu.setToolTipText("Start/finish the game");
		settingsMenu = new JMenu(messages.getString("menu.settings"));
		settingsMenu.setToolTipText("change language or apperance...etc ");
		helpMenu = new JMenu(messages.getString("menu.help"));
		helpMenu.setToolTipText("Know more about the game");
		languageMenu = new JMenu(messages.getString("menu.language"));
		appearanceMenu = new JMenu(messages.getString("menu.appearance"));
		colorsMenu = new JMenu(messages.getString("menu.colors"));

		start = new JMenuItem(messages.getString("menu.start"));
		finish = new JMenuItem(messages.getString("menu.finish"));
		english = new JMenuItem("English");
		french = new JMenuItem("Français");
		metal = new JMenuItem("Metal");
		nimbus = new JMenuItem("Nimbus");
		motif = new JMenuItem("Motif");
		windows = new JMenuItem("Windows");
		customColor = new JMenuItem("Custom...");
		readme = new JMenuItem(messages.getString("menu.readme"));
		about = new JMenuItem(messages.getString("menu.about"));

		// Menu Items
		english = new JMenuItem("English");
		french = new JMenuItem("Français");
		start = new JMenuItem("Start");
		pause = new JMenuItem("Pause");
		save = new JMenuItem("Save Game");
		finish = new JMenuItem("Finish");
		readme = new JMenuItem("Readme");
		about = new JMenuItem("About");
		metal = new JMenuItem("Metal");
		nimbus = new JMenuItem("Nimbus");
		motif = new JMenuItem("Motif");
		windows = new JMenuItem("Windows");

		// game Menu
		gameMenu.add(start);
		gameMenu.add(pause);
		gameMenu.add(save);
		gameMenu.add(finish);
		
		JMenuItem load = new JMenuItem("Load Game");
		gameMenu.add(load);

		this.load = load;

		// setting Menu
		settingsMenu.add(languageMenu);
		settingsMenu.add(appearanceMenu);
		settingsMenu.add(colorsMenu);



		languageMenu.add(english);
		languageMenu.add(french);

		// look and feel options
		appearanceMenu.add(metal);
		appearanceMenu.add(nimbus);
		appearanceMenu.add(motif);
		appearanceMenu.add(windows);


		colorsMenu.add(customColor);



		// help Menu

		helpMenu.add(readme);
		helpMenu.add(getAbout());

		// add menu item to menu bar
		menuBar.add(gameMenu);
		menuBar.add(settingsMenu);
		menuBar.add(helpMenu);

		setJMenuBar(menuBar);

		// Status Bar
		horizontalWrapper = new JPanel();
		horizontalWrapper.setLayout(new BoxLayout(horizontalWrapper, BoxLayout.X_AXIS));
		horizontalWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

		// ---- Turn Panel
		turnPanel = new JPanel();
		turnPanel.setLayout(new BoxLayout(turnPanel, BoxLayout.Y_AXIS));
		turnPanel.setBorder(BorderFactory.createTitledBorder(messages.getString("label.turn")));
		turnPanel.setMaximumSize(new Dimension(800, 80));
		// show the cuurent player
		currentPlayerLabel = new JLabel(messages.getString("label.currentPlayer") + ": 1", JLabel.CENTER);
		currentPlayerLabel.setFont(new Font("Arial", Font.BOLD, 16));
		currentPlayerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		turnPanel.add(currentPlayerLabel);

		// --- Turn Timer Label ---
		turnTimerLabel = new JLabel("Time left: 20s", JLabel.CENTER);
		turnTimerLabel.setFont(new Font("Arial", Font.BOLD, 16));
		turnTimerLabel.setForeground(Color.DARK_GRAY);
		turnTimerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		turnPanel.add(turnTimerLabel);

		
		// Draw Pile
		drawpile = new ImageIcon("images/pile1.jpg");
		d1 = drawpile.getImage().getScaledInstance(150, 180, Image.SCALE_SMOOTH);
		drawPileImage = new JLabel(new ImageIcon(d1));
		drawPileImage.setToolTipText("Draw a card:)");
		drawPileImage.setAlignmentX(Component.CENTER_ALIGNMENT);

		// count the card remaining to draw
		drawPileLabel = new JLabel(messages.getString("label.drawPileCount") + "44");
		drawPileLabel.setFont(new Font("Arial", Font.PLAIN, 14));
		drawPileLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Put image of the card from the back + label together
		drawPileBox = new JPanel();
		drawPileBox.setLayout(new BoxLayout(drawPileBox, BoxLayout.Y_AXIS));
		drawPileBox.add(drawPileImage);
		drawPileBox.add(Box.createVerticalStrut(5)); // spacing
		drawPileBox.add(drawPileLabel);

		// ---- Dice panel
		dicePanel = new JPanel();
		dicePanel.setLayout(new BoxLayout(dicePanel, BoxLayout.Y_AXIS));
		dicePanel.setBorder(BorderFactory.createTitledBorder(messages.getString("label.dice")));
		dicePanel.setMaximumSize(new Dimension(450, 120));

		// dice outcome 1 or 0
		//diceValueLabel = new JLabel("0", JLabel.CENTER);
		//diceValueLabel.setFont(new Font("Arial", Font.BOLD, 35));
		//diceValueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// button to roll the dice
		rollDiceButton = new JButton(messages.getString("label.dice")+ ": --");
		rollDiceButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		rollDiceButton.setMaximumSize(new Dimension(500, 40));// size of the button
		rollDiceButton.setToolTipText("Click to roll");// instraction

		// apply the dice component inside the dice panel
		//dicePanel.add(diceValueLabel);
		dicePanel.add(Box.createVerticalStrut(10));
		dicePanel.add(rollDiceButton);

		// ---- Center Wrapper (Turn + Dice) ----
		centerWrapper = new JPanel();
		centerWrapper.setLayout(new BoxLayout(centerWrapper, BoxLayout.Y_AXIS));
		centerWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

		centerWrapper.add(turnPanel);
		centerWrapper.add(Box.createVerticalStrut(10));
		centerWrapper.add(dicePanel);

		// ---- Discard Pile -- the played card will be there
		discardpile = new ImageIcon("images/pile3.jpg");
		d2 = discardpile.getImage().getScaledInstance(150, 180, Image.SCALE_SMOOTH);
		discardPileImage = new JLabel(new ImageIcon(d2));
		discardPileImage.setAlignmentX(Component.CENTER_ALIGNMENT);

		discardPileLabel = new JLabel(messages.getString("label.discardPileCount") + " 0");
		discardPileLabel.setFont(new Font("Arial", Font.PLAIN, 14));
		discardPileLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		discardPileBox = new JPanel();
		discardPileBox.setLayout(new BoxLayout(discardPileBox, BoxLayout.Y_AXIS));
		discardPileBox.add(discardPileImage);
		discardPileBox.add(Box.createVerticalStrut(5));
		discardPileBox.add(discardPileLabel);

		// ---- Assemble Status Bar using GridLayout ----
		statusContent = new JPanel();
		statusContent.setLayout(new BoxLayout(statusContent, BoxLayout.X_AXIS));

		statusContent.add(drawPileBox);
		statusContent.add(Box.createHorizontalStrut(20));
		statusContent.add(centerWrapper);
		statusContent.add(Box.createHorizontalStrut(20));
		statusContent.add(discardPileBox);

		statusWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
		statusWrapper.add(statusContent);

		statusPanel.setLayout(new BorderLayout());
		statusPanel.add(statusWrapper, BorderLayout.CENTER);

		
		// === Play / Pause Button ===
		ImageIcon playIcon = new ImageIcon("images/play.png");
		ImageIcon pauseIcon = new ImageIcon("images/pause.png");

		// scale them once
		Image playImg = playIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
		Image pauseImg = pauseIcon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
		playIconScaled = new ImageIcon(playImg);
		pauseIconScaled = new ImageIcon(pauseImg);

		// start in play mode
		playPauseButton = new JButton(playIconScaled);
		playPauseButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		playPauseButton.setPreferredSize(new Dimension(70, 70));
		playPauseButton.setToolTipText("Start or Pause the game");


		// Wrapper panel below the board for the play button
		JPanel playButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
		playButtonPanel.add(playPauseButton);

		// --- Create a wrapper to hold the board and play button together ---
		JPanel boardWrapper = new JPanel(new BorderLayout());

		// keep board centered and fixed height
		boardPanel.setPreferredSize(new Dimension(900, 450));
		boardWrapper.add(boardPanel, BorderLayout.CENTER);

		// create a small panel for Play/Pause button below the board
		playButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
		playButtonPanel.add(playPauseButton);

		// add button panel to bottom of wrapper
		boardWrapper.add(playButtonPanel, BorderLayout.SOUTH);

		// add wrapper to the center of the frame
		add(boardWrapper, BorderLayout.CENTER);


		// ---- Add everything to frame ----
		add(player1Panel, BorderLayout.WEST);
		add(player2Panel, BorderLayout.EAST);
		add(statusPanel, BorderLayout.SOUTH);

		setVisible(true); // show window


	}

	/**
	 * private method to set and apply the look and feel with checking errror
	 *
	 * @param lafClassName - the name of look and feel to apply
	 */
	public void setLookAndFeel(String lafClassName) {
		try {
			UIManager.setLookAndFeel(lafClassName);
			SwingUtilities.updateComponentTreeUI(this);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Unable to apply Look and Feel: " + ex.getMessage());
		}
	}


	/**
	 * private method to change the language of the game
	 * 
	 * @param locale - the properties file to set and change the language(dictionary
	 *               file)
	 */
	public void switchLanguage(Locale locale) {
		messages = ResourceBundle.getBundle("resources.QGameMessages", locale);
		JOptionPane.showMessageDialog(this, messages.getString("msg.languageChanged"));

		// Update top-level menus
		gameMenu.setText(messages.getString("menu.game"));
		settingsMenu.setText(messages.getString("menu.settings"));
		helpMenu.setText(messages.getString("menu.help"));
		languageMenu.setText(messages.getString("menu.language"));
		appearanceMenu.setText(messages.getString("menu.appearance"));
		colorsMenu.setText(messages.getString("menu.colors"));

		// Update submenu items
		start.setText(messages.getString("menu.start"));
		finish.setText(messages.getString("menu.finish"));
		readme.setText(messages.getString("menu.readme"));
		getAbout().setText(messages.getString("menu.about"));

		// Update Main menu
		JMenuBar menuBar = getJMenuBar();
		((JMenu) menuBar.getMenu(0)).setText(messages.getString("menu.game"));
		((JMenu) menuBar.getMenu(1)).setText(messages.getString("menu.settings"));
		((JMenu) menuBar.getMenu(2)).setText(messages.getString("menu.help"));

		// Update Titles
		player1Panel.setBorder(BorderFactory.createTitledBorder(messages.getString("panel.player1")));
		player2Panel.setBorder(BorderFactory.createTitledBorder(messages.getString("panel.player2")));
		boardPanel.setBorder(BorderFactory.createTitledBorder(messages.getString("panel.board")));
		statusPanel.setBorder(BorderFactory.createTitledBorder(messages.getString("panel.status")));

		// TouchDowns
		player1TouchdownLabel.setText(messages.getString("label.touchdown") + ":" + 0);
		player2TouchdownLabel.setText(messages.getString("label.touchdown") + ":" + 0);

		// turn panel
		turnPanel.setBorder(BorderFactory.createTitledBorder(messages.getString("label.turn")));
		currentPlayerLabel.setText(messages.getString("label.currentPlayer") + ": 1");
		// cards opptions
		drawPileLabel.setText(messages.getString("label.drawPileCount") + "44");
		discardPileLabel.setText(messages.getString("label.discardPileCount") + "0");

		// dice panel
		dicePanel.setBorder(BorderFactory.createTitledBorder(messages.getString("label.dice")));
		rollDiceButton.setText(messages.getString("label.rollDice"));

	}


	/**
	 * choose custome colors 
	 */
	public void customCol() 
	{	
		chosen = JColorChooser.showDialog(this, "Choose a Custom Color", boardPanel.getBackground());
		if (chosen != null) 
		{
			// Apply the chosen color to board and players panels
			boardPanel.setBackground(chosen);
			player1Panel.setBackground(chosen);
			player2Panel.setBackground(chosen);
			statusPanel.setBackground(chosen);

			for (Component comp : statusPanel.getComponents()) 
			{
				if (comp instanceof JPanel) 
				{
					comp.setBackground(chosen);
					for (Component inner : ((JPanel) comp).getComponents()) 
					{
						if (inner instanceof JPanel) { 
							inner.setBackground(chosen);
						}
					}
				}
			}

		}
	}


	/**
	 * private method for msg in about window in menu
	 */
	public void showAboutDialog() {

		String message = """
				QTouch - Qubit TouchDown
				Course: CST8221 -JAP
				Assignment 2 (Basic Interface)

				Author: Vishwa Gajera | Muna Abdbaker
				Version: 1.0
				Description : Basic GUI layout for QTouch game
				""";
		JOptionPane.showMessageDialog(this, message, "About QTouch", JOptionPane.INFORMATION_MESSAGE);
	}

	/**
	 * updates the dice button text to show the automatic roll result (0 or 1).
	 * @param value The dice result (0 or 1). Use -1 for initial/pre-game state.
	 */
	public void setDiceValue(int value) {
		 String display;
		    if (value == -1) {
		        display = "Dice: --"; // Pre-game state
		    } else {
		        display = "Dice: " + String.valueOf(value);
		    }
		    rollDiceButton.setText(display);
	}

	/**
	 * Updates the timer label text each second.
	 * Called by the Controller.
	 * @param secondsLeft seconds remaining for current player
	 */
	public void updateTimerLabel(int secondsLeft) {
	    if (secondsLeft <= 5) {
	        turnTimerLabel.setForeground(Color.RED);
	    } else {
	        turnTimerLabel.setForeground(Color.DARK_GRAY);
	    }
	    turnTimerLabel.setText("Time left: " + secondsLeft + "s");
	}


	/**
	 * Shows a dialog when the timer runs out.
	 * Called by the Controller when a player’s time expires.
	 */
	public void showTimeUpMessage() {
	    JOptionPane.showMessageDialog(this,
	        "⏰ Time's up! Turn skipped.",
	        "Turn Timeout",
	        JOptionPane.WARNING_MESSAGE);
	}

	
	/**
	 * change the image when click
	 * @param e the event
	 * @param k image lable 
	 */
	public void changePic(MouseEvent e, JLabel k) {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Select a new image");
		int result = chooser.showOpenDialog(this);
		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = chooser.getSelectedFile();
			ImageIcon newIcon = new ImageIcon(selectedFile.getAbsolutePath());

			Image scaledImage = newIcon.getImage().getScaledInstance(150, 200, Image.SCALE_SMOOTH);
			k.setIcon(new ImageIcon(scaledImage));
		}
	}

	/**
	 * edit the name lable when click
	 * @param e the event 
	 * @param k the editable lable 
	 */
	public void changeName(MouseEvent e,JLabel k) {
		String newName = JOptionPane.showInputDialog(this, "Enter new label name:", k.getText());
		if (newName != null && !newName.trim().isEmpty()) {
			k.setText(newName);} }


	/**
	 * * Updates the board background image and forces the panel to repaint.  
	 * * @param newImagePath The new path of the board image.
	 * .  
	 */
	public void updateBoardimg(String newImag) {
		// 1. Load the new image path
		boardIcon = new ImageIcon(newImag);

		boardBackground = boardIcon.getImage().getScaledInstance(900, 400, Image.SCALE_SMOOTH);

		SwingUtilities.invokeLater(() -> {
			boardPanel.revalidate();
			boardPanel.repaint(); // Forces the custom paint method to execute
		});
	}

	/**
	 * Updates the image and count of the discard pile.
	 * @param lastPlayedCardImgPath The image path of the last played card.
	 * @param count The current count of cards in the discard pile.
	 */
	public void updateDiscardPile(String lastPlayedCardImgPath, int count) {
		// Load and scale the new discard image
		discardpile = new ImageIcon(lastPlayedCardImgPath);
		d2 = discardpile.getImage().getScaledInstance(150, 180, Image.SCALE_SMOOTH);

		// Update the existing discardPileImage JLabel with the new icon
		discardPileImage.setIcon(new ImageIcon(d2));

		// Update the count label
		discardPileLabel.setText(messages.getString("label.discardPileCount") + " " + count);

		// Force the box to refresh
		discardPileBox.revalidate();
		discardPileBox.repaint();
	}


	/**
	 * Updates all dynamic parts of the view (Board, Scores, Piles, Hands, Turn).
	 * This method is called by the Controller after every major game action.
	 * @param boardImgPath updated board img
	 * @param p1Score touchdown for player1
	 * @param p2Score touchdown for player2
	 * @param drawCount draw pile- how many cards left?
	 * @param discardCount dicard cards - how many cards are played
	 * @param currentPlayer player turn
	 * @param p1Hand player 1 cards
	 * @param p2Hand player 2 cards
	 * @param lastPlayedCardImgPath the card in dicard pile 
	 * @param onCardClick 
	 */
	public void updateGameView(
			String boardImgPath, int p1Score, int p2Score, int drawCount, int discardCount,
			int currentPlayer, List<Card> p1Hand, List<Card> p2Hand, String lastPlayedCardImgPath,
			java.util.function.Consumer<Card> onCardClick) {

		// 1. Update Board Image
		updateBoardimg(boardImgPath);

		// 2. Update Scores
		player1TouchdownLabel.setText(messages.getString("label.touchdown") + ": " + p1Score);
		player2TouchdownLabel.setText(messages.getString("label.touchdown") + ": " + p2Score);

		// 3. Update Piles
		drawPileLabel.setText(messages.getString("label.drawPileCount") + " (" + drawCount+ ")");
		if (lastPlayedCardImgPath != null) {
			updateDiscardPile(lastPlayedCardImgPath, discardCount);
		} else {
			// Initial state where no card has been played yet
			discardPileLabel.setText(messages.getString("label.discardPileCount") + " 0");
		}

		// 4. Update Current Player Status and Hand Visibility
		currentPlayerLabel.setText(messages.getString("label.currentPlayer") + ": " + currentPlayer);
		// Update colors (This needs to be done consistently)
		player1NameLabel.setForeground(currentPlayer == 1 ? Color.RED : Color.BLUE);
		player2NameLabel.setForeground(currentPlayer == 2 ? Color.RED : Color.BLUE);

		highlightActivePlayer(currentPlayer);
		displayPlayerCards(p1Hand,p2Hand, onCardClick);
	}


	public void displayPlayerCards(List<Card> p1Hand, List<Card> p2Hand, java.util.function.Consumer<Card> onCardClick) {
		player1CardsPanel.removeAll();
		player2CardsPanel.removeAll();

		for (Card c : p1Hand) {
			JButton btn = createCardButton(c, onCardClick);
			player1CardsPanel.add(btn);
		}

		for (Card c : p2Hand) {
			JButton btn = createCardButton(c, onCardClick);
			player2CardsPanel.add(btn);
		}

		revalidate();
		repaint();
	}

	private JButton createCardButton(Card card, java.util.function.Consumer<Card> onCardClick) {
		ImageIcon icon = new ImageIcon(card.getImg());
		Image scaled = icon.getImage().getScaledInstance(80, 100, Image.SCALE_SMOOTH);
		JButton btn = new JButton(new ImageIcon(scaled));
		btn.setPreferredSize(new Dimension(80, 100));
		btn.setBorder(BorderFactory.createEmptyBorder());
		btn.setContentAreaFilled(false);
		btn.addActionListener(e -> onCardClick.accept(card));
		return btn;
	}

	public void highlightActivePlayer(int player) {
		Color activeColor = Color.RED.darker();


		// Reset borders first (using TitleBorder for consistency, even if text might be static/recycled)
		player1Panel.setBorder(BorderFactory.createTitledBorder("Player 1"));
		player2Panel.setBorder(BorderFactory.createTitledBorder("Player 2"));

		if (player == 1) {
			player1Panel.setBorder(BorderFactory.createLineBorder(activeColor, 4));
		} else if (player == 2) {
			player2Panel.setBorder(BorderFactory.createLineBorder(activeColor, 4));
		}

		player1Panel.revalidate();
		player2Panel.revalidate();
		player1Panel.repaint();
		player2Panel.repaint();
	}

	/**
	 * getters 
	 * @return
	 */
	public JMenuItem getStart() {return start;}
	public JMenuItem getPause() {return pause;}
	public JMenuItem getFinish() {return finish;}
	public JMenuItem getAbout(){ return about; }
	public JMenuItem getEnglish(){ return english; }
	public JMenuItem getFrench(){ return french; }
	public JMenuItem getMetal(){ return metal; }
	public JMenuItem getNimbus(){ return nimbus; }
	public JMenuItem getMotif(){ return motif; }
	public JMenuItem getWindows0(){ return windows; }
	public JMenuItem getCustomColor(){ return customColor; }
	public JMenuItem getSave() {return save;}
	public JButton getRollDiceButton(){return rollDiceButton;}
	public JLabel getPlayer1NameLabel() {return player1NameLabel;}
	public JLabel getPlayer2NameLabel() {return player2NameLabel;}
	public JLabel getPlayer1ImageLabel() {return player1ImageLabel;}
	public JLabel getPlayer2ImageLabel() {return player2ImageLabel;}
	public ImageIcon getBoardIcon() {return boardIcon;}
	public JButton getCardButton() { return cardButton;}
	public void setCardButton(JButton cardButton) {this.cardButton = cardButton;}
	public JMenuItem getLoad() { return load; }
	/**
	 * Returns the Play/Pause button for controller use.
	 * @return the play/pause JButton
	 */
	public JButton getPlayPauseButton() {
	    return playPauseButton;
	}

	/**
	 * Changes the play/pause button to the play icon.
	 */
	public void showPlayIcon() {
	    playPauseButton.setIcon(playIconScaled);
	}

	/**
	 * Changes the play/pause button to the pause icon.
	 */
	public void showPauseIcon() {
	    playPauseButton.setIcon(pauseIconScaled);
	}










	/**public void updateDiscardPile(String s) { // this will not show cards 
			discardpile = new ImageIcon(s);
			d2 = discardpile.getImage().getScaledInstance(150, 180, Image.SCALE_SMOOTH);
			discardPileImage = new JLabel(new ImageIcon(d2));
			discardPileImage.setAlignmentX(Component.CENTER_ALIGNMENT);

		}**/

	/**
	 * Updates all dynamic parts of the view (Board, Scores, Piles, Hands, Turn).
	 * This method is called by the Controller after every major game action.
	 */

	/**  private void displayPlayerHand(JPanel cardsPanel, List<Card> hand, java.util.function.Consumer<Card> onCardClick) {

		        cardsPanel.removeAll();



		        for (Card c : hand) {

		            JButton btn = createCardButton(c, onCardClick);

		            cardsPanel.add(btn);

		        }

		        SwingUtilities.invokeLater(() -> {

		cardsPanel.revalidate();

		cardsPanel.repaint();

		});

		    }*/

	/**
	 * 
	 * the end message will show the dialge thats says Congrats to the winner
	 * @param message Congrats message 
	 * @param win winner player 
	 */
	public void updateStatus(String message, int win) {
		ImageIcon scaledIconWin = new ImageIcon((win == 1?scaled1:scaled2 ));
		  JOptionPane.showMessageDialog(this,
                  message," Winner!!!", JOptionPane.INFORMATION_MESSAGE,scaledIconWin);
      
	
	}



}
