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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;

/**
 * Rappresenta il file database nel quale vengono salvati le aule, i docenti e le prenotazioni.
 * Si occupa di inizializzarlo, gestirlo e di mettere a disposizione 
 * tutte le funzioni di cui l'applicazione può necessitare.
 * <p>
 * Le funzioni lasciano invariato l'archivio in caso di errore
 */
public class Archivio {
    /**
     * Instanza unica dell'archivio accessibile da tutta l'applicazione. 
     * @throws ExceptionInInitializerError se la creazione fallisce
     */
    public static Archivio gestioneArchivio;   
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
     * Il file viene cercato nella cartella del jar
     * oppure {@code target/classes} se l'applicazione parte da Maven o dall'IDE.
     * Le tabelle delle aule e dei docenti sono create prima di quella delle prenotazioni.
     * 
     * @param db nome del file verso cui aprire una connessione. {@code "archivio.db"}
     * @post Il file del database esiste e sono inizializzate le tabelle per aula, docente e prenotazione
     * @invariant Dopo l'esecuzione del costruttora le tabella esistono e sono inizializzate. La connessione verso di loro è aperta. 
     * @throws SQLException se la connessione o la creazione delle tabelle fallisce. la connessione termina e viene propagata l'eccezione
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
                st.execute("PRAGMA foreign_keys = ON");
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
     * Inserisce nell'archivio una nuova aula passata come parametro.
     * 
     * @param aula L'aula da inserire
     * @pre {@code aula != null}
     * @post Se il risultato è {@code true} l'aula è presente nell'archivio, altrimenti l'archivio è invariato
     * @return {@code true} se l'aula è stata inserita, {@code false} se esiste già un'aula con lo stesso codice identificativo o se l'inserimento fallisce
     */
    public boolean insertAula(Aula aula) throws ErroreEccezione {
        return this.aula.insert(aula)!=null;
    }
    /**
     * Inserisce nell'archivio un nuovo docente passato come parametro
     * 
     * @param docente Il docente da inserire
     * @pre {@code docente != null}
     * @post Se il risultato è {@code true} il docente è presente nell'archivio, altrimenti l'archivio è invariato
     * @return {@code true} se il docente è stato inserito, {@code false} se esiste già un docente con la stessa email istituzionale o se l'inserimento fallisce
     */
    public boolean insertDocente(Docente docente) throws ErroreEccezione {return this.docente.insert(docente)!=null;}
    /**
     * Inserisce nell'archivio una nuova prenotazione passata come parametro
     * 
     * @param prenotazione La prenotazione da inserire
     * @pre {@code prenotazione != null}. L'aula e il docente indicati nella prenotazione esistono nell'archivio
     * @post Se il risultato è {@code true} la prenotazione è presente nell'archivio, altrimenti l'archivio è invariato
     * @return {@code true} se la prenotazione è stata inserita, {@code false} se si sovrappone a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione) o se l'inserimento fallisce
     * @see sovrapposizioneprenotazione
     */
    public boolean insertPrenotazione(Prenotazione prenotazione) {return this.prenotazione.insert(prenotazione)!=null;}
    
