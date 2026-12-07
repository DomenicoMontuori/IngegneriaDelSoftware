package it.unisa.db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;

import it.unisa.models.Prenotazione;

/**
 * L'archivio che si occupa di gestire le prenotazioni salvate nella tabella {@code Prenotazione} del database.
 * 
 * <p>Ogni prenotazione è identificata da {@link Prenotazione#getIdPrenotazione()}, assegnato dal database all'inserimento.
 * Le prenotazioni di una serie ricorrente condividono lo stesso {@code idRicorrenza}. La tabella ha le seguenti colonne:
 * 
 * | Colonna                | Tipo         | Vincoli                                              |
 * |------------------------|--------------|------------------------------------------------------|
 * | {@code idPrenotazione}           | INTEGER      | chiave primaria, autoincrementale          |
 * | {@code codiceAulaPrenotata}      | VARCHAR(100) | obbligatoria, chiave esterna verso {@code Aula}, eliminazione a cascata |
 * | {@code emailDocenteResponsabile} | VARCHAR(150) | obbligatoria, chiave esterna verso {@code Docente}, eliminazione a cascata |
 * | {@code idRicorrenza}             | INTEGER      | identificativo della serie, assente per le prenotazioni singole |
 * | {@code tipoAttivita}             | VARCHAR(100) | obbligatoria, non vuota spazi esclusi                               |
 * | {@code denominazioneAttivita}    | VARCHAR(100) | obbligatoria, non vuota spazi esclusi                               |
 * | {@code dataEOraInizio}           | DATETIME     | obbligatoria                               |
 * | {@code dataEOraFine}             | DATETIME     | obbligatoria, successiva a {@code dataEOraInizio} |
 * | {@code dataFineSerie}            | DATE         | data (inclusa) di fine della serie, assente per le prenotazioni singole |
 * 
 * <p>La colonna {@code idRicorrenza} non è una chiave esterna. Eliminare una singola occorrenza, anche nel caso sia la prima,
 * non deve coinvolgere le altre occorrenze della serie.
 * 
 * @invariant Dopo la costruzione la tabella {@code Prenotazione} esiste nel database.
 * @invariant Non esistono due prenotazioni che si sovrappongono.
 * @see sovrapposizioneprenotazione
 */
public class PrenotazioneArchivio implements ArchivioSingolo<Prenotazione> {
    /**
     * Connessione aperta verso il database, passata da {@link Archivio} che ne è il proprietario
     * e la condivide con le altre tabelle.
     */
    private final Connection conn;

    /**
     * Istruzione SQL che crea la tabella {@code Prenotazione} se non esiste già.
     * Definisce il vincolo sulle date e le chiavi esterne verso {@code Aula} e {@code Docente},
     * con eliminazione a cascata delle prenotazioni quando l'aula o il docente vengono rimossi.
     */
    private final String sql_init = "CREATE TABLE IF NOT EXISTS Prenotazione ("
        + " idPrenotazione                INTEGER PRIMARY KEY AUTOINCREMENT,"
        + " codiceAulaPrenotata           VARCHAR(100) NOT NULL,"
        + " emailDocenteResponsabile      VARCHAR(254) NOT NULL,"
        + " tipoAttivita                  VARCHAR(100) NOT NULL,"
        + " denominazioneAttivita         VARCHAR(256) NOT NULL,"
        + " dataEOraInizio                DATETIME NOT NULL,"
        + " dataEOraFine                  DATETIME NOT NULL,"
        + " idRicorrenza                  INTEGER DEFAULT NULL,"
        + " dataFineSerie                 DATE DEFAULT NULL,"
        + " CONSTRAINT ck_prenotazione_date"
        + "   CHECK (dataEOraFine > dataEOraInizio),"
        + " CONSTRAINT fk_prenotazione_aula"
        + "   FOREIGN KEY (codiceAulaPrenotata) REFERENCES Aula(codiceAula)"
        + "   ON DELETE CASCADE,"
        + " CONSTRAINT fk_prenotazione_docente"
        + "   FOREIGN KEY (emailDocenteResponsabile) REFERENCES Docente(email)"
        + "   ON DELETE CASCADE"
        + ")";

