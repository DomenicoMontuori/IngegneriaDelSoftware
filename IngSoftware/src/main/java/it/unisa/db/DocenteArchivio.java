package it.unisa.db;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;

import it.unisa.models.Docente;

/**
 * L'archivio che si occupa di gestire i docenti salvati nella tabella {@code Docente} del database.
 */
public class DocenteArchivio  implements ArchivioSingolo<Docente> {
    /**
     * Connessione aperta verso il database, passata da {@link Archivio}
     */
    private final Connection conn;

    /**
     * Inizializza con la connessione verso il database
     * @param conn Connessione sql verso il database
     */
    DocenteArchivio(Connection conn) {
        this.conn = conn;
    }

    /********************************************************************************************************************
     * Inserimento
     ********************************************************************************************************************/
    /**
     * Inserisce nel database un nuovo docente passato come parametro
     * 
     * È possibile inserire un docente se e solo se non esiste in memoria un altro docente con la stessa email istituzionale.
     * 
     * @param docente Il docente da inserire
     * @return Il parametro inserito, {@code null} se l'inserimento fallisce
     */
    @Override 
    public Docente insert(Docente docente) {return null;}

    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un docente se e solo se esiste in memoria un docente con uno stesso {@link Docente#getEmail()}
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @return Il parametro modificato, {@code null} se la modifica fallisce
     */
    @Override 
    public Docente edit(Docente docente_modificata) {return null;}

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * 
     * @param docente_da_rimuovere Docente da rimuovere
     * @return Il parametro rimosso, {@code obj} se era stato già rimosso, {@code null} se la rimozione fallisce
     */
    public Docente remove(Docente docente_da_rimuovere) {return null;}

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutti i docenti presenti in memoria
     * @return La lista di tutti i docenti presenti in memoria
     */
    @Override 
    public Iterable<Docente> getAll() {return new ArrayList<Docente>();}
}