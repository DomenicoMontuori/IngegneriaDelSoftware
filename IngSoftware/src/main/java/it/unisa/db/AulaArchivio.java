package it.unisa.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import it.unisa.models.Aula;

/**
 * Archivio che si occupa di gestire le aule salvate nella tabella {@code Aula} del database.
 */
public class AulaArchivio implements ArchivioSingolo<Aula> {
    /**
     * Connessione aperta verso il database, passata da {@link Archivio}
     */
    private final Connection conn;

    private final String sql_init = "CREATE TABLE IF NOT EXISTS Aula ("
        + " codiceAula VARCHAR(100) NOT NULL PRIMARY KEY,"
        + " nome       VARCHAR(100),"
        + " edificio   VARCHAR(100),"
        + " piano      INT,"
        + " capienza   INT NOT NULL DEFAULT 1 CHECK (capienza > 0)"
        + ")"; 
    /**
     * Inizializza con la connessione verso il database
     * @param conn Connessione sql verso il database
     * @throws SQLException 
     */
    AulaArchivio(Connection conn) throws SQLException {
        this.conn = conn;
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // before any transaction
            st.execute(this.sql_init);
        } catch (SQLException | RuntimeException e) {
            conn.close();
            throw e;
        }
    }

    /********************************************************************************************************************
     * Inserimento
     ********************************************************************************************************************/
    /**
     * Inserisce nel database una nuova aula passata come parametro.
     * 
     * È possibile inserire un'aula se e solo se non esiste in memoria un'altra aula con lo stesso codice identificativo
     * 
     * @param aula L'aula da inserire
     * @return Il parametro inserito, {@code null} se l'inserimento fallisce
     */
    @Override
    public Aula insert(Aula aula) {return null;}

    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un'aula se e solo se esiste in memoria un'aula con uno stesso {@link Aula#getCodice()}
     * 
     * @param aula_modificata Aula con i valori da modificare
     *@return Il parametro modificato, {@code null} se la modifica fallisce
     */
    @Override 
    public Aula edit(Aula aula_modificata) {return null;}

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * 
     * @param aula_da_rimuovere Aula da rimuovere
     * @return Il parametro rimosso, {@code aula_da_rimuovere} se era stato già rimosso, {@code null} se la rimozione fallisce
     */
    @Override
    public Aula remove(Aula aula_da_rimuovere) {return null;}

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le aule presenti in memoria
     * @return La lista di tutte le aule presenti in memoria
     */
    @Override 
    public Iterable<Aula> getAll() {return new ArrayList<Aula>();}
}