     /**
     * Inserisce tutte le prenotazioni di una serie
     * 
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @pre {@code prima_prenotazione != null} e ha una data di fine della ricorrenza, l'aula e il docente indicati esistono nell'archivio
     * @post Se il risultato è {@code true} tutte le occorrenze della serie sono presenti nell'archivio, altrimenti l'archivio è invariato
     * @return {@code true} se le prenotazioni sono state inserite, {@code false} se almeno un'occorrenza si sovrappone a un'altra prenotazione o se l'inserimento fallisce
     * @see sovrapposizioneprenotazione
     */
    public boolean insertSerie(Prenotazione prima_prenotazione) {return this.prenotazione.insert(prima_prenotazione)!=null;}


    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param aula_modificata Aula con i valori da modificare
     * @pre {@code aula_modificata != null}
     * @post Se il risultato è {@code true} l'aula nell'archivio ha i valori di {@code aula_modificata}, altrimenti l'archivio è invariato
     * @return {@code true} se l'aula è stata modificata, {@code false} se non esiste un'aula con lo stesso {@link Aula#getCodice()} o se la modifica fallisce
     */
    public boolean editAula(Aula aula_modificata) throws ErroreEccezione {return this.aula.edit(aula_modificata)!=null;} 
   /**
     * Modifica un docente presente nell'archivio identificandolo con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @pre {@code docente_modificata != null}
     * @post Se il risultato è {@code true} il docente nell'archivio ha i valori di {@code docente_modificata}, altrimenti l'archivio è invariato
     * @return {@code true} se il docente è stato modificato, {@code false} se non esiste un docente con la stessa {@link Docente#getEmail()} o se la modifica fallisce
     */
    public boolean editDocente(Docente docente_modificata) throws ErroreEccezione {return this.docente.edit(docente_modificata)!=null;} 
    /**
     * Modifica una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param prenotazione_modificata Prenotazione con i valori da modificare
     * @pre {@code prenotazione_modificata != null}
     * @post Se il risultato è {@code true} la prenotazione nell'archivio ha i valori di {@code prenotazione_modificata}, altrimenti l'archivio è invariato
     * @return {@code true} se la prenotazione è stata modificata, {@code false} se non esiste una prenotazione con lo stesso {@link Prenotazione#getIdPrenotazione()}, se la modifica la farebbe sovrapporre a un'altra prenotazione o se la modifica fallisce
     * @throws ErroreEccezione 
     * @see sovrapposizioneprenotazione
     */
    public boolean editPrenotazione(Prenotazione prenotazione_modificata) throws ErroreEccezione {return this.prenotazione.edit(prenotazione_modificata)!=null;} 

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * 
     * @param aula_da_rimuovere Aula da rimuovere
     * @pre {@code aula_da_rimuovere != null}
     * @post Se il risultato è {@code true} l'aula e tutte le prenotazioni associate (eliminazione a cascata) non sono più presenti nell'archivio, altrimenti l'archivio è invariato
     * @return {@code true} se l'aula è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removeAula(Aula aula_da_rimuovere) {return this.aula.remove(aula_da_rimuovere)!=null;} 
    /**
     * Rimuove un docente presente nell'archivio identificandolo con il {@link Docente#getEmail()} del parametro
     * 
     * @param docente_da_rimuovere Docente da rimuovere
     * @pre {@code docente_da_rimuovere != null}
     * @post Se il risultato è {@code true} il docente e tutte le prenotazioni associate (eliminazione a cascata) non sono più presenti nell'archivio, altrimenti l'archivio è invariato
     * @return {@code true} se il docente è stato rimosso, {@code false} se la rimozione fallisce
     */
    public boolean removeDocente(Docente docente_da_rimuovere) {return this.docente.remove(docente_da_rimuovere)!=null;} 
   /**
     * Rimuove una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * 
     * @param prenotazione_da_rimuovere Prenotazione da rimuovere
     * @pre {@code prenotazione_da_rimuovere != null}
     * @post Se il risultato è {@code true} la prenotazione non è più presente nell'archivio e le altre occorrenze della sua serie restano, altrimenti l'archivio è invariato
     * @return {@code true} se la prenotazione è stata rimossa, {@code false} se la rimozione fallisce
     */
    public boolean removePrenotazione(Prenotazione prenotazione_da_rimuovere) {return this.prenotazione.remove(prenotazione_da_rimuovere)!=null;} 

   /**
     * Rimuove le prenotazioni il cui id della serie combacia con l'argomento passato
     * e la cui data di inizio è uguale o successiva a quella indicata
     * 
     * @param idSerie id della serie da rimuovere
     * @param data_di_inizio data inclusa dalla quale iniziare a rimuovere le occorrenze della serie
     * @pre {@code data_di_inizio != null}
     * @post Se il risultato è {@code true} le occorrenze della serie con data uguale o successiva a {@code data_di_inizio} non sono più presenti nell'archivio, quelle precedenti restano, altrimenti l'archivio è invariato
     * @return {@code true} se le prenotazioni sono state rimosse, {@code false} se la rimozione fallisce
     */
    public boolean removeSerie(int idSerie, LocalDateTime data_di_inizio) {return this.prenotazione.removeSerie(idSerie,data_di_inizio);}



    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le aule presenti in memoria
     * @post Ottenuta la collezione di aule presenti nella tabella
     * @return La lista di tutte le aule presenti in memoria
     */
    public Iterable<Aula> getAule() {return this.aula.getAll();}
    /**
     * Ottiene la lista di tutti i docenti presenti in memoria
     * @post Ottenuta la collezione di docenti presenti nella tabella
     * @return La lista di tutti i docenti presenti in memoria
     */
    public Iterable<Docente> getDocente() {return this.docente.getAll();}

    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione() {return this.prenotazione.getAll();}
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra l'istante di tempo {@code now()} e quello passato come parametro 
     * 
     * @param dataEOraFine Data di fine dell'intervallo di ricerca
     * @pre {@code dataEOraFine != null}
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella per l'intervallo dato
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione(LocalDateTime dataEOraFine) {
        ArrayList<Prenotazione> a  = (ArrayList<Prenotazione>) this.getPrenotazione();
        LocalDateTime n = LocalDateTime.now();
        return a.stream().filter(p-> !p.getFine().isAfter(dataEOraFine)).filter(p -> !p.getInizio().isBefore(n)).collect(Collectors.toList());
    }
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra gli istanti di tempo passati come parametro
     * 
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella per l'intervallo dato
     * @pre {@code dataEOraInizio!=null && dataEOraFine!=null}
     * @param dataEOraInizio Data di inizio dell'intervallo di ricerca
     * @param dataEOraFine Data di fine dell'intervallo di ricerca
     * 
     * @return la lista di tutte le prenotazioni presenti in memoria
     */
    public Iterable<Prenotazione> getPrenotazione(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        ArrayList<Prenotazione> a  = (ArrayList<Prenotazione>) this.getPrenotazione();
        return a.stream().filter(p-> !p.getFine().isAfter(dataEOraFine)).filter(p -> !p.getInizio().isBefore(dataEOraInizio)).collect(Collectors.toList());
    }

    public Iterable<Prenotazione> getPrenotazioniInCorso() {
        return this.prenotazione.getInCorso();
    }

    /********************************************************************************************************************
     * Non prenotati
     ********************************************************************************************************************/
    /**
     * Cerca aule disponibili in un dato intervallo di tempo
     * @pre {@code dataEOraInizio!=null && dataEOraFine!=null} e {dataEOraInizio<dataEOraFine}
     * @post Ottenuta la collezione di aule presenti nella tabella che siano libere nell'intervallo dato
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return lista delle aule disponibili per quell'intervallo
     */
    public Iterable<Aula> getAuleLibere(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        ArrayList<Aula> aule = (ArrayList<Aula>) this.getAule();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazione(dataEOraInizio, dataEOraFine);
        Stream<Prenotazione> stream = pren.stream();
        
        return aule.stream().filter(a-> !stream.anyMatch(p->p.getAulaCodice().equals(a.getCodice()) )).collect(Collectors.toList());
    }
    public Iterable<Aula> getAuleLibere() {
        ArrayList<Aula> aule = (ArrayList<Aula>) this.getAule();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazioniInCorso();
        Stream<Prenotazione> stream = pren.stream();
        
        return aule.stream().filter(a-> !stream.anyMatch(p->p.getAulaCodice().equals(a.getCodice()) )).collect(Collectors.toList());
    }
    /**
     * Cerca docenti disponibili in un dato intervallo di tempo
     * @pre {@code dataEOraInizio!=null && dataEOraFine!=null} e {dataEOraInizio<dataEOraFine}
     * @post Ottenuta la collezione di aule presenti nella tabella che siano libere nell'intervallo dato
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return Lista dei docenti disponibili per quell'intervallo
     */
    public Iterable<Docente> getDocentiLiberi(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) {
        ArrayList<Docente> docente = (ArrayList<Docente>) this.getDocente();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazione(dataEOraInizio, dataEOraFine);
        Stream<Prenotazione> stream = pren.stream();
        
        return docente.stream().filter(a-> !stream.anyMatch(p->p.getDocenteEmail().equals(a.getEmail()) )).collect(Collectors.toList());   
    }
    public Iterable<Docente> getDocentiLiberi() {
        ArrayList<Docente> docente = (ArrayList<Docente>) this.getDocente();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazioniInCorso();
        Stream<Prenotazione> stream = pren.stream();
        
        return docente.stream().filter(a-> !stream.anyMatch(p->p.getDocenteEmail().equals(a.getEmail()) )).collect(Collectors.toList());   
    }

}

