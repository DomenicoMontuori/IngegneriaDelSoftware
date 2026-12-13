package it.unisa.exception;

/**
 * Rappresenta un errore che può essere lanciato verso l'applicazione di JavaFX
 */
public class ErroreEccezione extends Exception {
    private String message;
    public ErroreEccezione(String message) {super(message);this.printStackTrace();}
    /**
     * Costruttore utile al debug, esegue il print dell'eccezione passata. 
     * @param message
     * @param e
     */
    public ErroreEccezione(String message, Throwable e) {super(message);this.printStackTrace();e.printStackTrace();}
    
    @Override 
	public String getMessage() {
        return message;
    }
}
