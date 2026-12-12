package it.unisa.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import org.sqlite.SQLiteException;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Docente;

/**
 * L'archivio che si occupa di gestire i docenti salvati nella tabella {@code Docente} del database.
 * 
 * <p>Ogni docente è identificato dalla propria email istituzionale ({@link Docente#getEmail()}). La tabella ha le seguenti colonne:
 * 
 * | Colonna      | Tipo         | Vincoli         |
 * |--------------|--------------|-----------------|
 * | {@code email}   | VARCHAR(254) | chiave primaria univoca |
 * | {@code nome}    | VARCHAR(30)  |                 |
 * | {@code cognome} | VARCHAR(30)  |                 |
 * 
 * <p>Rimuovere un docente elimina a cascata le prenotazioni di cui è responsabile (vedi {@link PrenotazioneArchivio}).
 * 
 * @invariant Dopo la costruzione la tabella {@code Docente} esiste nel database.
 * @see sovrapposizionedocente
 */
public class DocenteArchivio  implements ArchivioSingolo<Docente> {
    /**
     * Connessione aperta verso il database, passata da {@link Archivio} che ne è il proprietario
     * e la condivide con le altre tabelle.
     */
    private final Connection conn;

    /**
     * Istruzione SQL che crea la tabella {@code Docente} se non esiste già.
     */
    private final String sql_init = "CREATE TABLE IF NOT EXISTS Docente ("
        + " email   VARCHAR(254) NOT NULL PRIMARY KEY,"
        + " nome    VARCHAR(30),"
        + " cognome VARCHAR(30)"
        + ")";

    /**
     * Inizializza con la connessione verso il database e crea la tabella dei docenti se non esiste.
     * 
     * @param conn Connessione sql verso il database
     * @pre {@code conn != null} e la connessione è aperta
     * @post La tabella {@code Docente} esiste
     * @throws SQLException se la creazione della tabella fallisce; la connessione viene chiusa prima di propagare l'eccezione
     */
    DocenteArchivio(Connection conn) throws SQLException {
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
     * Inserisce nella tabella {@code Docente} un nuovo docente passato come parametro
     * 
     * @param docente Il docente da inserire
     * @pre {@code docente != null}
     * @post Se il risultato non è {@code null} il docente è presente nella tabella; altrimenti la tabella è invariata
     * @return Il docente inserito, {@code null} se esiste già un docente con la stessa email istituzionale (vedi @ref sovrapposizionedocente) o se l'inserimento fallisce
     * @see sovrapposizionedocente
     */
    @Override 
    public Docente insert(Docente docente) throws ErroreEccezione {
        Docente result = null;
        try (PreparedStatement st = this.conn.prepareStatement("INSERT INTO Docente (email, nome, cognome) VALUES (?,?,?) RETURNING email,nome,cognome;")){
            st.setString(1, docente.getEmail());
            st.setString(2, docente.getNome());
            st.setString(3, docente.getCognome());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result=new Docente(
                        rs.getString("email"),
                        rs.getString("nome"),
                        rs.getString("cognome")
                    );
                }
            }
            st.close();
        } catch (SQLException e) {
            if (e instanceof SQLiteException) {
                switch (((SQLiteException) e).getResultCode()) {
                    case SQLITE_CONSTRAINT_PRIMARYKEY:
                    case SQLITE_CONSTRAINT_UNIQUE:
                        throw new ErroreEccezione("La mail "+docente.getEmail()+" è già presente nell'archivio");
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

    /********************************************************************************************************************
     * Modifica
     ********************************************************************************************************************/

    /**
     * Modifica un docente presente nella tabella {@code Docente} identificandolo con il {@link Docente#getEmail()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param docente_modificata Docente con i valori da modificare
     * @pre {@code docente_modificata != null}
     * @post Se il risultato non è {@code null} la tabella contiene il docente con i valori di {@code docente_modificata}; altrimenti la tabella è invariata
     * @return Il docente modificato, {@code null} se non esiste un docente con la stessa {@link Docente#getEmail()} o se la modifica fallisce
     * @throws ErroreEccezione Al verificarsi di un errore nella composizione della query
     */
    @Override 
    public Docente edit(Docente docente_modificata) throws ErroreEccezione {
        Docente result = null;
        try (PreparedStatement st = this.conn.prepareStatement("UPDATE Docente SET nome = ?, cognome = ? WHERE email = ? RETURNING email, nome, cognome")){
            st.setString(1, docente_modificata.getNome());
            st.setString(2, docente_modificata.getCognome());
            st.setString(3, docente_modificata.getEmail());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result = new Docente(
                        rs.getString("email"),
                        rs.getString("nome"),
                        rs.getString("cognome")
                    );
                } else {
                    throw new ErroreEccezione("Docente non presente nell'archivio.");
                }
            }
        } catch(SQLException e) {
            throw new ErroreEccezione("Si è verificato un errore nella modficia del docente con email: " +docente_modificata.getEmail());
        }
        return result;
    }

    /********************************************************************************************************************
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un docente presente nella tabella {@code Docente} identificandolo con il {@link Docente#getEmail()} del parametro.
     * Le prenotazioni di cui il docente è responsabile vengono eliminate a cascata.
     * 
     * @param docente_da_rimuovere Docente da rimuovere
     * @pre {@code docente_da_rimuovere != null}
     * @post Se il risultato non è {@code null} il docente e le sue prenotazioni non sono più presenti nel database; altrimenti il database è invariato
     * @return Il docente rimosso, {@code docente_da_rimuovere} se era già stato rimosso, {@code null} se la rimozione fallisce
     * @throws ErroreEccezione Se si verifica un errore nella query o nella sua esecuzione
     */
    @Override
    public Docente remove(Docente docente_da_rimuovere) throws ErroreEccezione {
        Docente result = null;
        try (PreparedStatement st = this.conn.prepareStatement("DELETE FROM Docente WHERE email = ? RETURNING email,nome,cognome;")){
            st.setString(1, docente_da_rimuovere.getEmail());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result=new Docente(
                        rs.getString("email"),
                        rs.getString("nome"),
                        rs.getString("cognome")
                    );
                } else {
                    result = docente_da_rimuovere;
                }
                rs.close();
            }
            st.close();
        }catch(SQLException e){
            throw new ErroreEccezione("Non è possibile rimuove il docente");
        }
        return result;
    }

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutti i docenti presenti nella tabella {@code Docente}.
     * 
     * @post La tabella non è modificata
     * @return Una copia dei docenti presenti nella tabella, vuota se non ce ne sono (mai {@code null})
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle aule
     */
    @Override 
    public Iterable<Docente> getAll() throws ErroreEccezione {
        ArrayList<Docente> resultDocenti = new ArrayList<Docente>();
        try (Statement st = this.conn.createStatement()){
            ResultSet rs = st.executeQuery("SELECT email,nome,cognome FROM Docente;");
            while (rs.next()) {
                Docente d = new Docente(rs.getString("email"), rs.getString("nome"), rs.getString("cognome"));
                resultDocenti.add(d);
            }
            rs.close();
            st.close();
        }catch(Exception e){
            throw new ErroreEccezione("Non è possibile ottenere la lista dei docenti");
        }
        return resultDocenti;
    }
}