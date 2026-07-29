package qtouch;
/**
 * Exception handling for qtouch game 
 */
public class QTouchException extends Exception {

	/**
	 * deafult member
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * private msg
	 */
	private String msg = "";


	/**
	 * constructor - show the chosen message
	 * @param msg problem message
	 */
	public QTouchException(String msg) {
		this.msg = msg;
	}
	/**
	 * top level class msg 
	 * @param e exception type
	 */
	public QTouchException(Exception e) {
		msg = e.getMessage();

	}
	/**
	 * 
	 * @return massage
	 */
	public String getMsg() {
		return msg;
	}




}
