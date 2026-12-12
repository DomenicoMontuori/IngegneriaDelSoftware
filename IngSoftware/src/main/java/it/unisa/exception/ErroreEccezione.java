package it.unisa.exception;

/**
 * Rappresenta un errore che può essere lanciato verso l'applicazione di JavaFX
 */
public class ErroreEccezione extends Exception {
    private String message;
    public ErroreEccezione(String message) {super(message);this.printStackTrace();}
    
    @Override 
	public String getMessage() {
        return message;
    }
}
