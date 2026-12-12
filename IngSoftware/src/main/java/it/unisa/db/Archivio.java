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

import it.unisa.exception.ConflictsEccezione;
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
        } catch (SQLException e) {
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
     * @post Se il risultato non è {@code null} l'aula è presente nell'archivio, altrimenti l'archivio è invariato
     * @return L'aula inserita o {@code null}
     * @throws ErroreEccezione Se non è possibile accedere al database o la query è malformata
     */
    public Aula insertAula(Aula aula) throws ErroreEccezione {
        return this.aula.insert(aula);
    }
    /**
     * Inserisce nell'archivio un nuovo docente passato come parametro
     * 
     * @param docente Il docente da inserire
     * @pre {@code docente != null}
     * @post Se il risultato non è {@code null} il docente è presente nell'archivio, altrimenti l'archivio è invariato
     * @return Il docente inserito o {@code null}
     * @throws ErroreEccezione Se non è possibile accedere al database o la query è malformata
     */
    public Docente insertDocente(Docente docente) throws ErroreEccezione {return this.docente.insert(docente);}
    /**
     * Inserisce nell'archivio una nuova prenotazione passata come parametro
     * 
     * @param prenotazione La prenotazione da inserire
     * @pre {@code prenotazione != null}. L'aula e il docente indicati nella prenotazione esistono nell'archivio
     * @post Se il risultato non è {@code null} la prenotazione è presente nell'archivio, altrimenti l'archivio è invariato
     * @return La prenotazione inserita
     * @throws ErroreEccezione Se non è possibile accedere al database o la query è malformata
     * @throws ConflictsEccezione Se si verifica una sovrapposizione
     * @see sovrapposizioneprenotazione
     */
    public Prenotazione insertPrenotazione(Prenotazione prenotazione) throws ErroreEccezione, ConflictsEccezione {return this.prenotazione.insert(prenotazione);}
    
     /**
     * Inserisce tutte le prenotazioni di una serie
     * 
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @pre {@code prima_prenotazione != null} e ha una data di fine della ricorrenza, l'aula e il docente indicati esistono nell'archivio
     * @post Se il risultato non è vuoto {@code !isEmpty()} tutte le occorrenze della serie sono presenti nell'archivio, altrimenti l'archivio è invariato
     * @return Le prenotazioni inserite
     * @throws ErroreEccezione Se non è possibile accedere al database o la query è malformata
     * @throws ConflictsEccezione Se si verifica una sovrapposizione 
     * @see sovrapposizioneprenotazione
     */
    public Iterable<Prenotazione> insertSerie(Prenotazione prima_prenotazione) throws ErroreEccezione, ConflictsEccezione {return this.prenotazione.insertSerie(prima_prenotazione);}


    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param aula_modificata Aula con i valori da modificare
     * @pre {@code aula_modificata != null}
     * @post Se il risultato non è {@code null} l'aula nell'archivio ha i valori di {@code aula_modificata}, altrimenti l'archivio è invariato
     * @return L'Aula modificata o {@code null}
     */
    public Aula editAula(Aula aula_modificata) throws ErroreEccezione {return this.aula.edit(aula_modificata);} 
   /**
     * Modifica un docente presente nell'archivio identificandolo con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @pre {@code docente_modificata != null}
     * @post Se il risultato non è {@code null} il docente nell'archivio ha i valori di {@code docente_modificata}, altrimenti l'archivio è invariato
     * @return Il docente modificato o {@code null}
     */
    public Docente editDocente(Docente docente_modificata) throws ErroreEccezione {return this.docente.edit(docente_modificata);} 
    /**
     * Modifica una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param prenotazione_modificata Prenotazione con i valori da modificare
     * @pre {@code prenotazione_modificata != null}
     * @post Se il risultato non è {@code null} la prenotazione nell'archivio ha i valori di {@code prenotazione_modificata}, altrimenti l'archivio è invariato
     * @return La Prenotazione modificata o {@code null}
     * @throws ErroreEccezione Se si verifica un errore nella query o nella sua esecuzione
     * @see sovrapposizioneprenotazione
     */
    public Prenotazione editPrenotazione(Prenotazione prenotazione_modificata) throws ErroreEccezione {return this.prenotazione.edit(prenotazione_modificata);} 

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un'aula presente nell'archivio identificandola con il {@link Aula#getCodice()} del parametro
     * 
     * @param aula_da_rimuovere Aula da rimuovere
     * @pre {@code aula_da_rimuovere != null}
     * @post Se il risultato non è {@code null} l'aula e tutte le prenotazioni associate (eliminazione a cascata) non sono più presenti nell'archivio, altrimenti l'archivio è invariato
     * @return L'aula rimossa o {@code null}
     * @throws ErroreEccezione Se si verifica un errore nella query o nella sua esecuzione
     */
    public Aula removeAula(Aula aula_da_rimuovere) throws ErroreEccezione {return this.aula.remove(aula_da_rimuovere);} 
    /**
     * Rimuove un docente presente nell'archivio identificandolo con il {@link Docente#getEmail()} del parametro
     * 
     * @param docente_da_rimuovere Docente da rimuovere
     * @pre {@code docente_da_rimuovere != null}
     * @post Se il risultato non è {@code null} il docente e tutte le prenotazioni associate (eliminazione a cascata) non sono più presenti nell'archivio, altrimenti l'archivio è invariato
     * @return Il docente rimosso o {code null}
     * @throws ErroreEccezione Se si verifica un errore nella query o nella sua esecuzione
     */
    public Docente removeDocente(Docente docente_da_rimuovere) throws ErroreEccezione {return this.docente.remove(docente_da_rimuovere);} 
   /**
     * Rimuove una prenotazione presente nell'archivio identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * 
     * @param prenotazione_da_rimuovere Prenotazione da rimuovere
     * @pre {@code prenotazione_da_rimuovere != null}
     * @post Se il risultato non è {@code null} la prenotazione non è più presente nell'archivio e le altre occorrenze della sua serie restano, altrimenti l'archivio è invariato
     * @return La prenotazione rimossa o {@code null}
     * @throws ErroreEccezione Se si verifica un errore nella query o nella sua esecuzione
     */
    public Prenotazione removePrenotazione(Prenotazione prenotazione_da_rimuovere) throws ErroreEccezione {return this.prenotazione.remove(prenotazione_da_rimuovere);} 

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
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle aule
     */
    public Iterable<Aula> getAule() throws ErroreEccezione {return this.aula.getAll();}
    /**
     * Ottiene la lista di tutti i docenti presenti in memoria
     * @post Ottenuta la collezione di docenti presenti nella tabella
     * @return La lista di tutti i docenti presenti in memoria
     * @throws ErroreEccezione Se non è possibile ottenere la lista dei docenti
     */
    public Iterable<Docente> getDocenti() throws ErroreEccezione {return this.docente.getAll();}

    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella
     * @return la lista di tutte le prenotazioni presenti in memoria
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle prenotazioni
     */
    public Iterable<Prenotazione> getPrenotazioni() throws ErroreEccezione {return this.prenotazione.getAll();}
    /**
     * Ottiene la lista di tutte le prenotazioni presenti in memoria nell'intervallo compreso tra l'istante di tempo {@code now()} e quello passato come parametro 
     * 
     * @param dataEOraFine Data di fine dell'intervallo di ricerca
     * @pre {@code dataEOraFine != null}
     * @post Ottenuta la collezione di prenotazioni presenti nella tabella per l'intervallo dato
     * @return la lista di tutte le prenotazioni presenti in memoria
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle aule o delle prenotazioni
     */
    public Iterable<Prenotazione> getPrenotazioni(LocalDateTime dataEOraFine) throws ErroreEccezione {
        ArrayList<Prenotazione> a  = (ArrayList<Prenotazione>) this.getPrenotazioni();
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
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle prenotazioni
     */
    public Iterable<Prenotazione> getPrenotazioni(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) throws ErroreEccezione {
        ArrayList<Prenotazione> a  = (ArrayList<Prenotazione>) this.getPrenotazioni();
        return a.stream().filter(p-> !p.getFine().isAfter(dataEOraFine)).filter(p -> !p.getInizio().isBefore(dataEOraInizio)).collect(Collectors.toList());
    }

    /**
     * Ottieni la lista delle prenotazioni in corso per l'istante di tempo {@code now}
     * @return La lista delle prenotazioni in corso per l'istante di tempo {@code now}
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle prenotazioni
     */
    public Iterable<Prenotazione> getPrenotazioniInCorso() throws ErroreEccezione {
        return this.prenotazione.getInCorso();
    }

    /**
     * Ritorna una prenotazione ricercata per il suo id passato come parametro
     * @param id L'id della prenotazione {@link Prenotazione#getIdPrenotazione()}
     * @return La prenotazione se salvata in memoria, altrimenti {@code null}
     * @throws ErroreEccezione Qualora la connessione fosse chiusa o se la query genera un errore
     */
    public Prenotazione getPrenotazione(Integer id) throws ErroreEccezione {
        return this.prenotazione.get(id);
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
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle aule o delle prenotazioni
     */
    public Iterable<Aula> getAuleLibere(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) throws ErroreEccezione {
        ArrayList<Aula> aule = (ArrayList<Aula>) this.getAule();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazioni(dataEOraInizio, dataEOraFine);
        Stream<Prenotazione> stream = pren.stream();
        
        return aule.stream().filter(a-> !stream.anyMatch(p->p.getAulaCodice().equals(a.getCodice()) )).collect(Collectors.toList());
    }
    /**
     * Cerca aule disponibili per l'istante di tempo {@code now()}
     * @post Ottenuta la collezione di aule presenti nella tabella che siano libere per l'istante di tempo {@code now()}
     * @return lista delle aule disponibili per quell'intervallo
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle aule o delle prenotazioni
     */
    public Iterable<Aula> getAuleLibere() throws ErroreEccezione {
        ArrayList<Aula> aule = (ArrayList<Aula>) this.getAule();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazioniInCorso();
        Stream<Prenotazione> stream = pren.stream();
        
        return aule.stream().filter(a-> !stream.anyMatch(p->p.getAulaCodice().equals(a.getCodice()) )).collect(Collectors.toList());
    }
    /**
     * Cerca docenti disponibili in un dato intervallo di tempo
     * @pre {@code dataEOraInizio!=null && dataEOraFine!=null} e {dataEOraInizio<dataEOraFine}
     * @post Ottenuta la collezione di docenti presenti nella tabella che siano libere nell'intervallo dato
     * @param dataEOraInizio Data e ora di inizio 
     * @param dataEOraFine Data e ora di fine
     * @return Lista dei docenti disponibili per quell'intervallo
     * @throws ErroreEccezione Se non è possibile ottenere la lista dei docenti o delle prenotazioni
     */
    public Iterable<Docente> getDocentiLiberi(LocalDateTime dataEOraInizio,LocalDateTime dataEOraFine) throws ErroreEccezione {
        ArrayList<Docente> docente = (ArrayList<Docente>) this.getDocenti();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazioni(dataEOraInizio, dataEOraFine);
        Stream<Prenotazione> stream = pren.stream();
        
        return docente.stream().filter(a-> !stream.anyMatch(p->p.getDocenteEmail().equals(a.getEmail()) )).collect(Collectors.toList());   
    }
    /**
     * Cerca docenti disponibili per l'istante di tempo {@code now()}
     * @post Ottenuta la collezione dei docenti presenti nella tabella che siano libere pre l'istante di tempo {@code now()}
     * @return Lista dei docenti disponibili per quell'intervallo
     * @throws ErroreEccezione Se non è possibile ottenere la lista dei docenti o delle prenotazioni
     */
    public Iterable<Docente> getDocentiLiberi() throws ErroreEccezione {
        ArrayList<Docente> docente = (ArrayList<Docente>) this.getDocenti();
        ArrayList<Prenotazione> pren = (ArrayList<Prenotazione>) this.getPrenotazioniInCorso();
        Stream<Prenotazione> stream = pren.stream();
        
        return docente.stream().filter(a-> !stream.anyMatch(p->p.getDocenteEmail().equals(a.getEmail()) )).collect(Collectors.toList());   
    }

}