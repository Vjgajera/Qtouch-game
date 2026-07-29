package qtouch;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;

/**
 * Splash class to show logo of the game with the team member
 * and downloading animation for 5 seconds
 */
public class QTouchSplash extends JWindow {
	/**
	 * constant
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Constractor set the splash panel and its components 
	 */
	public QTouchSplash() {
		JPanel splashPanel = new JPanel();
		splashPanel.setLayout(new BoxLayout(splashPanel, BoxLayout.Y_AXIS));

		// pic
		ImageIcon logo = new ImageIcon("images/logo.png");
		Image scaledImage = logo.getImage().getScaledInstance(300, 150, Image.SCALE_SMOOTH);
		JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
		imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Progress bar ribbon
		JProgressBar progressBar = new JProgressBar();
		progressBar.setIndeterminate(true);
		progressBar.setPreferredSize(new Dimension(300, 15));
		progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

		// names
		JLabel idLabel = new JLabel("Made by: Vishva & Muna");
		idLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
		idLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

		// Compound
		splashPanel.add(Box.createVerticalStrut(2));
		splashPanel.add(imageLabel);
		splashPanel.add(Box.createVerticalStrut(1));
		splashPanel.add(progressBar);
		splashPanel.add(Box.createVerticalStrut(1));
		splashPanel.add(idLabel);

		getContentPane().add(splashPanel);
		pack();
		setLocationRelativeTo(null);
	}

	/**
	 * set to visible for 5 seconds
	 * 
	 */
	public void showSplash() {
		setVisible(true);
		try {
			Thread.sleep(5000); // show for 5 seconds
		} catch (InterruptedException e) {
			e.getMessage();
		}
		dispose(); // close splash
	}
}