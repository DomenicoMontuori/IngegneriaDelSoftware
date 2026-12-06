package it.unisa.db;

/**
 * Rappresentazione di una tabella in un database
 * Fornisce le più generiche funzioni per interagire con essa
 * gestendola sulla base della classe passata  
 * @param <T> Classe descrittiva del tipo della tabella a cui la classe si lega
 */
public interface ArchivioSingolo<T> {
    /**
     * Inserisce il parametro preso nella tabella associata
     * 
     * È possibile inserire solo un oggetto il cui identificativo non sia presente in tabella
     * 
     * @param obj Ciò che va inserito in tabella
     * @return Il parametro inserito, {@code null} se l'inserimento fallisce
     */
    T insert(T obj);
    /**
     * Modifica il parametro cercandolo nella tabella associata
     * 
     * È possibile modificare solo un oggetto il cui identificativo trovi riscontro in tabella
     * 
     * @param obj Ciò che va modificato in tabella
     * @return Il parametro modificato, {@code null} se la modifica fallisce
     */
    T edit(T obj);
    /**
     * Elimina il parametro dalla tabella associata
     * 
     * @param obj Ciò che si vuole rimuovere
     * @return Il parametro rimosso, {@code obj} se era stato già rimosso, {@code null} se la rimozione fallisce
     */
    T remove(T obj);
    /**
     * Ritorna la collezione degli elementi salvata nella tabella
     * @param <T> La collezione ritornata è associata al tipo associato all'archivio
     * @return la collezione degli elementi salvata nella tabella
     */
    Iterable<T> getAll();
}
