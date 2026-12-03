package it.unisa.db;

import java.sql.Connection;
import java.util.ArrayList;


/**
 * Rappresentazione di una tabella in un database
 * Fornisce le più generiche funzioni per interagire con essa
 * gestendola sulla base della classe passata come {@code <T>} 
 * @param <T> Classe descrittiva del tipo della tabella a cui la classe si lega
 */
public class ArchivioSingolo<T> {
    private final Connection conn;
    private final String nomeTabella;
    /**
     * Inizializza la classe prendeno come parametro la connessione verso il database e il nome della tabella a cui fare riferimento
     * @param conn Connessione sql verso il database
     * @param tableName Nome della tabella nel database
     */
    ArchivioSingolo(Connection conn, String tableName) {
        this.conn = conn;
        this.nomeTabella = tableName;
    }

    /**
     * Inserisce il parametro preso nella tabella associata
     * 
     * È possibile inserire solo un oggetto il cui identificativo non sia presente in tabella
     * 
     * @param obj Ciò che va inserito in tabella
     * @return {@code true} se il parametro è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean insert(T obj) {
        return false;
    }
    /**
     * Modifica il parametro cercandolo nella tabella associata
     * 
     * È possibile modificare solo un oggetto il cui identificativo trovi riscontro in tabella
     * 
     * @param obj Ciò che va modificato in tabella
     * @return {@code true} se il parametro è stato modificato, {@code false} se la modifica fallisce
     */
    public boolean edit(T obj) {
        return false;
    }
    /**
     * Elimina il parametro dalla tabella associata
     * 
     * @param obj Ciò che si vuole rimuovere
     * @return {@code true} se il parametro è stato rimosso o era già non presente, {@code false} se la rimozione fallisce
     */
    public boolean remove(T obj) {
        return false;
    }
    /**
     * Ritorna la collezione degli elementi salvata nella tabella
     * @param <T> La collezione ritornata è associata al tipo associato all'archivio
     * @return la collezione degli elementi salvata nella tabella
     */
    public static <T> Iterable<T> getAll() {
        return new ArrayList<T>();
    }

    /**
     * Rimuove tutti gli elementi il cui valore nella colonna parametro combacia con valore
     * 
     * @param parametro
     * @param valore
     * @return
     */
    public boolean removeByCustomFilter(String parametro, String valore) {
        // Implementa un remove aggiungendo "WHERE $1 = $2", [parametro,valore]
        throw new UnsupportedOperationException("Unimplemented method 'removeByCustomFilter'");
    }
}
