package it.unisa.exception;

/**
 * Rappresenta un errore che può essere lanciato verso l'applicazione di JavaFX
 */
public class ErroreEccezione extends NotificaEccezione {
    private String message;
    public ErroreEccezione(String message) {super(message);}
    
    @Override 
	public String getMessage() {
        return message;
    }
}
