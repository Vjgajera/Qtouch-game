package qtouch;

import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import qtouch.controller.QTouchController;
import qtouch.model.QTouchModel;
import qtouch.view.QTouchView;

/**
 * Qubit touchdown game interface
 * 
 * @author Vishva;Muna
 */
public class QTouchGUI {
	
	private Consumer<String> gameUpdateCallback;
	
	/**
	 * Constructor with callback for game state updates
	 */
	public QTouchGUI(Consumer<String> callback) {
	    this.gameUpdateCallback = callback;
	    QTouchModel model = new QTouchModel();
	    QTouchView view = new QTouchView();
	    QTouchController controller = new QTouchController(model, view);
	    
	    // Pass callback to controller
	    controller.setGameUpdateCallback(callback);
	    
	    controller.initialize();
	}
	
	/**
	 * Constructor without callback (for standalone use)
	 */
	public QTouchGUI() {
	    this(null); // No callback
	}
	
	/**
	 * main to display the gui
	 * 
	 * @param args- taking array of String not used
	 * @throws QTouchException if any error happen
	 */
	public static void main(String[] args) throws QTouchException {
		QTouchSplash splash = new QTouchSplash();
		splash.showSplash();
		SwingUtilities.invokeLater(QTouchGUI::new);
	}
}