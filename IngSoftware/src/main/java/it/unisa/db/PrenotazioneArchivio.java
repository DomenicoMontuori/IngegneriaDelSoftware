package it.unisa.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.sqlite.SQLiteException;

import it.unisa.exception.ConflictsEccezione;
import it.unisa.exception.ErroreEccezione;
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
 * | {@code emailDocenteResponsabile} | VARCHAR(254) | obbligatoria, chiave esterna verso {@code Docente}, eliminazione a cascata |
 * | {@code denominazioneAttivita}    | VARCHAR(100) | obbligatoria, non vuota spazi esclusi                               |
 * | {@code tipoAttivita}             | VARCHAR(100) | obbligatoria, non vuota spazi esclusi                               |
 * | {@code dataEOraInizio}           | VARCHAR(16)  | obbligatoria                               |
 * | {@code dataEOraFine}             | VARCHAR(16)  | obbligatoria, successiva a {@code dataEOraInizio} |
 * | {@code idRicorrenza}             | INTEGER      | identificativo della serie, assente per le prenotazioni singole |
 * | {@code dataFineSerie}            | VARCHAR(10)  | data (inclusa) di fine della serie, assente per le prenotazioni singole |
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

    
    private static final DateTimeFormatter DateFMT     = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DateTimeFMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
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
        + " dataEOraInizio                VARCHAR(16) NOT NULL,"
        + " dataEOraFine                  VARCHAR(16) NOT NULL,"
        + " idRicorrenza                  INTEGER DEFAULT NULL,"
        + " dataFineSerie                 VARCHAR(10) DEFAULT NULL,"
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
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
    }

    /**
     * Genera una lista di occorrenze {@link TuplaIntervallo} settimanali data una prenotazione fino alla sua data di fine {@link Prenotazione#getFineRicorrenza()}
     * @param p La prenotazione da cui ottenere le informazioni di data e ora di inizio, data e l'ora di fine, e data di fine ricorrenza
     * @return La lista delle occorrenze {@link TuplaIntervallo}
     */
    public List<TuplaIntervallo> generaOccorrenze(Prenotazione p) {
        List<TuplaIntervallo> occorrenze = new ArrayList<>();
        LocalDate limite = p.getFineRicorrenza();
        if (limite!=null){
            LocalDateTime inizio = p.getInizio().plusWeeks(1);
            long dur = Duration.between(p.getInizio(), p.getFine()).toMinutes();
            while (!inizio.toLocalDate().isAfter(limite)) {
                occorrenze.add(new TuplaIntervallo(inizio, inizio.plusMinutes(dur)));
                inizio = inizio.plusWeeks(1);
            
            }
        }
        return occorrenze;
    }
    /**
     * Classe di appoggio per le funzioni, rappresenta la tupla (int id, LocalDateTime inizio)
     */
    private class TuplaIdInizio {
        final int id;
        final LocalDateTime inizio;

        /**
         * Costruttore della classe TuplaIdInizio
         * @param id parametro di tipo {@code int}, generalmente utilizzato per indicare l'id di una prenotazione {@link Prenotazione#getIdPrenotazione()}
         * @param inizio parametro di tipo {@link LocalDateTime}, generalmente utilizzato per indicare la data e l'ora di inizio di una prenotazione {@link Prenotazione#getInizio()}
         */
        TuplaIdInizio(int id, LocalDateTime inizio) {
            this.id = id;
            this.inizio = inizio;
        }
    }

    /**
     * Classe di appoggio per le funzioni, rappresenta la tupla (LocalDateTime inizio, LocalDateTime fine)
     */
    private class TuplaIntervallo {
        final LocalDateTime inizio;
        final LocalDateTime fine;

        /**
         * Costruttore della classe TuplaIntervallo
         * @param id parametro di tipo {@link LocalDateTime}, generalmente utilizzato per indicare la data e l'ora di inizio di una prenotazione {@link Prenotazione#getInizio()}
         * @param inizio parametro di tipo {@link LocalDateTime}, generalmente utilizzato per indicare la data e l'ora di fine di una prenotazione {@link Prenotazione#getFine()}
         */
        TuplaIntervallo(LocalDateTime inizio, LocalDateTime fine) {
            this.inizio = inizio;
            this.fine = fine;
        }
    }
    /********************************************************************************************************************
     * Inserimento
     ********************************************************************************************************************/
    /**
     * Inserisce nella tabella {@code Prenotazione} una nuova prenotazione passata come parametro
     * 
     * @param prenotazione La prenotazione singola da inserire
     * @pre {@code prenotazione != null}; l'aula e il docente indicati nella prenotazione esistono nel database
     * @post Se il risultato non è {@code null} la prenotazione è presente nella tabella con l'id assegnato dal database; altrimenti la tabella è invariata
     * @return La prenotazione inserita, {@code null} se si sovrappone a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione), se un vincolo della tabella è violato o se l'inserimento fallisce
     * @throws ErroreEccezione Se i dati sono malformati, se non è possibile eseguire la query o se la connessione risulta chiusa
     * @throws ConflictsEccezione Se si verifica un conflitto
     * @see sovrapposizioneprenotazione
     */
    @Override
    public Prenotazione insert(Prenotazione prenotazione) throws ConflictsEccezione, ErroreEccezione{
        Prenotazione result = null;
        Set<Integer> prenotazioniStessoGiorno = new HashSet<>();
        if (prenotazione == null){
            throw new ErroreEccezione("prenotazione vuota"); 
        } else if (prenotazione.getFineRicorrenza()!=null&&prenotazione.getFineRicorrenza().isBefore(prenotazione.getInizio().toLocalDate())) {
            throw new ErroreEccezione("Fine ricorrenza invalida"); 
        }


        try(PreparedStatement stSel = this.conn.prepareStatement("SELECT idPrenotazione FROM Prenotazione WHERE dataEOraInizio < ? AND dataEOraFine > ?;")){ 
            // ? 1. Questi erano da scambiare, inizio_sql <= fine_p && fine_sql >= inizio_p;
            // ? 2. Perchè con hour, minute e second a 0? deve controllare anche quelli e se li controlla non serve verificare se sono sovrapposti, otterresti ovviamente vero a tutti
            // ? abbiamo già verificato sono conflitti
            // ? controlla solo se l'array è vuoto o meno
            stSel.setString(1,prenotazione.getFine().format(DateTimeFMT));
            stSel.setString(2,prenotazione.getInizio().format(DateTimeFMT));
                try (ResultSet rsSel = stSel.executeQuery()) {
                    if (rsSel.next()) {
                        // TuplaIntervallo ti = new TuplaIntervallo(
                        //     (rsSel.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rsSel.getString("dataEOraInizio"), DateTimeFMT),
                        //     (rsSel.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rsSel.getString("dataEOraFine"), DateTimeFMT)
                        // );
                        prenotazioniStessoGiorno.add(rsSel.getInt("idPrenotazione"));
                    }
                    rsSel.close();
                }
                stSel.close();
        } catch(SQLException e){
            if (e instanceof SQLiteException) {
                switch (((SQLiteException) e).getResultCode()) {
                    case SQLITE_CONSTRAINT_CHECK:
                        throw new ErroreEccezione("Aula o docente non valido");
                    default:
                        if (e.getErrorCode() == 19) {
                            throw new ErroreEccezione("Vincolo violato: " + e.getMessage());
                        } else {
                            throw new ErroreEccezione(e.getMessage());
                        }
                }
            }
        }

        if (!prenotazioniStessoGiorno.isEmpty()) {
            throw new ConflictsEccezione("Sono stati trovati dei conflitti", prenotazioniStessoGiorno);
        }
        
        try (PreparedStatement st = this.conn.prepareStatement("INSERT INTO Prenotazione (codiceAulaPrenotata,emailDocenteResponsabile,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,idRicorrenza,dataFineSerie) VALUES (?,?,?,?,?,?,?,?) RETURNING idPrenotazione,codiceAulaPrenotata,emailDocenteResponsabile,idRicorrenza,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,dataFineSerie;")){
            st.setString(1, prenotazione.getAulaCodice());
            st.setString(2, prenotazione.getDocenteEmail());
            st.setString(3, prenotazione.getTipo());
            st.setString(4, prenotazione.getDenominazione());
            st.setString(5, prenotazione.getInizio().format(DateTimeFMT));
            st.setString(6, prenotazione.getFine().format(DateTimeFMT));
            st.setNull  (7, Types.INTEGER);
            st.setNull  (8, Types.VARCHAR);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result = new Prenotazione(
                        rs.getInt("idPrenotazione"),
                        rs.getString("codiceAulaPrenotata"),
                        rs.getString("emailDocenteResponsabile"),
                        rs.getString("denominazioneAttivita"),
                        rs.getString("tipoAttivita"),
                        (rs.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT),
                        (rs.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT),
                        rs.getInt("idRicorrenza"),
                        (rs.getString("dataFineSerie") == null)? null :LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                    );
                }
                rs.close();
            }

            st.close();
        } catch (SQLException e) {
            if (e instanceof SQLiteException) {
                switch (((SQLiteException) e).getResultCode()) {
                    case SQLITE_CONSTRAINT_CHECK:
                        throw new ErroreEccezione("Aula o docente non valido");
                    default:
                        if (e.getErrorCode() == 19) {
                            throw new ErroreEccezione("Vincolo violato: " + e.getMessage());
                        } else {
                            throw new ErroreEccezione(e.getMessage());
                        }
                }
            }
        }

        return result;
    }
    /**
     * Inserisce tutte le prenotazioni di una serie.
     * L'operazione fallisce se non è possibile una delle prenotazioni.
     * 
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @pre {@code prima_prenotazione != null} e ha una data di fine della ricorrenza; l'aula e il docente indicati esistono nel database
     * @post Se il risultato non è {@code Empty} tutte le occorrenze sono presenti nella tabella e condividono lo stesso {@code idRicorrenza}; altrimenti la tabella è invariata
     * @return Le prenotazioni inserite
     * @throws ErroreEccezione Se i dati sono malformati, se non è possibile eseguire la query o se la connessione risulta chiusa
     * @throws ConflictsEccezione Se si verifica un conflitto
     * @see sovrapposizioneprenotazione
     */
    public Iterable<Prenotazione> insertSerie(Prenotazione prima_prenotazione) throws ErroreEccezione{
        // var
        ArrayList<Prenotazione> prenotazioni = new ArrayList<Prenotazione>();
        Prenotazione tmpPrenotazione = null;
        Prenotazione pResult = null;
        List<TuplaIntervallo> occorrenze = generaOccorrenze(prima_prenotazione);
        boolean defaultAutoCommit = true; 
        boolean inviaAggiornamenti = false;

        if (prima_prenotazione == null){
            throw new ErroreEccezione("prenotazione vuota"); 
        }

        try { // try per il commit sql
            defaultAutoCommit = this.conn.getAutoCommit();
            this.conn.setAutoCommit(false);

            //try per inserire la prima prenotazione
            tmpPrenotazione = this.insert(prima_prenotazione);

            if (tmpPrenotazione == null) {throw new ErroreEccezione("Impossibile inserire la prima prenotazione");}
            //devo fare un edit di questa prenotazione perchè la prima avrà idRicorrenza null e non va bene
            //try per l'update

            try (PreparedStatement st2 = this.conn.prepareStatement("UPDATE Prenotazione SET idRicorrenza = ?,dataFineSerie = ? WHERE idPrenotazione = ? RETURNING idPrenotazione,codiceAulaPrenotata,emailDocenteResponsabile,idRicorrenza,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,dataFineSerie;")){
                st2.setInt(1,tmpPrenotazione.getIdPrenotazione());
                st2.setString(2,prima_prenotazione.getFineRicorrenza().format(DateFMT));
                st2.setInt(3,tmpPrenotazione.getIdPrenotazione());
                try (ResultSet rs2 = st2.executeQuery()) {
                    if (rs2.next()) {
                        tmpPrenotazione = new Prenotazione(
                            rs2.getInt("idPrenotazione"),
                            rs2.getString("codiceAulaPrenotata"),
                            rs2.getString("emailDocenteResponsabile"),
                            rs2.getString("denominazioneAttivita"),
                            rs2.getString("tipoAttivita"),
                            (rs2.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs2.getString("dataEOraInizio"), DateTimeFMT),
                            (rs2.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs2.getString("dataEOraFine"), DateTimeFMT),
                            rs2.getInt("idRicorrenza"),
                            (rs2.getString("dataFineSerie") == null)? null :LocalDate.parse(rs2.getString("dataFineSerie"), DateFMT)
                        );
                        prenotazioni.add(tmpPrenotazione);
                    }
                }
            } catch(SQLException e){
                e.printStackTrace();
                throw e;
            }
            
            // ! devi controllare per conflitti prima. Il database non ha check di questo tipo quindi va controllato prima di inserire. Inserisci se nessuna occorrenza è un conflitto.
            // Escludo dalla ricerca quella già inserita
            Set<Integer> exclude = new HashSet<>();
            exclude.add(tmpPrenotazione.getIdPrenotazione()); 
            Set<Integer> s = trovaConflitti(tmpPrenotazione, occorrenze, exclude);
            if (!s.isEmpty()) {
                throw new ConflictsEccezione("Trovati conflitti", s);
            }

            //ora inseriamo a cascata le altre
            for (TuplaIntervallo o : occorrenze){
                //try inserimento in massa delle prenotazioni
                try (PreparedStatement st3 = this.conn.prepareStatement("INSERT INTO Prenotazione (codiceAulaPrenotata,emailDocenteResponsabile,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,idRicorrenza,dataFineSerie) VALUES (?,?,?,?,?,?,?,?) RETURNING idPrenotazione,codiceAulaPrenotata,emailDocenteResponsabile,idRicorrenza,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,dataFineSerie;")){
                    st3.setString(1, prima_prenotazione.getAulaCodice());
                    st3.setString(2, prima_prenotazione.getDocenteEmail());
                    st3.setString(3, prima_prenotazione.getTipo());
                    st3.setString(4, prima_prenotazione.getDenominazione());
                    st3.setString(5, o.inizio.format(DateTimeFMT));
                    st3.setString(6, o.fine.format(DateTimeFMT));
                    st3.setInt   (7, tmpPrenotazione.getIdPrenotazione());
                    st3.setString(8, prima_prenotazione.getFineRicorrenza().format(DateFMT));
                    try (ResultSet rs3 = st3.executeQuery()) {
                        if (rs3.next()) {
                            pResult = new Prenotazione(
                                rs3.getInt("idPrenotazione"),
                                rs3.getString("codiceAulaPrenotata"),
                                rs3.getString("emailDocenteResponsabile"),
                                rs3.getString("denominazioneAttivita"),
                                rs3.getString("tipoAttivita"),
                                (rs3.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs3.getString("dataEOraInizio"), DateTimeFMT),
                                (rs3.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs3.getString("dataEOraFine"), DateTimeFMT),
                                rs3.getInt("idRicorrenza"),
                                (rs3.getString("dataFineSerie") == null)? null :LocalDate.parse(rs3.getString("dataFineSerie"), DateFMT)
                            );
                            prenotazioni.add(pResult);
                        }
                    }catch(SQLException e){
                        throw e;
                    }

                }catch(SQLException e){
                    throw e;
                }

            }//chiusura for

            inviaAggiornamenti = true;
        }catch(SQLException e){//catch del commit sql
            inviaAggiornamenti = false;
            prenotazioni = null;
        } catch (ErroreEccezione e) {
            throw e;
        }finally {//finally del commit sql

            try {
                if (!this.conn.getAutoCommit()) {
                    if (inviaAggiornamenti) {
                        this.conn.commit();
                    } else {
                        this.conn.rollback();
                    }
                }
                this.conn.setAutoCommit(defaultAutoCommit);
            } catch (SQLException e) {
                
            }
        }

        return prenotazioni;
    }
    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica la prenotazione presente nella tabella {@code Prenotazione} identificandola con il {@link Prenotazione#getIdPrenotazione()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param prenotazione_modificata Prenotazione con i valori da modificare
     * @pre {@code prenotazione_modificata != null}
     * @post Se il risultato non è {@code null} la tabella contiene la prenotazione con i valori di {@code prenotazione_modificata}; altrimenti la tabella è invariata
     * @return La prenotazione modificata, {@code null} se non esiste una prenotazione con lo stesso {@link Prenotazione#getIdPrenotazione()}, se la modifica la farebbe sovrapporre a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione) o se la modifica fallisce
     * @throws ErroreEccezione Se i dati sono malformati, se non è possibile eseguire la query o se la connessione risulta chiusa
     * @see sovrapposizioneprenotazione
     */
    @Override 
    public Prenotazione edit(Prenotazione prenotazione_modificata) throws ErroreEccezione {
        // Check iniziali
        if (prenotazione_modificata == null) throw new ErroreEccezione("Prenotazione assente.");
        if (prenotazione_modificata.getIdPrenotazione() == null || prenotazione_modificata.getIdPrenotazione() < 0) {
            throw new ErroreEccezione("Id prenotazione non valido: " + prenotazione_modificata.getIdPrenotazione());
        }
        
        if (prenotazione_modificata.getFineRicorrenza() != null) {
            if (prenotazione_modificata.getFineRicorrenza().isBefore(prenotazione_modificata.getInizio().toLocalDate())) {
                throw new ErroreEccezione("La fine della ricorrenza precede l'inizio della prenotazione.");
            }
            if (prenotazione_modificata.getFine().isAfter(prenotazione_modificata.getInizio().plusWeeks(1))) {
                throw new ErroreEccezione("Una prenotazione ricorrente non può durare più di una settimana");
            }
        }
        // disabilitazione temporanea di autocommit in modo da inviare le modifiche solo alla fine
        boolean defaultautocommit = true; 
        boolean inviaAggiornamenti = false;
        Prenotazione result = null;
        // tutto nel try in quanto un errore deve riportare allo stato precedente, solo questo catch cattura, al più gli altri catch propagano l'errore
        try {
            defaultautocommit = this.conn.getAutoCommit();
            this.conn.setAutoCommit(false);
            // ottiene il valore com'è in memoria per confrontare ciò che è stato modificato
            Prenotazione inMemoria = this.get(prenotazione_modificata.getIdPrenotazione());

            // se non lo trova non può modificarlo, va prima inserito
            if (inMemoria == null) {
                throw new ErroreEccezione("Nessuna prenotazione corrispondente trovata in memoria.");
            }
            List<TuplaIdInizio> precedenti = new ArrayList<>();
            List<TuplaIdInizio> successive = new ArrayList<>();
            // si ottengono tutte le occorrenze della stessa serie della prenotazione e le catalogo per precedenti e successive in questo modo posso 
            // andare ad aggiornare i vecchi in conformità con in nuovi (tipo dataFineRicorrenza). I successivi possono subire variazioni come eliminazioni se fineRicorrenza si anticipa
            // o inserimenti se procrastino. Se in memoria la prenotazione era singola, allora non c'è alcun id Ricorrenza e prec e succ rimangono vuoti.
            // se in memoria c'ea una serie e ora non c'è più allora sono eliminate solo le occorrenze succesive.
            if (inMemoria.getIdRicorrenza() != null) {
                for (TuplaIdInizio r : this.getSerieShort(inMemoria.getIdRicorrenza())) {
                    if (prenotazione_modificata.getIdPrenotazione().equals(r.id)) continue;
                    if (r.inizio.isBefore(inMemoria.getInizio())) {
                        precedenti.add(r);
                    } else {
                        successive.add(r);
                    };
                }
            }

            // Qui genero tutte le occorrenze per cui poi devo verificare i conflitti, sfruttando autocommit false posso generare, 
            // validarle una ad una e se una genera un errore allora c'è stato un conflitto e torno indietro
            List<TuplaIntervallo> occorrenze = generaOccorrenze(prenotazione_modificata);
            
            // dalla ricerca dei conflitti vanno esclusi la prenotazione stessa e le successive in quanto presenti in memoria sicuramente avranno conflitti con la medesima o al più saranno modificate e scompariranno da quello slot. ad es. intervallo cambiato, la prenotazione successiva non si troverà più lì
            Set<Integer> esclusiDaiCheck = new HashSet<>();
            esclusiDaiCheck.add(prenotazione_modificata.getIdPrenotazione());
            for (TuplaIdInizio r : successive) {
                esclusiDaiCheck.add(r.id);
            }
            // penso che trovaconflitti possa tornare utile, la lascio come funzione indipendente così come lo è generaOccorrenza. Credo possa essere riusata anche da inserisci serie o funzioni. simili
            Set<Integer> conflitti = trovaConflitti(prenotazione_modificata,occorrenze, esclusiDaiCheck);
            
            // Per ora lascio questo ConflictsEccezione perchè c'era l'idea di mostrare i conflitti
            // TODO qualora non si volesse fare allora si può volendo semplificare ulteriormente
            if (!conflitti.isEmpty()) {
                throw new ConflictsEccezione("Conflitti trovati", conflitti);
            }


            // tutti i precedenti alla data di fine serie devono avere ovviamente dataFineSerie uguale alla modifica fatta
            if (!precedenti.isEmpty()) {
                try (PreparedStatement st = this.conn.prepareStatement("UPDATE Prenotazione SET dataFineSerie = ? WHERE idRicorrenza = ? AND dataEOraInizio < ?")) {
                    if (prenotazione_modificata.getFineRicorrenza()==null) {
                        Duration d = Duration.between(inMemoria.getInizio(), inMemoria.getFine());
                        LocalDateTime last = null;
                        for (TuplaIdInizio t : precedenti) {
                            LocalDateTime f = t.inizio.plus(d);
                            if (last == null || last.isBefore(f)) {
                                last=f;
                            }
                        }
                        st.setString(1, last.toLocalDate().format(DateFMT));
                    } else st.setString(1, prenotazione_modificata.getFineRicorrenza().format(DateFMT));
                    if (inMemoria.getIdRicorrenza()==null) st.setNull(2, Types.INTEGER);
                    else st.setInt(2, inMemoria.getIdRicorrenza());
                    st.setString(3, prenotazione_modificata.getInizio().format(DateTimeFMT));
                    st.executeUpdate();
                }
            }
            
            // TODO - da confermare, sono ancora un po' in dubbio su questa parte del ragionamento
            // l'id della prenotazione corrente diventa una nuova serie. trovo sia il modo più intuitivo per gestire insieme il cambiamento di un prenotazione in mezzo a una serie che effettua
            // modifiche anche sulla prenotazione stess, tipo sul docente o su aula, se dovesse ritoccare solo una cosa, avremmo due prenotazioni staccate, certo forse scomodo ma non credo sia totalmente scorretto
            // non so se vada contro un requisito, devo controllare. 
            Integer nuovoIdSerie = (prenotazione_modificata.getFineRicorrenza() == null) ? null : Integer.valueOf(prenotazione_modificata.getIdPrenotazione());
            // if (occorrenze.size()>0){
                try (PreparedStatement st_update = this.conn.prepareStatement("UPDATE Prenotazione SET codiceAulaPrenotata = ?, emailDocenteResponsabile = ?, denominazioneAttivita = ?, tipoAttivita = ?, dataEOraInizio = ?, dataEOraFine = ?, idRicorrenza = ?, dataFineSerie = ? WHERE idPrenotazione = ?")) {
                    st_update.setString(1, prenotazione_modificata.getAulaCodice());
                    st_update.setString(2, prenotazione_modificata.getDocenteEmail());
                    st_update.setString(3, prenotazione_modificata.getDenominazione());
                    st_update.setString(4, prenotazione_modificata.getTipo());;
                    st_update.setInt(9, prenotazione_modificata.getIdPrenotazione());
                    if (nuovoIdSerie == null) st_update.setNull(7, Types.INTEGER);
                    else st_update.setInt(7, nuovoIdSerie);
                    if (prenotazione_modificata.getFineRicorrenza() == null) st_update.setNull(8, Types.VARCHAR);
                    else st_update.setString(8, prenotazione_modificata.getFineRicorrenza().format(DateFMT));
                    // se vi sono successive da aggiornare, aggiornale, altrimenti creale nuove
                    // essenzialmente prima aggiorna le esistenti, poi crea. così è inutili cancellarle per poi reinserirle. mi salvo le successive e le modifico.
                    // noncausano sovrapposizioni perchè escluse dalla ricerca. 
                    // TODO - controllare se le collezioni sono giuste, o se si possono cambiare
                    for (int i = 0; i < occorrenze.size()+1; i++) {
                        if (i <= successive.size()) {
                            st_update.setString(5, occorrenze.get(i).inizio.format(DateTimeFMT));
                            st_update.setString(6, occorrenze.get(i).fine.format(DateTimeFMT));
                            if (i==0) {
                                st_update.setInt(9, prenotazione_modificata.getIdPrenotazione());
                                System.out.println(String.valueOf(i)+" "+prenotazione_modificata.getIdPrenotazione());

                            } else {
                                st_update.setInt(9, successive.get(i-1).id);
                                System.out.println(String.valueOf(i)+" "+successive.get(i-1).id);
                            }
                            if (st_update.executeUpdate() != 1) {
                                throw new ErroreEccezione("Prenotazione non trovata. Id: " + prenotazione_modificata.getIdPrenotazione());
                            }
                        } else {
                            try (PreparedStatement st_insert = this.conn.prepareStatement("INSERT INTO Prenotazione (codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                                st_insert.setString(1, prenotazione_modificata.getAulaCodice());
                                st_insert.setString(2, prenotazione_modificata.getDocenteEmail());
                                st_insert.setString(3, prenotazione_modificata.getDenominazione());
                                st_insert.setString(4, prenotazione_modificata.getTipo());
                                st_insert.setString(5, occorrenze.get(i).inizio.format(DateTimeFMT));
                                st_insert.setString(6, occorrenze.get(i).fine.format(DateTimeFMT));
                                if (nuovoIdSerie == null) st_insert.setNull(7, Types.INTEGER);
                                else st_insert.setInt(7, nuovoIdSerie);
                                if (prenotazione_modificata.getFineRicorrenza() == null) st_insert.setNull(8, Types.VARCHAR);
                                else st_insert.setString(8, prenotazione_modificata.getFineRicorrenza().format(DateFMT));
                                st_insert.executeUpdate();
                            }
                        }
                    }
                    // se sono finite le occorrenze generate allora sono finite le occorenze ceh questa prenotazione modificata possiede dunque bisogna togliere le successive in avanzo
                    for (int i = occorrenze.size() - 1; i < successive.size(); i++) {
                        if (i<0) continue;
                        try (PreparedStatement st = this.conn.prepareStatement("DELETE FROM Prenotazione WHERE idPrenotazione = ?")) {
                            st.setInt(1, successive.get(i).id);
                            st.executeUpdate();
                        }
                    }
                }
            
            // se arriva qui senza errori allora posso confermare le modifiche
            // leggo il risultato in memoria, evito di usare qui returnings. più che altro perchè non ho un punto esatto in cui faccio questa modifica e potrei salvarla. quindi piuttosto uso una query in più
            // per ritornarla 
            result = get(prenotazione_modificata.getIdPrenotazione());
            // non dovrebbe essere possibile ma meglio controllare, penso che possa accadere solo con della concorrenza se viene eliminato mentre la modifica avviene, al momento non è thread safe quindi
            // non credo verrà usato in un thread, spero. Nel caso penso serva un mutex su this.conn
            if (result == null) {
                throw new ErroreEccezione("Prenotazione non trovata dopo la modifica. Id: " +prenotazione_modificata.getIdPrenotazione());
            }
            inviaAggiornamenti = true;
        } catch (SQLException e) {

        } finally {
            // eseguito a priori che vi sia stato un catch error o meno. controlla se in auto commit o meno, dovrebbe per flusso non essere ma la wiki dice che non va usato rolback senza
            // disattivare autocommit quindi meglio il controllo. commit se tutto bene, rollback se c'è stato un errore. dunque ripristina lo stato di autocommit di default. qui serve un trycatch
            // potrebbero trovare la connessione chiusa, strano, idealmente posssibile, meglio metterci un try/catch
            try {
                if (!this.conn.getAutoCommit()) {
                    if (inviaAggiornamenti) {
                        this.conn.commit();
                    } else {
                        this.conn.rollback();
                    }
                }
                this.conn.setAutoCommit(defaultautocommit);
            } catch (SQLException e) {
            }
        }
        return result;
    }

    /**
     * Ritorna le prenotazioni di una serie come lista tupla di Id - data e ora di inizio.
     * @param idSerie Id della serie di cui cercare le occorrenze
     * @return La lista deglle occorrenze. Propaga l'eventuale errore
     * @throws SQLException Qualora la connessione fosse chiusa o se la query genera un errore
     */
    private List<TuplaIdInizio> getSerieShort(Integer idSerie) throws SQLException {
        List<TuplaIdInizio> r = new ArrayList<>();
        try (PreparedStatement st = this.conn.prepareStatement(
                "SELECT idPrenotazione, dataEOraInizio FROM Prenotazione WHERE idRicorrenza = ? ORDER BY dataEOraInizio")) {
            st.setInt(1, idSerie);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    r.add(new TuplaIdInizio(
                        rs.getInt("idPrenotazione"),
                        LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT)));
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        return r;
    }
    /**
     * Ritorna una prenotazione ricercata per il suo id passato come parametro
     * @param id L'id della prenotazione {@link Prenotazione#getIdPrenotazione()}
     * @return La prenotazione se salvata in memoria, altrimenti {@code null}
     * @throws ErroreEccezione Qualora la connessione fosse chiusa o se la query genera un errore
     */
    public Prenotazione get(Integer id) throws ErroreEccezione {
        Prenotazione result = null;
        if (id != null){
            try {
                if (this.conn.isClosed()) throw new ErroreEccezione("Connessione chiusa");
            } catch (SQLException e) {
                throw new ErroreEccezione("Non è possibile accedere al database");
            }
            try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie FROM Prenotazione WHERE idPrenotazione = ?")) {
                st.setInt(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) {
                        result = new Prenotazione(
                            rs.getInt("idPrenotazione"),
                            rs.getString("codiceAulaPrenotata"),
                            rs.getString("emailDocenteResponsabile"),
                            rs.getString("denominazioneAttivita"),
                            rs.getString("tipoAttivita"),
                            (rs.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT),
                            (rs.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT),
                            rs.getInt("idRicorrenza"),
                            (rs.getString("dataFineSerie") == null)? null :LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                        );
                    }
                    rs.close();
                } catch (SQLException e) {
                    throw new ErroreEccezione("Query malformata");
                }
            } catch (SQLException e) {
                throw new ErroreEccezione("Query malformata");
            }
        }
        return result;
    }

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
     * @throws ErroreEccezione
     */
    @Override 
    public Prenotazione remove(Prenotazione prenotazione_da_rimuovere) throws ErroreEccezione {
        Prenotazione result = null;
        try (PreparedStatement st = this.conn.prepareStatement("DELETE FROM Prenotazione WHERE idPrenotazione = ? RETURNING idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie")) {
            st.setInt(1, prenotazione_da_rimuovere.getIdPrenotazione());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result = new Prenotazione(
                        rs.getInt("idPrenotazione"),
                        rs.getString("codiceAulaPrenotata"),
                        rs.getString("emailDocenteResponsabile"),
                        rs.getString("denominazioneAttivita"),
                        rs.getString("tipoAttivita"),
                        (rs.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT),
                        (rs.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT),
                        rs.getInt("idRicorrenza"),
                        (rs.getString("dataFineSerie") == null)? null :LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                    );
                } else {
                    result = prenotazione_da_rimuovere;
                }
            }
        } catch (SQLException e) {
            throw new ErroreEccezione("Query malformata");
        }
        return result;
    }

    /**
     * Rimuove tutte le prenotazioni il cui id della serie combacia con l'argomento passato
     * 
     * @param idSerie id della serie da rimuovere
     * @param data_di_inizio data inclusa dalla quale iniziare a rimuovere le occorrenze della serie
     * @post Se il risultato è {@code true} nella tabella non esistono più prenotazioni con quell'{@code idRicorrenza}; altrimenti la tabella è invariata
     * @return {@code true} se le prenotazioni sono state rimosse, {@code false} se la rimozione fallisce
     */
    public boolean removeSerie(int idSerie, LocalDateTime data_di_inizio) {
        try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione, dataEOraInizio, idRicorrenza FROM Prenotazione WHERE idRicorrenza = ?")) {
            st.setInt(1, idSerie);
            try (ResultSet rs = st.executeQuery();PreparedStatement del = this.conn.prepareStatement("DELETE FROM Prenotazione WHERE idPrenotazione = ? AND idRicorrenza = ?")) {
                while (rs.next()) {
                    if (!LocalDateTime.parse(rs.getString("dataEOraInizio"),DateTimeFMT).isBefore(data_di_inizio)) {
                        del.setString(1, rs.getString("idPrenotazione"));
                        del.setString(2, rs.getString("idRicorrenza")); 
                        del.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                throw e;
            }
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le prenotazioni presenti nella tabella {@code Prenotazione}.
     * 
     * @post La tabella non è modificata
     * @return Una copia delle prenotazioni presenti nella tabella, vuota se non ce ne sono (mai {@code null})
     * @throws ErroreEccezione Se non è possibile connettersi al database
     */
    @Override 
    public Iterable<Prenotazione> getAll() throws ErroreEccezione {
        ArrayList<Prenotazione> result = new ArrayList<Prenotazione>();
        try (Statement st = this.conn.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie FROM Prenotazione");
            while (rs.next()) {
                Prenotazione a = new Prenotazione(
                    rs.getInt("idPrenotazione"),
                    rs.getString("codiceAulaPrenotata"),
                    rs.getString("emailDocenteResponsabile"),
                    rs.getString("denominazioneAttivita"),
                    rs.getString("tipoAttivita"),
                    (rs.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT),
                    (rs.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT),
                    rs.getInt("idRicorrenza"),
                    (rs.getString("dataFineSerie") == null)? null :LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                );
                result.add(a);
            }
            rs.close();
            st.close();
        } catch (Exception e) {
            throw new ErroreEccezione("Non è possibile ottenere la lista delle prenotazioni");
        }
        return result;
    }
    
    /**
     * Ottieni la lista delle prenotazioni in corso per l'istante di tempo {@code now}
     * @return La lista delle prenotazioni in corso per l'istante di tempo {@code now}
     * @throws ErroreEccezione Qualora non fosse fossibile connettersi al database
     */
    public Iterable<Prenotazione> getInCorso() throws ErroreEccezione {
        ArrayList<Prenotazione> result = new ArrayList<Prenotazione>();
        try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie FROM Prenotazione WHERE dataEOraInizio <= ? AND dataEOraFine >= ?")) {
            LocalDateTime now = LocalDateTime.now();
            st.setString(1, now.format(DateTimeFMT));
            st.setString(2, now.format(DateTimeFMT));
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                Prenotazione a = new Prenotazione(
                    rs.getInt("idPrenotazione"),
                    rs.getString("codiceAulaPrenotata"),
                    rs.getString("emailDocenteResponsabile"),
                    rs.getString("denominazioneAttivita"),
                    rs.getString("tipoAttivita"),
                    (rs.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT),
                    (rs.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT),
                    rs.getInt("idRicorrenza"),
                    (rs.getString("dataFineSerie") == null)? null :LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                );
                result.add(a);
            }
        } catch (Exception e) {
            throw new ErroreEccezione("Non è possibile ottenere la lista delle prenotazioni");
        }
        return result;
    } 

    public Iterable<Prenotazione> getSerie(Integer idRicorrenza) throws ErroreEccezione {
        ArrayList<Prenotazione> result = new ArrayList<Prenotazione>();
        try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie FROM Prenotazione WHERE idRicorrenza = ?")) {
            st.setInt(1, idRicorrenza);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    Prenotazione a =new Prenotazione(
                        rs.getInt("idPrenotazione"),
                        rs.getString("codiceAulaPrenotata"),
                        rs.getString("emailDocenteResponsabile"),
                        rs.getString("denominazioneAttivita"),
                        rs.getString("tipoAttivita"),
                        (rs.getString("dataEOraInizio") == null)? null : LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT),
                        (rs.getString("dataEOraFine") == null)? null :LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT),
                        rs.getInt("idRicorrenza"),
                        (rs.getString("dataFineSerie") == null)? null :LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                    );
                    result.add(a);
                }
            } catch (SQLException e) {
                throw e;
            }
        } catch (Exception e) {
            throw new ErroreEccezione("Non è possibile ottenere la lista delle prenotazi della serie");
        }
        return result;
    }

    /**
     * Ottiene un set con gli id delle prenotazioni in conflitto rispetto a quella data. Consente di passare un set di id da escludere e una lista di occorrenze per le quali effetturare la verifica. Qualora si verifichi, propaga l'errore.
     * @param p Prenotazione
     * @param occorrenze Occorrenze per le quali effettuare la verifica
     * @param esclusiDaiCheck Prenotazioni da escludere
     * @return La lista di prenotazioni in conflitto. Se vuota non ci sono conflitti
     * @throws SQLException Errore generato da una query malformata o da una connessione chiusa.
     */
    public Set<Integer> trovaConflitti(Prenotazione p, List<TuplaIntervallo> occorrenze, Set<Integer> esclusiDaiCheck) throws SQLException {
        Set<Integer> result = new HashSet<>();
        try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione FROM Prenotazione WHERE (codiceAulaPrenotata = ? OR emailDocenteResponsabile = ?) AND dataEOraInizio < ? AND dataEOraFine > ?")) {
            st.setString(1, p.getAulaCodice());
            st.setString(2, p.getDocenteEmail());
            for (TuplaIntervallo o : occorrenze) {
                st.setString(3, o.fine.format(DateTimeFMT));
                st.setString(4, o.inizio.format(DateTimeFMT));
                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        int idTrovato = rs.getInt(1);
                        if (!esclusiDaiCheck.contains(idTrovato)) result.add(idTrovato);
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        return result;
    }
    
}