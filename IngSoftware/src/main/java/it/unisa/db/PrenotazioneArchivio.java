package it.unisa.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import it.unisa.models.Prenotazione;

/**
 * L'archivio che si occupa di gestire le prenotazioni salvate nella tabella {@code Prenotazione} del database.
 */
public class PrenotazioneArchivio implements ArchivioSingolo<Prenotazione> {
    /**
     * Connessione aperta verso il database, passata da {@link Archivio}
     */
    private final Connection conn;
    private final String sql_init = "CREATE TABLE IF NOT EXISTS Prenotazione ("
        + " idPrenotazione                INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " codiceAulaPrenotata           VARCHAR(100) NOT NULL,"
        + " emailDocenteResponsabile      VARCHAR(150) NOT NULL,"
        + " idPrimaPrenotazioneRicorrente INTEGER,"
        + " tipoAttivita                  VARCHAR(100) NOT NULL,"
        + " denominazioneAttivita         VARCHAR(100) NOT NULL,"
        + " dataEOraInizio                DATETIME NOT NULL,"
        + " dataEOraFine                  DATETIME NOT NULL,"
        + " dataFineSerie                 DATE,"
        + " CONSTRAINT ck_prenotazione_date"
        + "   CHECK (dataEOraFine > dataEOraInizio),"
        + " CONSTRAINT fk_prenotazione_aula"
        + "   FOREIGN KEY (codiceAulaPrenotata) REFERENCES Aula(codiceAula),"
        + " CONSTRAINT fk_prenotazione_docente"
        + "   FOREIGN KEY (emailDocenteResponsabile) REFERENCES Docente(email),"
        + " CONSTRAINT fk_prenotazione_prima_ricorrente"
        + "   FOREIGN KEY (idPrimaPrenotazioneRicorrente) REFERENCES Prenotazione(idPrenotazione)"
        + ")";

    /**
     * Inizializza con la connessione verso il database
     * @param conn Connessione sql verso il database
     * @throws SQLException 
     */
    PrenotazioneArchivio(Connection conn) throws SQLException {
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
     * Inserisce nel database una nuova prenotazione passata come parametro
     * 
     * È possibile inserire una prenotazione se e solo se non esiste in memoria un altra prenotazione che si sovrapporebbe.
     * 
     * @param prenotazione La prenotazione da inserire
     * @return Il parametro inserito, {@code null} se l'inserimento fallisce
     * @see @ref sovrapposizioneprenotazione
     */
    @Override
    public Prenotazione insert(Prenotazione prenotazione) {return null;}
    
    /**
     * Inserisce tutte le prenotazioni di una serie
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @return Le prenotazioni inserite, {@code null} se l'inserimento fallisce
     */
    public Iterable<Prenotazione> insertSerie(Prenotazione prima_prenotazione) {return null;}

    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare una prenotazione se e solo se esiste in memoria una prenotazione con uno stesso {@link Prenotazione#getIdPrenotazione()}
     * 
     * @param penotazione_modificata Docente con i valori da modificare
     * @return Il parametro modificato, {@code null} se la modifica fallisce
     */
    @Override 
    public Prenotazione edit(Prenotazione prenotazione_modificata) {return null;}

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * 
     * @param penotazione_da_rimuovere Preotazione da rimuovere
     * @return Il parametro rimosso, {@code obj} se era stato già rimosso, {@code null} se la rimozione fallisce
     */
    @Override 
    public Prenotazione remove(Prenotazione penotazione_da_rimuovere) {return null;}

    /**
     * Rimuove tutte le prenotazioni il cui id della serie combacia con l'argomento passato
     * @param idSerie id della serie da rimuovere
     * @return {@code true} se le prenotazioni sono state rimosse, {@code false} se la rimozione fallisce
     */
    public boolean removeSerie(int idSerie) {return false;}

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    @Override 
    public Iterable<Prenotazione> getAll() {return new ArrayList<Prenotazione>();}
}