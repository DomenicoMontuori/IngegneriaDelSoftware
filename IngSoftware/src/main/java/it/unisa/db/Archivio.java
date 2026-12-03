package it.unisa.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;

/**
 * Rappresenta il file database nel quale vengono salvati le aule, i docenti e le prenotazioni.
 * Si occupa di inizializzarlo, gestirlo e di mettere a disposizione 
 * tutte le funzioni di cui l'applicazione può necessitare.
 */
public class Archivio {
    /**
     * Schema di inizializzazione del database (SQLite).
     *
     * <p>Crea le seguenti tabelle:
     * <ul>
     *   <li>{@code Aula}: aule del dipartimento</li>
     *   <li>{@code Docente}: docenti responsabili delle attività</li>
     *   <li>{@code Prenotazione}: prenotazioni di un'aula, anche ricorrenti</li>
     * </ul>
     */
    private static final String[] SCHEMA = {
        "CREATE TABLE IF NOT EXISTS Aula ("
        + " codiceAula VARCHAR(100) NOT NULL PRIMARY KEY,"
        + " nome       VARCHAR(100),"
        + " edificio   VARCHAR(100),"
        + " piano      INT,"
        + " capienza   INT NOT NULL DEFAULT 1 CHECK (capienza > 0)"
        + ")",

        "CREATE TABLE IF NOT EXISTS Docente ("
        + " email   VARCHAR(150) NOT NULL PRIMARY KEY,"
        + " nome    VARCHAR(30),"
        + " cognome VARCHAR(30)"
        + ")",

        "CREATE TABLE IF NOT EXISTS Prenotazione ("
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
        + ")"
    };
    /**
     * Connessione aperta verso il database
     * il cui riferimento viene passato agli {@link ArchivioSingolo} 
     * quando inizializzati dal costruttore di {@link Archivio}
     */
    private final Connection conn;
    /**
     * Archivio singolo che si occupa di gestire le aule
     */
    private ArchivioSingolo<Aula> aula;
    /**
     * Archivio singolo che si occupa di gestire i docenti
     */
    private ArchivioSingolo<Docente> docente;
    /**
     * Archivio singolo che si occupa di gestire le prenotazioni
     */
    private ArchivioSingolo<Prenotazione> prenotazione;
    

    /**
     * Costruttore della classe Archivio, prende in ingresso un parametro {@code String}
     * che usa per aprire una connessione verso il database.
     * @param url utilizzato per aprire una connessione. {@code "jdbc:sqlite:archivio.db"}
     * @throws SQLException
    */
   Archivio(String url) throws SQLException {
        // var url = "jdbc:sqlite:my.db"; new Archivio(url);
        this.conn = DriverManager.getConnection(url);
        try {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON"); // before any transaction
                for (String sql : SCHEMA) {
                    st.execute(sql);
                }
            }
        } catch (SQLException | RuntimeException e) {
            conn.close();
            throw e;
        }
        this.aula = new ArchivioSingolo<Aula>(conn, "Aula");
        this.docente = new ArchivioSingolo<Docente>(conn, "Docente");
        this.prenotazione = new ArchivioSingolo<Prenotazione>(conn, "prenotazione");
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
     * @return {@code true} se l'aula è stata inserita, {@code false} se l'inserimento fallisce
     */
    public boolean inserisciAula(Aula aula) {return this.aula.insert(aula);}
    /**
     * Inserisce nel database un nuovo docente passato come parametro
     * 
     * È possibile inserire un docente se e solo se non esiste in memoria un altro docente con la stessa email istituzionale.
     * 
     * @param docente Il docente da inserire
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean inserisciDocente(Docente docente) {return this.docente.insert(docente);}
    /**
     * Inserisce nel database una nuova prenotazione passata come parametro
     * 
     * È possibile inserire una prenotazione se e solo se non esiste in memoria un altra prenotazione che si sovrapporebbe.
     * 
     * @param prenotazione
     * @return {@code true} se la prenotazione è stata inserita, {@code false} se l'inserimento fallisce
     * @see @ref sovrapposizioneprenotazione
     */
    public boolean inserisciPrenotazione(Prenotazione prenotazione) {return this.prenotazione.insert(prenotazione);}

    /**
     * (Sovraccarico) Inserisce nel database una nuova aula passata come parametro.
     * 
     * È possibile inserire un'aula se e solo se non esiste in memoria un'altra aula con lo stesso codice identificativo {@link Aula#getCodice()}
     * 
     * 
     * @param aula L'aula da inserire
     * @return {@code true} se l'aula è stata inserita, {@code false} se l'inserimento fallisce
     */
    public boolean inserisci(Aula aula) {return this.aula.insert(aula);}
    /**
     * (Sovraccarico) Inserisce nel database un nuovo docente passato come parametro
     * 
     * È possibile inserire un docente se e solo se non esiste in memoria un altro docente con la stessa email istituzionale. {@link Docente#getEmail()}
     * 
     * @param docente Il docente da inserire
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean inserisci(Docente docente) {return this.docente.insert(docente);}
    /**
     * (Sovraccarico) Inserisce nel database una nuova prenotazione passata come parametro
     * 
     * È possibile inserire una prenotazione se e solo se non esiste in memoria un altra prenotazione che si sovrapporebbe.
     * 
     * @param prenotazione
     * @return {@code true} se la prenotazione è stata inserita, {@code false} se l'inserimento fallisce
     * @see @ref sovrapposizioneprenotazione
     */
    public boolean inserisci(Prenotazione prenotazione) {return this.prenotazione.insert(prenotazione);}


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
     * @return {@code true} se l'aula è stata inserita, {@code false} se l'inserimento fallisce
     */
    public boolean modificaAula(Aula aula_modificata) {return this.aula.edit(aula_modificata);} 
    /**
     * Modifica un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un docente se e solo se esiste in memoria un docente con uno stesso {@link Docente#getEmail()}
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean modificaDocente(Docente docente_modificata) {return this.docente.edit(docente_modificata);} 
    /**
     * Modifica una prenotazione presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare una prenotazione se e solo se esiste in memoria una prenotazione con uno stesso {@link Prenotazione#getIdPrenotazione()}
     * 
     * @param penotazione_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean modificaPrenotazione(Prenotazione prenotazione_modificata) {return this.prenotazione.edit(prenotazione_modificata);} 

    /**
     * (Sovraccarico) Modifica un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un'aula se e solo se esiste in memoria un'aula con uno stesso {@link Aula#getCodice()}
     * 
     * @param aula_modificata Aula con i valori da modificare
     * @return {@code true} se l'aula è stata inserita, {@code false} se l'inserimento fallisce
     */
    public boolean modifica(Aula aula_modificata) {return this.aula.edit(aula_modificata);} 
    /**
     * (Sovraccarico) Modifica un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un docente se e solo se esiste in memoria un docente con uno stesso {@link Docente#getEmail()}
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean modifica(Docente docente_modificata) {return this.docente.edit(docente_modificata);} 
    /**
     * (Sovraccarico) Modifica una prenotazione presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare una prenotazione se e solo se esiste in memoria una prenotazione con uno stesso {@link Prenotazione#getIdPrenotazione()}
     * 
     * @param penotazione_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean modifica(Prenotazione prenotazione_modificata) {return this.prenotazione.edit(prenotazione_modificata);} 
}

