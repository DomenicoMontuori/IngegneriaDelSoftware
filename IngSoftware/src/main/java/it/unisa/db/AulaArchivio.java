package it.unisa.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import org.sqlite.SQLiteException;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;

/**
 * Archivio che si occupa di gestire le aule salvate nella tabella {@code Aula} del database.
 * 
 * <p>Ogni aula è identificata dal proprio codice ({@link Aula#getCodice()}). La tabella ha le seguenti colonne:
 * 
 * | Colonna      | Tipo         | Vincoli                                   |
 * |--------------|--------------|-------------------------------------------|
 * | {@code codiceAula} | VARCHAR(100) | chiave primaria univoca             |
 * | {@code nome}       | VARCHAR(100) | non vuota spazi esclusi             |
 * | {@code edificio}   | VARCHAR(100) | non vuoto spazi esclusi             |
 * | {@code piano}      | INT          |                                     |
 * | {@code capienza}   | INT          | obbligatoria, strettamente maggiore di 0 |
 * 
 * <p>Rimuovere un'aula elimina a cascata le prenotazioni associate (vedi {@link PrenotazioneArchivio}).
 * 
 * @invariant Dopo la costruzione la tabella {@code Aula} esiste nel database.
 * @see sovrapposizioneaula
 */
public class AulaArchivio implements ArchivioSingolo<Aula> {
    /**
     * Connessione aperta verso il database, passata da {@link Archivio} che ne è il proprietario
     * e la condivide con le altre tabelle.
     */
    private final Connection conn;

