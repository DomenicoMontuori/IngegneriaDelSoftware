package it.unisa.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.sqlite.SQLiteException;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Prenotazione;
import it.unisa.utility.Utility;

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
    public Prenotazione insert(Prenotazione prenotazione) {
        Prenotazione result = null;
        try (PreparedStatement st = this.conn.prepareStatement("INSERT INTO Prenotazione (codiceAulaPrenotata,emailDocenteResponsabile,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,idRicorrenza,dataFineSerie) VALUES (?,?,?,?,?,?,?,?) RETURNING idPrenotazione,codiceAulaPrenotata,emailDocenteResponsabile,idRicorrenza,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,dataFineSerie;")){
            st.setString(1, prenotazione.getAulaCodice());
            st.setString(2, prenotazione.getDocenteEmail());
            st.setString(3, prenotazione.getDenominazione());
            st.setString(4, prenotazione.getTipo());
            st.setString(5, prenotazione.getInizio().format(DateTimeFMT));
            st.setString(6, prenotazione.getFine().format(DateTimeFMT));
            st.setInt   (7, prenotazione.getIdRicorrenza());
            st.setString(8, prenotazione.getFineRicorrenza().format(DateFMT));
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
            }

            st.close();
        }catch(SQLException e){

        }
        

        return result;
    }
    
    /**
     * Inserisce tutte le prenotazioni di una serie.
     * L'operazione fallisce se non è possibile una delle prenotazioni.
     * 
     * @param prima_prenotazione La prima prenotazione da cui generare la serie, al suo inserimento si ottiene l'id della serie
     * @pre {@code prima_prenotazione != null} e ha una data di fine della ricorrenza; l'aula e il docente indicati esistono nel database
     * @post Se il risultato non è {@code null} tutte le occorrenze sono presenti nella tabella e condividono lo stesso {@code idRicorrenza}; altrimenti la tabella è invariata
     * @return Le prenotazioni inserite, {@code null} se almeno un'occorrenza si sovrappone a un'altra prenotazione (vedi @ref sovrapposizioneprenotazione) o se l'inserimento fallisce
     * @see sovrapposizioneprenotazione
     */
    public Iterable<Prenotazione> insertSerie(Prenotazione prima_prenotazione) {
        // var
        Prenotazione resultPrenotazioniEsistenti = null;
        ArrayList<Prenotazione> prenotazioniEsistenti = new ArrayList<Prenotazione>();
        ArrayList<Prenotazione> prenotazioniSovrapposte = new ArrayList<Prenotazione>();
        // prima query: cerco se ci sono prenotazioni di quell'aula e/o di quel docente per evitare conflitti
        //CAMBIA QUERY 
        /* devi ottenere una lista di prenotazioni con data e ora dove l'id è diverso dalla prenotazione 
            passata come parametro , dove il docente è lo stesso della prenotazione parametro,così come aula

        */
        try (PreparedStatement st = this.conn.prepareStatement("SELECT dataEOraInizio, dataEOraFine WHERE codiceAulaPrenotata = ? OR emailDocenteResponsabile = ? FROM Prenotazione")){
            st.setString(1, prima_prenotazione.getAulaCodice());
            st.setString(2, prima_prenotazione.getDocenteEmail());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    resultPrenotazioniEsistenti = new Prenotazione(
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
                    prenotazioniEsistenti.add(resultPrenotazioniEsistenti);
                }

            }
            
            st.close();
        }catch(SQLException e){

        }
        //ora bisogna capire se le date coincidono,se il prof è impegnato, ricavare il giorno dalla date ecc
        // devo prendere il pacchetto di Dom che fa il confronto
        for( int i = 0; i < prenotazioniEsistenti.size(); i++){
            //ricavo il giorno
            DayOfWeek giornoPrenotazione = prenotazioniEsistenti.get(i).getInizio().getDayOfWeek();
            //controllo se c'è sovrapposizione di giorni
            if(prima_prenotazione.getInizio().getDayOfWeek() == giornoPrenotazione || prima_prenotazione.getFine().getDayOfWeek() == giornoPrenotazione){
                //controllo sovrapposizione di orari 
                if(prima_prenotazione.getFine().isAfter(prenotazioniEsistenti.get(i)) &&  > )   
                prenotazioniSovrapposte.add(prenotazioniEsistenti.get(i));
            }
        }
        if (prenotazioniSovrapposte.size() != 0){
            //throw new ErroreEccezione("Ci sono sovrapposizioni");
            // TO-DO: eccezione custom

        }

        //senza conflitti si può procedere a fare l'inserimento, si procede alla query 2 
        //pensa alla query per aggiungere le serie ricorrenti
        try (PreparedStatement st2 = this.conn.prepareStatement("SELECT dataEOraInizio, dataEOraFine WHERE codiceAulaPrenotata = ? OR emailDocenteResponsabile = ? FROM Prenotazione")){

        }catch(SQLException e){

        }
        
        
        return null;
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
     * @see sovrapposizioneprenotazione
     */
    @Override 
    public Prenotazione edit(Prenotazione prenotazione_modificata) throws ErroreEccezione {
        Prenotazione result = null;
        try (PreparedStatement st = this.conn.prepareStatement("SELECT dataFineSerie, idRicorrenza FROM Prenotazione WHERE idPrenotazione = ?")) {
            st.setInt(1, prenotazione_modificata.getIdPrenotazione());
            ResultSet rs = st.executeQuery();
            if (rs.next()) {
                // trovata una prenotazione in memoria
                if ((prenotazione_modificata.getFineRicorrenza()==null && rs.getString("dataFineSerie")==null) ||(prenotazione_modificata.getFineRicorrenza()!=null && rs.getString("dataFineSerie")!=null&&prenotazione_modificata.getFineRicorrenza().format(DateFMT).equals(rs.getString("dataFineSerie")))) {
                    // non è cambiato nulla, non tocca i parametri di ricorrenza
                } else if (prenotazione_modificata.getFineRicorrenza()==null && rs.getString("dataFineSerie")!=null) {
                    // da riccorente a singola
                    try (PreparedStatement st_deleteSeries = this.conn.prepareStatement("DELETE FROM Prenotazione WHERE idRicorrenza = ? AND idPrenotazione != ?")) {
                        st_deleteSeries.setInt(1, rs.getInt("idRicorrenza"));
                        st_deleteSeries.setInt(2, prenotazione_modificata.getIdPrenotazione());
                        st_deleteSeries.executeUpdate();
                    }
                    try (PreparedStatement st_clearDataOnCurrent = this.conn.prepareStatement("UPDATE Prenotazione SET (idRicorrenza = ?, dataFineSerie = ?) WHERE idPrenotazione = ?")) {
                        st_clearDataOnCurrent.setNull(1, java.sql.Types.INTEGER);
                        st_clearDataOnCurrent.setNull(2, java.sql.Types.VARCHAR);
                        st_clearDataOnCurrent.setInt (3, prenotazione_modificata.getIdPrenotazione());
                        st_clearDataOnCurrent.execute();
                    }
                } else if (prenotazione_modificata.getFineRicorrenza()!=null &&  rs.getString("dataFineSerie")==null) {
                    // da singola a ricorrente
                    try (PreparedStatement st_checkSlots = this.conn.prepareStatement("SELECT dataEOraInizio, dataEOraFine, idPrenotazione FROM Prenotazione WHERE idPrenotazione != ? AND (codiceAulaPrenotata = ? OR emailDocenteResponsabile = ?) ")) {
                        st_checkSlots.setInt   (1, prenotazione_modificata.getIdPrenotazione());
                        st_checkSlots.setString(2, prenotazione_modificata.getAulaCodice());
                        st_checkSlots.setString(3, prenotazione_modificata.getDocenteEmail());
                        try (ResultSet rs_checkSlot = st_checkSlots.executeQuery()) {
                            ArrayList<Integer> conflicts = new ArrayList<>(); 
                            while (rs_checkSlot.next()) {
                                LocalDateTime checkSlotInizio = LocalDateTime.parse(rs_checkSlot.getString("dataEOraInizio"), DateTimeFMT);
                                LocalDateTime checkSlotFine = LocalDateTime.parse(rs_checkSlot.getString("dataEOraFine"), DateTimeFMT);
                                if (!prenotazione_modificata.getFineRicorrenza().isBefore(checkSlotInizio.toLocalDate())) {
                                    if (Utility.checkSovrapposizioneIntervalli(prenotazione_modificata.getInizio(), prenotazione_modificata.getFine(), checkSlotInizio, checkSlotFine)) {
                                        conflicts.add(rs_checkSlot.getInt("idPrenotazione"));
                                    }
                                }
                            }
                            if (conflicts.size()>0) {
                                // usa conflicts list
                                throw new ErroreEccezione("Conflitti trovati: "+conflicts.toString()); // TODO - Ritorna errori conflitti
                            } else {
                                try (PreparedStatement st_insert = this.conn.prepareStatement("INSERT INTO Prenotazione (codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")){
                                    Prenotazione pdaInserire = new Prenotazione(null, prenotazione_modificata.getAulaCodice(), prenotazione_modificata.getDocenteEmail(), prenotazione_modificata.getDenominazione(), prenotazione_modificata.getTipo(), prenotazione_modificata.getInizio(), prenotazione_modificata.getFine(), prenotazione_modificata.getIdPrenotazione(), prenotazione_modificata.getFineRicorrenza());
                                    pdaInserire.setInizio(pdaInserire.getInizio().plusWeeks(1));
                                    pdaInserire.setFine(pdaInserire.getFine().plusWeeks(1));
                                    while (!pdaInserire.getInizio().toLocalDate().isAfter(prenotazione_modificata.getFineRicorrenza())) {
                                        st_insert.setString(1, pdaInserire.getAulaCodice());
                                        st_insert.setString(2, pdaInserire.getDocenteEmail());
                                        st_insert.setString(3, pdaInserire.getDenominazione());
                                        st_insert.setString(4, pdaInserire.getTipo());
                                        st_insert.setString(5, pdaInserire.getInizio().format(DateTimeFMT));
                                        st_insert.setString(6, pdaInserire.getFine().format(DateTimeFMT));
                                        st_insert.setInt   (7, pdaInserire.getIdRicorrenza());
                                        st_insert.setString(8, pdaInserire.getFineRicorrenza().format(DateFMT));
                                        st_insert.execute();
                                        pdaInserire.setInizio(pdaInserire.getInizio().plusWeeks(1));
                                        pdaInserire.setFine(pdaInserire.getFine().plusWeeks(1));
                                    }
                                    
                                    st_insert.close();
                                } catch (SQLException e) {
                                    // TODO - eccezioni
                                }
                                try (PreparedStatement st_clearDataOnCurrent = this.conn.prepareStatement("UPDATE Prenotazione SET (idRicorrenza = ?, dataFineSerie = ?) WHERE idPrenotazione = ?")) {
                                    st_clearDataOnCurrent.setInt   (1, prenotazione_modificata.getIdPrenotazione());
                                    st_clearDataOnCurrent.setString(2, prenotazione_modificata.getFineRicorrenza().format(DateTimeFMT));
                                    st_clearDataOnCurrent.setInt   (3, prenotazione_modificata.getIdPrenotazione());
                                    st_clearDataOnCurrent.execute();
                                }
                            }
                        }
                    }
                } else if (prenotazione_modificata.getFineRicorrenza()!=null && rs.getString("dataFineSerie")!=null) {
                    // nessuno dei due è nullo ma
                    LocalDate ld = LocalDate.parse(rs.getString("dataFineSerie"), DateFMT);
                    if (prenotazione_modificata.getFineRicorrenza().isEqual(ld)) {
                        // sono uguali nessuna modifica
                    } else if (prenotazione_modificata.getFineRicorrenza().isBefore(ld)) {
                        // è stata anticipata
                        // quindi vedere se bisogna rimuovere prenotazioni nell'arco di tempo getFineRicorrenza ld
                        List<Prenotazione> ar = (List<Prenotazione>) this.getSerie(prenotazione_modificata.getIdRicorrenza());
                        List<Prenotazione> a  = ar.stream().filter(p -> prenotazione_modificata.getFineRicorrenza().isBefore(p.getInizio().toLocalDate())).collect(Collectors.toList());
                        try (PreparedStatement del = this.conn.prepareStatement("DELETE FROM Prenotazione WHERE idPrenotazione = ? AND idRicorrenza = ?")) {
                            for (Prenotazione prenotazione_da_cancellare : a) {
                                del.setInt(1, prenotazione_da_cancellare.getIdPrenotazione());
                                del.setInt(2, prenotazione_modificata.getIdRicorrenza()); // TODO - Forse un controllo inutile, nel caso rimuovere dalla query
                                del.executeUpdate();
                            }
                            del.close();
                        }
                    } else {
                        // è stata posticipata 
                        // check delle occorrenze da inserire - dunque inserisci o lancia errore
                        // ! 
                        List<Prenotazione> serie = (List<Prenotazione>) this.getSerie(prenotazione_modificata.getIdRicorrenza());
                        LocalDate last = null;
                        for (Prenotazione p : serie) {
                            if (last == null) last = p.getInizio().toLocalDate();
                            else if (p.getInizio().toLocalDate().isAfter(last)) last = p.getInizio().toLocalDate();
                        }
                        if (last ==null) {
                            throw new ErroreEccezione("Riscontrato un errore a livello della logica del codice. Nessuna prenotazione della serie trovata. La prenotazione non esiste più in memoria");
                        } else {
                            last = last.plusWeeks(1);
                            if (!last.isAfter(prenotazione_modificata.getFineRicorrenza())) {
                                // bisogna aggiungere altre prenotazioni
                                // controllare conflitti
                                try (PreparedStatement st_checkSlots = this.conn.prepareStatement("SELECT dataEOraInizio, dataEOraFine, idPrenotazione FROM Prenotazione WHERE idRicorrenza != ? AND (codiceAulaPrenotata = ? OR emailDocenteResponsabile = ?)")) {
                                    st_checkSlots.setInt(1, prenotazione_modificata.getIdRicorrenza());
                                    st_checkSlots.setString(2, prenotazione_modificata.getAulaCodice());
                                    st_checkSlots.setString(3, prenotazione_modificata.getDocenteEmail());
                                    try (ResultSet rs_checkSlots = st_checkSlots.executeQuery()) {
                                        ArrayList<Integer> conflicts = new ArrayList<>(); 
                                        while (rs_checkSlots.next()) {
                                            LocalDateTime checkSlotInizio = LocalDateTime.parse(rs_checkSlots.getString("dataEOraInizio"), DateTimeFMT);
                                            LocalDateTime checkSlotFine = LocalDateTime.parse(rs_checkSlots.getString("dataEOraFine"), DateTimeFMT);
                                            if (!prenotazione_modificata.getFineRicorrenza().isBefore(checkSlotInizio.toLocalDate())) {
                                                if (Utility.checkSovrapposizioneIntervalli(prenotazione_modificata.getInizio(), prenotazione_modificata.getFine(), checkSlotInizio, checkSlotFine)) {
                                                    conflicts.add(rs_checkSlots.getInt("idPrenotazione"));
                                                }
                                            }
                                        }
                                        if (conflicts.size()>0) {
                                            // userà conflicts list
                                            throw new ErroreEccezione("Conflitti trovati: "+conflicts.toString()); // TODO - Ritorna errori conflitti
                                        } else {
                                            try (PreparedStatement st_insert = this.conn.prepareStatement("INSERT INTO Prenotazione (codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")){
                                                // La prima da inserire è quella traslata di una settimana quindi inizio l'inserimento da quella
                                                LocalDateTime lastInizio = prenotazione_modificata.getInizio().withYear(last.getYear()).withDayOfYear(last.getDayOfYear());
                                                LocalDateTime lastFine = lastInizio.plusMinutes(Duration.between(prenotazione_modificata.getInizio(), prenotazione_modificata.getFine()).toMinutes());
                                                Prenotazione pdaInserire = new Prenotazione(null, prenotazione_modificata.getAulaCodice(), prenotazione_modificata.getDocenteEmail(), prenotazione_modificata.getDenominazione(), prenotazione_modificata.getTipo(), lastInizio, lastFine, prenotazione_modificata.getIdPrenotazione(), prenotazione_modificata.getFineRicorrenza());
                                                while (!pdaInserire.getInizio().toLocalDate().isAfter(prenotazione_modificata.getFineRicorrenza())) {
                                                    st_insert.setString(1, pdaInserire.getAulaCodice());
                                                    st_insert.setString(2, pdaInserire.getDocenteEmail());
                                                    st_insert.setString(3, pdaInserire.getDenominazione());
                                                    st_insert.setString(4, pdaInserire.getTipo());
                                                    st_insert.setString(5, pdaInserire.getInizio().format(DateTimeFMT));
                                                    st_insert.setString(6, pdaInserire.getFine().format(DateTimeFMT));
                                                    st_insert.setInt   (7, prenotazione_modificata.getIdRicorrenza());
                                                    st_insert.setString(8, pdaInserire.getFineRicorrenza().format(DateFMT));
                                                    st_insert.execute();
                                                    pdaInserire.setInizio(pdaInserire.getInizio().plusWeeks(1));
                                                    pdaInserire.setFine(pdaInserire.getFine().plusWeeks(1));
                                                }
                                                
                                                st_insert.close();
                                            } catch (SQLException e) {
                                                // TODO - eccezioni
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        //FINE
                    }
                }

                // Dunque aggiorna anche gli altri campi
                try (PreparedStatement st2 = this.conn.prepareStatement("UPDATE Prenotazione SET (codiceAulaPrenotata = ?, emailDocenteResponsabile = ?, denominazioneAttivita = ?, tipoAttivita = ?, dataEOraInizio = ?, dataEOraFine = ?) WHERE idPrenotazione = ? RETURNING idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie")){
                        st2.setString(1, prenotazione_modificata.getAulaCodice());
                        st2.setString(2, prenotazione_modificata.getDocenteEmail());
                        st2.setString(3, prenotazione_modificata.getDenominazione());
                        st2.setString(4, prenotazione_modificata.getTipo());
                        st2.setString(5, prenotazione_modificata.getInizio().format(DateTimeFMT));
                        st2.setString(6, prenotazione_modificata.getFine().format(DateTimeFMT));
                        st2.setInt   (7, prenotazione_modificata.getIdRicorrenza());
                        try (ResultSet rs2 = st2.executeQuery()) {
                            if (rs2.next()) {
                                result=new Prenotazione(
                                    rs2.getInt("idPrenotazione"),
                                    rs2.getString("codiceAulaPrenotata"),
                                    rs2.getString("emailDocenteResponsabile"),
                                    rs2.getString("denominazioneAttivita"),
                                    rs2.getString("tipoAttivita"), 
                                    LocalDateTime.parse(rs2.getString("dataEOraInizio"), DateTimeFMT), 
                                    LocalDateTime.parse(rs2.getString("dataEOraFine"), DateTimeFMT), 
                                    rs2.getInt("idRicorrenza"),
                                    LocalDate.parse(rs2.getString("dataFineSerie"), DateFMT)
                                );
                            } else {
                                throw new ErroreEccezione("Prenotazione non trovata. Id: "+prenotazione_modificata.getIdPrenotazione());
                            }
                            rs.close();
                        }
                        st2.close();
                    } catch (SQLException e) {
                        // TODO
                        if (e instanceof SQLiteException) {
                            switch (((SQLiteException) e).getResultCode()) {
                                default:
                                    if (e.getErrorCode() == 19) {
                                        throw new ErroreEccezione("Vincolo violato: " + e.getMessage());
                                    } else {
                                        throw new ErroreEccezione(e.getMessage());
                                    }
                            }
                        }
                    }
            } else {
                throw new ErroreEccezione("Nessuna prenotazione corrispondente trovata in memoria.");
            }
        } catch (SQLException e) {

        }



        // Poi 
        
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
     */
    @Override 
    public Prenotazione remove(Prenotazione prenotazione_da_rimuovere) {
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
                        LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT), 
                        LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT), 
                        rs.getInt("idRicorrenza"),
                        LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                    );
                } else {
                    result = prenotazione_da_rimuovere;
                }
            }
        } catch (SQLException e) {
            // TODO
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
        try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione, dataEOraInizio FROM Prenotazione WHERE idRicorrenza = ?")) {
            st.setInt(1, idSerie);
            ResultSet rs = st.executeQuery();
            try (PreparedStatement del = this.conn.prepareStatement("DELETE FROM Prenotazione WHERE idPrenotazione = ? AND idRicorrenza = ?")) {
                while (rs.next()) {
                    if (!LocalDateTime.parse(rs.getString("dataEOraInizio")).isBefore(data_di_inizio)) {
                        del.setString(1, rs.getString("idPrenotazione"));
                        del.setString(2, rs.getString("idRicorrenza")); // TODO - Forse un controllo inutile, nel caso rimuovere dalla query
                        del.executeUpdate();
                    }
                }
                del.close();
            } catch (SQLException e) {
                throw e;
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
        }
        return false;
    }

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
    public Iterable<Prenotazione> getAll() {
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
                    LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT), 
                    LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT), 
                    rs.getInt("idRicorrenza"),
                    LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                );
                result.add(a);
            }
            rs.close();
            st.close();
        } catch (Exception e) {
            //TODO - Gestire le eccezioni
        }
        return result;
    }

    public Iterable<Prenotazione> getSerie(Integer idRicorrenza) {
        ArrayList<Prenotazione> result = new ArrayList<Prenotazione>();
        try (PreparedStatement st = this.conn.prepareStatement("SELECT idPrenotazione, codiceAulaPrenotata, emailDocenteResponsabile, denominazioneAttivita, tipoAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie FROM Prenotazione WHERE idRicorrenza = ?")) {
            st.setInt(1, idRicorrenza);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    Prenotazione a = new Prenotazione(
                        rs.getInt("idPrenotazione"),
                        rs.getString("codiceAulaPrenotata"),
                        rs.getString("emailDocenteResponsabile"),
                        rs.getString("denominazioneAttivita"),
                        rs.getString("tipoAttivita"), 
                        LocalDateTime.parse(rs.getString("dataEOraInizio"), DateTimeFMT), 
                        LocalDateTime.parse(rs.getString("dataEOraFine"), DateTimeFMT), 
                        rs.getInt("idRicorrenza"),
                        LocalDate.parse(rs.getString("dataFineSerie"), DateFMT)
                    );
                    result.add(a);
                }
                rs.close();
            } catch (SQLException e) {
                // TODO
            }
            st.close();
        } catch (Exception e) {
            //TODO - Gestire le eccezioni
        }
        return result;
    }


    
}