    /**
     * Inizializza con la connessione verso il database e crea la tabella delle prenotazioni se non esiste.
     * 
     * @param conn Connessione sql verso il database
     * @pre {@code conn != null} e la connessione è aperta; le tabelle {@code Aula} e {@code Docente} esistono già, perché referenziate dalle chiavi esterne
     * @post La tabella {@code Prenotazione} esiste e le chiavi esterne sono attive sulla connessione
     * @throws SQLException se la creazione della tabella fallisce; la connessione viene chiusa prima di propagare l'eccezione
     */
    PrenotazioneArchivio(Connection conn) throws SQLException {
        this.conn = conn;
        try (Statement st = conn.createStatement()) {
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
     * Inserisce nella tabella {@code Prenotazione} una nuova prenotazione passata come parametro
     * 
     * @param prenotazione La prenotazione da inserire
     * @pre {@code prenotazione != null}; l'aula e il docente indicati nella prenotazione esistono nel database
     * @post Se il risultato non è {@code null} la prenotazione è presente nella tabella con l'id assegnato dal database; altrimenti la tabella è invariata
     * @return La prenotazione inserita, {@code null} se si sovrappone a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione), se un vincolo della tabella è violato o se l'inserimento fallisce
     * @see sovrapposizioneprenotazione
     */
    @Override
    public Prenotazione insert(Prenotazione prenotazione) {return null;}
    
    /**
     * Inserisce tutte le prenotazioni di una serie.
     * L'operazione è atomica: o vengono inserite tutte le occorrenze, o nessuna.
     * 
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @pre {@code prima_prenotazione != null} e ha una data di fine della ricorrenza; l'aula e il docente indicati esistono nel database
     * @post Se il risultato non è {@code null} tutte le occorrenze sono presenti nella tabella e condividono lo stesso {@code idRicorrenza}; altrimenti la tabella è invariata
     * @return Le prenotazioni inserite, {@code null} se almeno un'occorrenza si sovrappone a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione) o se l'inserimento fallisce
     * @see sovrapposizioneprenotazione
     */
    public Iterable<Prenotazione> insertSerie(Prenotazione prima_prenotazione) {return null;}

    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica una prenotazione presente nella tabella {@code Prenotazione} identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param prenotazione_modificata Prenotazione con i valori da modificare
     * @pre {@code prenotazione_modificata != null}
     * @post Se il risultato non è {@code null} la tabella contiene la prenotazione con i valori di {@code prenotazione_modificata}; altrimenti la tabella è invariata
     * @return La prenotazione modificata, {@code null} se non esiste una prenotazione con lo stesso {@link Prenotazione#getIdPrenotazione()}, se la modifica la farebbe sovrapporre a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione) o se la modifica fallisce
     * @see sovrapposizioneprenotazione
     */
    @Override 
    public Prenotazione edit(Prenotazione prenotazione_modificata) {return null;}

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove una prenotazione presente nella tabella {@code Prenotazione} identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro.
     * Le altre occorrenze della stessa serie restano.
     * 
     * @param prenotazione_da_rimuovere Prenotazione da rimuovere
     * @pre {@code prenotazione_da_rimuovere != null}
     * @post Se il risultato non è {@code null} la prenotazione non è più presente nella tabella; altrimenti la tabella è invariata
     * @return La prenotazione rimossa, {@code prenotazione_da_rimuovere} se era già stata rimossa, {@code null} se la rimozione fallisce
     */
    @Override 
    public Prenotazione remove(Prenotazione prenotazione_da_rimuovere) {return null;}

    /**
     * Rimuove tutte le prenotazioni il cui id della serie combacia con l'argomento passato
     * 
     * @param idSerie id della serie da rimuovere
     * @param data_di_inizio data inclusa dalla quale iniziare a rimuovere le occorrenze della serie
     * @post Se il risultato è {@code true} nella tabella non esistono più prenotazioni con quell'{@code idRicorrenza}; altrimenti la tabella è invariata
     * @return {@code true} se le prenotazioni sono state rimosse, {@code false} se la rimozione fallisce
     */
    public boolean removeSerie(int idSerie, LocalDateTime data_di_inizio) {return false;}

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le prenotazioni presenti nella tabella {@code Prenotazione}.
     * 
     * @post La tabella non è modificata
     * @return Una copia delle prenotazioni presenti nella tabella, vuota se non ce ne sono (mai {@code null})
     */
    @Override 
    public Iterable<Prenotazione> getAll() {return new ArrayList<Prenotazione>();}
}