package it.unisa.db;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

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
        + " email  git submodule status VARCHAR(150) NOT NULL PRIMARY KEY,"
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
     * @param db utilizzato per aprire una connessione. {@code "jdbc:sqlite:archivio.db"}
     * @throws SQLException
    */
    public Archivio(String db) throws SQLException {
        // var url = "jdbc:sqlite:my.db"; new Archivio(url);
        StringBuilder url = new StringBuilder("jdbc:sqlite:");
        try {
            Path location = Paths.get(
                Archivio.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
            url.append((Files.isRegularFile(location) ? location.getParent() : location).resolve(db));
        } catch (URISyntaxException e) {
            url.append(db);
        }
        this.conn = DriverManager.getConnection(url.toString());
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
    public boolean insertAula(Aula aula) {return this.aula.insert(aula)!=null;}
    /**
     * Inserisce nel database un nuovo docente passato come parametro
     * 
     * È possibile inserire un docente se e solo se non esiste in memoria un altro docente con la stessa email istituzionale.
     * 
     * @param docente Il docente da inserire
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean insertDocente(Docente docente) {return this.docente.insert(docente)!=null;}
    /**
     * Inserisce nel database una nuova prenotazione passata come parametro
     * 
     * È possibile inserire una prenotazione se e solo se non esiste in memoria un altra prenotazione che si sovrapporebbe.
     * 
     * @param prenotazione La prenotazione da inserire
     * @return {@code true} se la prenotazione è stata inserita, {@code false} se l'inserimento fallisce
     * @see @ref sovrapposizioneprenotazione
     */
    public boolean insertPrenotazione(Prenotazione prenotazione) {return this.prenotazione.insert(prenotazione)!=null;}
    
    /**
     * Inserisce tutte le prenotazioni di una serie
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @return {@code true} se le prenotazioni sono state inserite, {@code false} se l'inserimento fallisce
     */
    public boolean insertSerie(Prenotazione prima_prenotazione) {return this.prenotazione.insert(prima_prenotazione)!=null;}

    /**
     * (Overload) Inserisce nel database una nuova aula passata come parametro.
     * 
     * È possibile inserire un'aula se e solo se non esiste in memoria un'altra aula con lo stesso codice identificativo {@link Aula#getCodice()}
     * 
     * 
     * @param aula L'aula da inserire
     * @return {@code true} se l'aula è stata inserita, {@code false} se l'inserimento fallisce
     */
    public boolean insert(Aula aula) {return this.aula.insert(aula)!=null;}
    /**
     * (Overload) Inserisce nel database un nuovo docente passato come parametro
     * 
     * È possibile inserire un docente se e solo se non esiste in memoria un altro docente con la stessa email istituzionale. {@link Docente#getEmail()}
     * 
     * @param docente Il docente da inserire
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean insert(Docente docente) {return this.docente.insert(docente)!=null;}
    /**
     * (Overload) Inserisce nel database una nuova prenotazione passata come parametro
     * 
     * È possibile inserire una prenotazione se e solo se non esiste in memoria un altra prenotazione che si sovrapporebbe.
     * 
     * @param prenotazione La prenotazione da inserire
     * @return {@code true} se la prenotazione è stata inserita, {@code false} se l'inserimento fallisce
     * @see @ref sovrapposizioneprenotazione
     */
    public boolean insert(Prenotazione prenotazione) {return this.prenotazione.insert(prenotazione)!=null;}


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
     * @return {@code true} se l'aula è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean editAula(Aula aula_modificata) {return this.aula.edit(aula_modificata)!=null;} 
    /**
     * Modifica un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un docente se e solo se esiste in memoria un docente con uno stesso {@link Docente#getEmail()}
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean editDocente(Docente docente_modificata) {return this.docente.edit(docente_modificata)!=null;} 
    /**
     * Modifica una prenotazione presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare una prenotazione se e solo se esiste in memoria una prenotazione con uno stesso {@link Prenotazione#getIdPrenotazione()}
     * 
     * @param penotazione_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stata modificata, {@code false} se la modifa fallisce
     */
    public boolean editPrenotazione(Prenotazione prenotazione_modificata) {return this.prenotazione.edit(prenotazione_modificata)!=null;} 

    /**
     * (Overload) Modifica un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un'aula se e solo se esiste in memoria un'aula con uno stesso {@link Aula#getCodice()}
     * 
     * @param aula_modificata Aula con i valori da modificare
     * @return {@code true} se l'aula è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean edit(Aula aula_modificata) {return this.aula.edit(aula_modificata)!=null;} 
    /**
     * (Overload) Modifica un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un docente se e solo se esiste in memoria un docente con uno stesso {@link Docente#getEmail()}
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean edit(Docente docente_modificata) {return this.docente.edit(docente_modificata)!=null;} 
    /**
     * (Overload) Modifica una prenotazione presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare una prenotazione se e solo se esiste in memoria una prenotazione con uno stesso {@link Prenotazione#getIdPrenotazione()}
     * 
     * @param penotazione_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stata modifica, {@code false} se la modifica fallisce
     */
    public boolean edit(Prenotazione prenotazione_modificata) {return this.prenotazione.edit(prenotazione_modificata)!=null;} 

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * 
     * @param aula_da_rimuovere Aula da rimuovere
     * @return {@code true} se l'aula è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removeAula(Aula aula_da_rimuovere) {return this.aula.remove(aula_da_rimuovere)!=null;} 
    /**
     * Rimuove un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * 
     * @param docente_da_rimuovere Docente da rimuovere
     * @return {@code true} se il docente è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removeDocente(Docente docente_da_rimuovere) {return this.docente.remove(docente_da_rimuovere)!=null;} 
    /**
     * Rimuove una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * 
     * @param penotazione_da_rimuovere Preotazione da rimuovere
     * @return {@code true} se la prenotazione è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removePrenotazione(Prenotazione penotazione_da_rimuovere) {return this.prenotazione.remove(penotazione_da_rimuovere)!=null;} 

    /**
     * Rimuove tutte le prenotazioni il cui id della serie combacia con l'argomento passato
     * @param idSerie id della serie da rimuovere
     * @return {@code true} se le prenotazioni sono state rimosse, {@code false} se la rimozione fallisce
     */
    public boolean removeSerie(int idSerie) {return this.prenotazione.removeByCustomFilter("idPrimaPrenotazioneRicorrente",String.valueOf(idSerie));}

    /**
     * (Overload) Rimuove un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * 
     * @param aula_da_rimuovere Aula da rimuovere
     * @return {@code true} se l'aula è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean remove(Aula aula_da_rimuovere) {return this.aula.remove(aula_da_rimuovere)!=null;} 
   /**
     * (Overload) Rimuove un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * 
     * @param docente_da_rimuovere Docente con i valori da modificare
     * @return {@code true} se il docente è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean remove(Docente docente_da_rimuovere) {return this.docente.remove(docente_da_rimuovere)!=null;} 
    /**
     * (Overload) Rimuove una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * 
     * @param penotazione_da_rimuovere Preotazione da rimuovere
     * @return {@code true} se la prenotazione è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean remove(Prenotazione penotazione_da_rimuovere) {return this.prenotazione.remove(penotazione_da_rimuovere)!=null;} 



    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le aule presenti in memoria
     * @return La lista di tutte le aule presenti in memoria
     */
    public Iterable<Aula> getAule() {return new ArrayList<Aula>();}
    /**
     * Ottiene la lista di tutti i docenti presenti in memoria
     * @return La lista di tutti i docenti presenti in memoria
     */
    public Iterable<Docente> getDocente() {return new ArrayList<Docente>();}

    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione() {return new ArrayList<Prenotazione>();}
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra l'istante di tempo {@code now()} e quello passato come parametro 
     * 
     * @param dataEOraFine Data di fine dell'intervallo di ricerca
     * 
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione(LocalDateTime dataEOraFine) {return new ArrayList<Prenotazione>();}
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra gli istanti di tempo passati come parametro
     * 
     * @param dataEOraInizio Data di inizio dell'intervallo di ricerca
     * @param dataEOraFine Data di fine dell'intervallo di ricerca
     * 
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {return new ArrayList<Prenotazione>();}

    /********************************************************************************************************************
     * Non prenotati
     ********************************************************************************************************************/
    /**
     * Cerca aule disponibili in un dato intervallo di tempo
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return lista delle aule disponibili per quell'intervallo
     */
    public Iterable<Aula> getAuleLibere(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        return new ArrayList<Aula>();
    }
    /**
     * Cerca docenti disponibili in un dato intervallo di tempo
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return Lista dei docenti disponibili per quell'intervallo
     */
    public Iterable<Docente> getDocentiLiberi(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        return new ArrayList<Docente>();
    }

}