    /**
     * Istruzione SQL che crea la tabella {@code Aula} se non esiste già.
     * Il vincolo {@code CHECK (capienza > 0)} replica a livello di database il controllo del costruttore di {@link Aula}.
     */
    private final String sql_init = "CREATE TABLE IF NOT EXISTS Aula ("
        + " codiceAula VARCHAR(100) NOT NULL PRIMARY KEY,"
        + " nome       VARCHAR(100),"
        + " edificio   VARCHAR(100),"
        + " piano      INT,"
        + " capienza   INT NOT NULL DEFAULT 1 CHECK (capienza > 0)"
        + ")"; 
    /**
     * Inizializza con la connessione verso il database e crea la tabella delle aule se non esiste.
     * 
     * @param conn Connessione sql verso il database
     * @pre {@code conn != null} e la connessione è aperta
     * @post La tabella {@code Aula} esiste e le chiavi esterne sono attive sulla connessione
     * @throws SQLException se la creazione della tabella fallisce; la connessione viene chiusa prima di propagare l'eccezione
     */
    AulaArchivio(Connection conn) throws SQLException {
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
     * Inserisce nella tabella {@code Aula} una nuova aula passata come parametro.
     * 
     * @param aula L'aula da inserire
     * @pre {@code aula != null}
     * @post Se il risultato non è {@code null} l'aula è presente nella tabella; altrimenti la tabella è invariata
     * @return L'aula inserita, {@code null} se esiste già un'aula con lo stesso codice (vedi @ref sovrapposizioneaula) o se l'inserimento fallisce
     * @throws ErroreEccezione Se non è possibile accedere al database o la query è malformata
     * @see sovrapposizioneaula
     */
    @Override
    public Aula insert(Aula aula) throws ErroreEccezione {
        Aula result = null;
        try (PreparedStatement st = this.conn.prepareStatement("INSERT INTO Aula (codiceAula, nome, edificio, piano, capienza) VALUES (?,?,?,?,?) RETURNING codiceAula, nome, edificio, piano, capienza")){
            st.setString(1, aula.getCodice());
            st.setString(2, aula.getNome());
            st.setString(3, aula.getEdificio());
            st.setInt   (4, aula.getPiano());
            st.setInt   (5, aula.getCapienza());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result=new Aula(
                        rs.getString("codiceAula"),
                        rs.getString("nome"),
                        rs.getString("edificio"),
                        rs.getInt("piano"),
                        rs.getInt("capienza")
                    );
                }
            }
        } catch (SQLException e) {
            if (e instanceof SQLiteException) {
                switch (((SQLiteException) e).getResultCode()) {
                    case SQLITE_CONSTRAINT_PRIMARYKEY:
                    case SQLITE_CONSTRAINT_UNIQUE:
                        throw new ErroreEccezione("Il codice "+aula.getCodice()+" è già presente nell'archivio");
                    case SQLITE_CONSTRAINT_CHECK:
                        throw new ErroreEccezione(String.format("Capienza deve essere maggiore di 0). Capienza = %d", aula.getCapienza()));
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
     * Modifica un'aula presente nella tabella {@code Aula} identificandola con il {@link Aula#getCodice()} del parametro
     * e modificando i campi che differiscono.
     * 
     * @param aula_modificata Aula con i valori da modificare
     * @pre {@code aula_modificata != null}
     * @post Se il risultato non è {@code null} la tabella contiene l'aula con i valori di {@code aula_modificata}; altrimenti la tabella è invariata
     * @return L'aula modificata, {@code null} se non esiste un'aula con lo stesso {@link Aula#getCodice()} o se la modifica fallisce
     * @throws ErroreEccezione Al verificarsi di un errore nella composizione della query
     */
    @Override 
    public Aula edit(Aula aula_modificata) throws ErroreEccezione {
        Aula result = null;
        try (PreparedStatement st = this.conn.prepareStatement("UPDATE Aula SET nome = ?, edificio = ?, piano = ?, capienza = ? WHERE codiceAula = ? RETURNING codiceAula, nome, edificio, piano, capienza")){
            st.setString(1, aula_modificata.getNome());
            st.setString(2, aula_modificata.getEdificio());
            st.setInt   (3, aula_modificata.getPiano());
            st.setInt   (4, aula_modificata.getCapienza());
            st.setString(5, aula_modificata.getCodice());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result=new Aula(
                        rs.getString("codiceAula"),
                        rs.getString("nome"),
                        rs.getString("edificio"),
                        rs.getInt("piano"),
                        rs.getInt("capienza")
                    );
                } else {
                    throw new ErroreEccezione("Aula non trovata. Codice: "+aula_modificata.getCodice());
                }
            }
        } catch (SQLException e) {
            if (e instanceof SQLiteException) {
                switch (((SQLiteException) e).getResultCode()) {
                    case SQLITE_CONSTRAINT_CHECK:
                        throw new ErroreEccezione(String.format("Capienza deve essere maggiore di 0). Capienza = %d", aula_modificata.getCapienza()));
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
     * Rimuovere
     ********************************************************************************************************************/

    /**
     * Rimuove un'aula presente nella tabella {@code Aula} identificandola con il {@link Aula#getCodice()} del parametro.
     * Le prenotazioni associate all'aula vengono eliminate a cascata.
     * 
     * @param aula_da_rimuovere Aula da rimuovere
     * @pre {@code aula_da_rimuovere != null}
     * @post Se il risultato non è {@code null} l'aula e le sue prenotazioni non sono più presenti nel database; altrimenti il database è invariato
     * @return L'aula rimossa, {@code aula_da_rimuovere} se era già stata rimossa, {@code null} se la rimozione fallisce
     * @throws ErroreEccezione Se si verifica un errore nella query o nella sua esecuzione
     */
    @Override
    public Aula remove(Aula aula_da_rimuovere) throws ErroreEccezione {
        Aula result = null;
        try (PreparedStatement st = this.conn.prepareStatement("DELETE FROM Aula WHERE codiceAula = ? RETURNING codiceAula, nome, edificio, piano, capienza")){
            st.setString(1, aula_da_rimuovere.getCodice());
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    result=new Aula(
                        rs.getString("codiceAula"),
                        rs.getString("nome"),
                        rs.getString("edificio"),
                        rs.getInt("piano"),
                        rs.getInt("capienza")
                    );
                } else {
                    result = aula_da_rimuovere;
                }
            }
        } catch (SQLException e) {
            throw new ErroreEccezione("Non è possibile rimuove l'aula");
        }
        return result;
    }

    /********************************************************************************************************************
     * Lista tutti
     ********************************************************************************************************************/
    /**
     * Ottiene la lista di tutte le aule presenti nella tabella {@code Aula}.
     * 
     * @post La tabella non è modificata
     * @return Una copia delle aule presenti nella tabella, vuota se non ce ne sono
     * @throws ErroreEccezione Se non è possibile ottenere la lista delle aule
     */
    @Override 
    public Iterable<Aula> getAll() throws ErroreEccezione {
        ArrayList<Aula> result = new ArrayList<Aula>(); // TODO - Valutare la giusta collezione da usare 
        try (Statement st = this.conn.createStatement(); ResultSet rs = st.executeQuery("SELECT codiceAula, nome, edificio, piano, capienza FROM Aula")) {
            while (rs.next()) {
                Aula a = new Aula(rs.getString("codiceAula"), rs.getString("nome"), rs.getString("edificio"), rs.getInt("piano"), rs.getInt("capienza"));
                result.add(a);
            }
        } catch (Exception e) {
            throw new ErroreEccezione("Non è possibile ottenere la lista delle aule");
        }
        return result;
    }
}