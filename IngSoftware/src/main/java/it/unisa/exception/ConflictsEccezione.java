package it.unisa.exception;

import java.util.Set;

/**
 * Rappresenta un errore che può essere lanciato verso l'applicazione di JavaFX
 */
public class ConflictsEccezione extends ErroreEccezione {
    private String message;
    private Set<Integer> conflitti;
    public ConflictsEccezione(String message, Set<Integer> conflitti) {super(message);this.conflitti=conflitti;}
    
    @Override 
	public String getMessage() {
        return message;
    }
    public Set<Integer> getConflitti() {
        return this.conflitti;
    }
}
