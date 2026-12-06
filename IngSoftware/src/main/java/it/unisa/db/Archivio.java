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
     * Inizializzazione dell'archivio che si occupa di gestire i dati salvati nel database sqlite e di rendere questi accessibili a tutta l'applicazione
     */
    public static Archivio gestioneArchivio;   
    /**
     * @post Inizializza gestioneArchivio chiamando il costruttore Archivio
     */
    static {
        try {
            gestioneArchivio = new Archivio("archivio.db");
        } catch (SQLException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
       
    // };
    /**
     * Connessione aperta verso il database
     * il cui riferimento viene passato alle tre implementazioni di {@link ArchivioSingolo}: {@link AulaArchivio},{@link DocenteArchivio},{@link PrenotazioneArchivio} 
     * quando inizializzati dal costruttore di {@link Archivio}
     */
    private final Connection conn;
    /**
     * Archivio singolo che si occupa di gestire le aule
     */
    private AulaArchivio aula;
    /**
     * Archivio singolo che si occupa di gestire i docenti
     */
    private DocenteArchivio docente;
    /**
     * Archivio singolo che si occupa di gestire le prenotazioni
     */
    private PrenotazioneArchivio prenotazione;
    

    /**
     * Costruttore della classe Archivio, prende in ingresso un parametro {@code String}
     * che usa per aprire una connessione verso il database.
     * @param db utilizzato per aprire una connessione. {@code "jdbc:sqlite:archivio.db"}
     * @post Sono inizializzati le tabelle per aula, docente e prenotazione
     * @throws SQLException La connessione termina e viene propagata l'eccezione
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
            }
            this.aula = new AulaArchivio(conn);
            this.docente = new DocenteArchivio(conn);
            this.prenotazione = new PrenotazioneArchivio(conn);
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
     * @pre La tabella delle aule deve essere inizializzata
     * @post L'aula esiste nella tabella
     * @return {@code true} se l'aula è stata inserita, {@code false} se l'inserimento fallisce
     */
    public boolean insertAula(Aula aula) {return this.aula.insert(aula)!=null;}
    /**
     * Inserisce nel database un nuovo docente passato come parametro
     * 
     * È possibile inserire un docente se e solo se non esiste in memoria un altro docente con la stessa email istituzionale.
     * 
     * @pre La tabella dei docenti deve essere inizializzata
     * @post Il docente esiste nella tabella
     * @param docente Il docente da inserire
     * @return {@code true} se il docente è stato inserito, {@code false} se l'inserimento fallisce
     */
    public boolean insertDocente(Docente docente) {return this.docente.insert(docente)!=null;}
    /**
     * Inserisce nel database una nuova prenotazione passata come parametro
     * 
     * È possibile inserire una prenotazione se e solo se non esiste in memoria un altra prenotazione che si sovrapporrebbe.
     * 
     * @pre La tabella delle prenotazioni deve essere inizializzata
     * @post La prenotazione esiste nella tabella
     * @param prenotazione La prenotazione da inserire
     * @return {@code true} se la prenotazione è stata inserita, {@code false} se l'inserimento fallisce
     * @see @ref sovrapposizioneprenotazione
     */
    public boolean insertPrenotazione(Prenotazione prenotazione) {return this.prenotazione.insert(prenotazione)!=null;}
    
    /**
     * Inserisce tutte le prenotazioni di una serie
     * @pre La tabella delle prenotazioni deve essere inizializzata
     * @post Le prenotazioni sono state inserite nella tabella
     * @param prenotazione La prenotazione da inserire
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @return {@code true} se le prenotazioni sono state inserite, {@code false} se l'inserimento fallisce
     */
    public boolean insertSerie(Prenotazione prima_prenotazione) {return this.prenotazione.insert(prima_prenotazione)!=null;}


    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un'aula se e solo se esiste in memoria un'aula con uno stesso {@link Aula#getCodice()}
     * 
     * @pre La tabella delle aule deve essere inizializzata. L'aula esiste nella tabella.
     * @post L'aula è stata modificata. 
     * @param aula_modificata Aula con i valori da modificare
     * @return {@code true} se l'aula è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean editAula(Aula aula_modificata) {return this.aula.edit(aula_modificata)!=null;} 
    /**
     * Modifica un docente presente nell'archivio identificandolo con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare un docente se e solo se esiste in memoria un docente con uno stesso {@link Docente#getEmail()}
     * @pre La tabella dei docenti deve essere inizializzata. Il docente esiste nella tabella.
     * @post Il docente è stata modificato. 
     * @param docente_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean editDocente(Docente docente_modificata) {return this.docente.edit(docente_modificata)!=null;} 
    /**
     * Modifica una prenotazione presente nell'archivio identificandolo con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * e modificando i campi che differiscono.
     * 
     * È possibile modificare una prenotazione se e solo se esiste in memoria una prenotazione con uno stesso {@link Prenotazione#getIdPrenotazione()}
     * 
     * @pre La tabella delle prenotazioni deve essere inizializzata. La prenotazione deve esistere nella tabella.
     * @post La prenotazione è stata modificata.
     * @param penotazione_modificata Docente con i valori da modificare
     * @return {@code true} se il docente è stata modificata, {@code false} se la modifica fallisce
     */
    public boolean editPrenotazione(Prenotazione prenotazione_modificata) {return this.prenotazione.edit(prenotazione_modificata)!=null;} 

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * 
     * @pre La tabella delle aule deve essere inizializzata.
     * @post L'aula è stata rimossa dalla tabella.
     * @param aula_da_rimuovere Aula da rimuovere
     * @return {@code true} se l'aula è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removeAula(Aula aula_da_rimuovere) {return this.aula.remove(aula_da_rimuovere)!=null;} 
    /**
     * Rimuove un docente presente nell'archivio identificandola con il {@link Docente#getEmail()} del parametro
     * 
     * @pre La tabella dei docenti deve essere inizializzata.
     * @post Il docente è stato rimosso dalla tabella.
     * @param docente_da_rimuovere Docente da rimuovere
     * @return {@code true} se il docente è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removeDocente(Docente docente_da_rimuovere) {return this.docente.remove(docente_da_rimuovere)!=null;} 
    /**
     * Rimuove una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * 
     * @pre La tabella delle prentoazioni deve essere inizializzata.
     * @post La prenotazione è stata rimossa dalla tabella.
     * @param prenotazione_da_rimuovere Prenotazione da rimuovere
     * @return {@code true} se la prenotazione è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removePrenotazione(Prenotazione prenotazione_da_rimuovere) {return this.prenotazione.remove(prenotazione_da_rimuovere)!=null;} 

    /**
     * Rimuove tutte le prenotazioni il cui id della serie combacia con l'argomento passato
     * @pre La tabella delle prentoazioni deve essere inizializzata.
     * @post Le prenotazioni sono state rimossa dalla tabella.
     * @param idSerie id della serie da rimuovere
     * @param data_di_inizio data inclusa dalla quale iniziare a rimuovere le occorrenze della serie
     * @return {@code true} se le prenotazioni sono state rimosse, {@code false} se la rimozione fallisce
     */
    public boolean removeSerie(int idSerie, LocalDateTime data_di_inizio) {return this.prenotazione.removeSerie(idSerie);}



    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le aule presenti in memoria
     * @pre La tabella delle aule deve essere inizializzata.
     * @post Ottenuta la collezione di aule presenti nella tabella
     * @return La lista di tutte le aule presenti in memoria
     */
    public Iterable<Aula> getAule() {return new ArrayList<Aula>();}
    /**
     * Ottiene la lista di tutti i docenti presenti in memoria
     * @pre La tabella dei docenti deve essere inizializzata.
     * @post Ottenuta la collezione di docenti presenti nella tabella
     * @return La lista di tutti i docenti presenti in memoria
     */
    public Iterable<Docente> getDocente() {return new ArrayList<Docente>();}

    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria
     * @pre La tabella delle prenotazioni deve essere inizializzata.
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione() {return new ArrayList<Prenotazione>();}
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra l'istante di tempo {@code now()} e quello passato come parametro 
     * 
     * @param dataEOraFine Data di fine dell'intervallo di ricerca
     * @pre La tabella delle prenotazioni deve essere inizializzata.
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella per l'intervallo dato
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione(LocalDateTime dataEOraFine) {return new ArrayList<Prenotazione>();}
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra gli istanti di tempo passati come parametro
     * 
     * @pre La tabella delle prenotazioni deve essere inizializzata.
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella per l'intervallo dato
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
     * @pre La tabella delle prenotazioni e delle aule deve essere inizializzata.
     * @post Ottenuta la collezione di aule presenti nella tabella che siano libere nell'intervallo dato
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return lista delle aule disponibili per quell'intervallo
     */
    public Iterable<Aula> getAuleLibere(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        return new ArrayList<Aula>();
    }
    /**
     * Cerca docenti disponibili in un dato intervallo di tempo
     * @pre La tabella delle prenotazioni e dei docenti deve essere inizializzata.
     * @post Ottenuta la collezione di aule presenti nella tabella che siano libere nell'intervallo dato
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return Lista dei docenti disponibili per quell'intervallo
     */
    public Iterable<Docente> getDocentiLiberi(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        return new ArrayList<Docente>();
    }

}

