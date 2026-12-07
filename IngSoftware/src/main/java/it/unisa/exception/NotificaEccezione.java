package it.unisa.exception;

/**
 * Rappresenta la più generica eccezione che può essere lanciata verso l'applicazione di JavaFX
 */
public class NotificaEccezione extends Exception {
    private String message;
	NotificaEccezione(String message) {
        this.message=message;
	}
	public String getMessage() {
        return message;
    }
}
