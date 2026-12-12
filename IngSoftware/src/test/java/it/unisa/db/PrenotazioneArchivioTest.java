package it.unisa.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.abort;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Prenotazione;
import it.unisa.utility.TestUtility;

public class PrenotazioneArchivioTest{
    private Archivio a;
    private Prenotazione prenotazioneFittizia = new Prenotazione(1,"A1","prof1@unisa.it","Analisi II","lezione",LocalDateTime.of(2021, 1, 31, 9, 0),LocalDateTime.of(2021, 1, 31, 10, 0),null,null); 
    //private Prenotazione prenotazioneFissa = new Prenotazione(2,"A1","prof2@unisa.it","Chimica I","lezione",LocalDateTime.of(2021, 4, 31, 14, 0),LocalDateTime.of(2021, 4, 31, 19, 0),null,null); 

    @BeforeEach
    void init() {
        // clear all
        TestUtility.printSection("Clear all");
        String db = "test.db";
        StringBuilder url = new StringBuilder("jdbc:sqlite:");
        try {
            Path location = Paths.get(
                Archivio.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
            url.append((Files.isRegularFile(location) ? location.getParent() : location).resolve(db));
        } catch (URISyntaxException e) {
            url.append(db);
        }
        Connection conn;
        try {
            conn = DriverManager.getConnection(url.toString());
            try {
                try (Statement st = conn.createStatement()) {
                    st.execute("DELETE FROM Aula");
                    st.execute("DELETE FROM Docente");
                    st.execute("DELETE FROM Prenotazione");
                    st.execute("INSERT INTO Aula (codiceAula, nome, edificio, piano, capienza) VALUES ('A1','Aula Infografica','E1',1,144);");
                    st.execute("INSERT INTO Aula (codiceAula, nome, edificio, piano, capienza) VALUES ('A2','Aula Delle Lauree','E1',1,500);");
                    st.execute("INSERT INTO Docente(email,nome,cognome) VALUES ( 'prof1@unisa.it', 'Victor Von', 'Doom');");
                    st.execute("INSERT INTO Docente(email,nome,cognome) VALUES ( 'prof2@unisa.it', 'Bruce', 'Wayne');");
                    st.execute("INSERT INTO Prenotazione (codiceAulaPrenotata,emailDocenteResponsabile,tipoAttivita,denominazioneAttivita,dataEOraInizio,dataEOraFine,idRicorrenza,dataFineSerie) VALUES ('A1','prof2@unisa.it','Chimica I','lezione','2021-03-31 14:00','2021-03-31 19:00',null,null); ");
                    //st.execute("INSERT INTO Prenotazione (codiceAulaPrenotata, emailDocenteResponsabile, tipoAttivita, denominazioneAttivita, dataEOraInizio, dataEOraFine, idRicorrenza, dataFineSerie) VALUES ('A1', 'fra@unisa.it', 'lezione', 'Analisi II', '2026-12-15 09:00', '2026-12-15 11:00', NULL, NULL)");
                }
            } finally {
                conn.close();
            }
        } catch (SQLException e) {
            TestUtility.printWarning("Database reset fail");
        }

        // OPEN
        TestUtility.printSection("Init database");
        try {
            a = new Archivio(db);
        } catch (SQLException e) {
            abort(e.getMessage());
        }
    }     
    
    /// test insert
    
    @Test
    void testInsertValido() throws ErroreEccezione{
        Prenotazione result = a.insertPrenotazione(prenotazioneFittizia);
        assertNotNull(result);
        assertEquals("A1", result.getAulaCodice());
        assertEquals("prof1@unisa.it", result.getDocenteEmail());
        assertEquals("Analisi II", result.getDenominazione());
        assertEquals("lezione", result.getTipo());
        assertTrue(result.getIdPrenotazione() > 0);
    }

    @Test
    void testInsertConDateNonValide() throws ErroreEccezione{

        prenotazioneFittizia.setInizio(LocalDateTime.of(2020,10,10,10,10));
        prenotazioneFittizia.setFine(LocalDateTime.of(1999,10,10,10,10));

        assertThrows(ErroreEccezione.class, ()->a.insertPrenotazione(prenotazioneFittizia));
        
    }
    @Test
    void testInsertAulaInesistente() throws ErroreEccezione{

        prenotazioneFittizia.setAulaCodice("AulaInesistente23");
    
        assertThrows(ErroreEccezione.class, ()->a.insertPrenotazione(prenotazioneFittizia));

    }
    
    @Test
    void testInsertDocenteInesistente() throws ErroreEccezione{

        prenotazioneFittizia.setDocenteEmail("robotPulizie@gmail.com");
    
        assertThrows(ErroreEccezione.class, ()->a.insertPrenotazione(prenotazioneFittizia));
    }

    @Test 
    void testInsertDocenteImpegnato() throws ErroreEccezione{

        Prenotazione prenotazioneConDocenteImpegnato = new Prenotazione(3,"A2","prof2@unisa.it","Chimica I","lezione",LocalDateTime.of(2022, 3, 31, 14, 0),LocalDateTime.of(2021, 3, 31, 19, 0),null,null); 

        assertThrows(ErroreEccezione.class, ()->a.insertPrenotazione(prenotazioneConDocenteImpegnato));
    }

    void testInsertAulaImpegnata() throws ErroreEccezione{

        Prenotazione prenotazioneConAulaImpegnata = new Prenotazione(4,"A2","prof1@unisa.it","Chimica I","lezione",LocalDateTime.of(2022, 3, 31, 14, 0),LocalDateTime.of(2021, 3, 31, 19, 0),null,null); 

        assertThrows(ErroreEccezione.class, ()->a.insertPrenotazione(prenotazioneConAulaImpegnata));

    }

    /*
    //
    //
    // test per insertSerie
    //
    //
    */
    
    
    @Test
    void testInsertSerieValida() throws SQLException, ErroreEccezione {
        // QUi ha ragione a non ritornare, prenotazioneFittizia non è una serie
        Prenotazione pf = new Prenotazione(prenotazioneFittizia.getAulaCodice(), prenotazioneFittizia.getDocenteEmail(), prenotazioneFittizia.getDenominazione(), prenotazioneFittizia.getTipo(), prenotazioneFittizia.getInizio(), prenotazioneFittizia.getFine(), prenotazioneFittizia.getInizio().plusWeeks(5).toLocalDate());
        ArrayList<Prenotazione> result = (ArrayList<Prenotazione>) a.insertSerie(pf);

        assertNotNull(result);

        // ArrayList<Prenotazione> arrayListResult = new ArrayList<>();
        
        // for (Prenotazione p : result) {
        //     arrayListResult.add(p);
        // }

        assertFalse(result.isEmpty());

        int idRicorrenza = result.get(0).getIdPrenotazione();

        for (Prenotazione p : result) {
            assertEquals("A1", p.getAulaCodice());
            assertEquals("prof1@unisa.it", p.getDocenteEmail());
            assertEquals("Analisi II", p.getDenominazione());
            assertEquals("lezione", p.getTipo());
            assertTrue(p.getIdPrenotazione() > 0);
            assertEquals(idRicorrenza, p.getIdRicorrenza());
            assertEquals(
                pf.getFineRicorrenza(),
                p.getFineRicorrenza()
            );
        }
    }


    @Test
    void testInsertSerieConFineRicorrenzaNonValida() throws SQLException,ErroreEccezione{

        //simile al test di insert, d'altronde insertSerie utilizza insert
        prenotazioneFittizia.setFineRicorrenza(LocalDate.of(1492, 10, 12));
        assertThrows(ErroreEccezione.class, ()->{
            a.insertSerie(prenotazioneFittizia);
        }, "Fine ricorrenza invalida");

    }
    
    @Test
    void testInsertSerieAulaInesistente() throws SQLException,ErroreEccezione{
        Prenotazione pf = new Prenotazione(prenotazioneFittizia.getAulaCodice(), prenotazioneFittizia.getDocenteEmail(), prenotazioneFittizia.getDenominazione(), prenotazioneFittizia.getTipo(), prenotazioneFittizia.getInizio(), prenotazioneFittizia.getFine(), prenotazioneFittizia.getInizio().plusWeeks(5).toLocalDate());
        pf.setAulaCodice("Stazione Lunare");

        assertThrows(ErroreEccezione.class, ()->{
            a.insertSerie(pf);
        }, "Aula o docente non valido");
    }
    
    @Test
    void testInsertSerieDocenteInesistente() throws SQLException,ErroreEccezione{
        Prenotazione pf = new Prenotazione(prenotazioneFittizia.getAulaCodice(), prenotazioneFittizia.getDocenteEmail(), prenotazioneFittizia.getDenominazione(), prenotazioneFittizia.getTipo(), prenotazioneFittizia.getInizio(), prenotazioneFittizia.getFine(), prenotazioneFittizia.getInizio().plusWeeks(5).toLocalDate());
        pf.setDocenteEmail("prof08092026@gmail.com");

        assertThrows(ErroreEccezione.class, ()->{
            a.insertSerie(pf);
        }, "Aula o docente non valido");
    }

    @Test 
    void testInsertSerieDocenteImpegnato() throws SQLException,ErroreEccezione{

        Prenotazione prenotazioneConDocenteImpegnato = new Prenotazione(3,"A2","prof1@unisa.it","Chimica I","lezione",LocalDateTime.of(2021, 1, 31, 9, 0),LocalDateTime.of(2021, 1, 31, 10, 0),null,null); 
        Prenotazione p = a.insertPrenotazione(prenotazioneConDocenteImpegnato);
        
        // assertThrows(ConflictsEccezione.class, ()-> {
        // });
    }

    @Test
    void testInsertSerieAulaImpegnata() throws SQLException,ErroreEccezione{

        Prenotazione prenotazioneConAulaImpegnata = new Prenotazione(44,"A1","prof1@unisa.it","Chimica II","lezione",LocalDateTime.of(2021, 3, 24, 14, 0),LocalDateTime.of(2021, 3, 24, 19, 0),1,LocalDate.of(2021, 4, 14));

        assertThrows(ErroreEccezione.class, ()->a.insertSerie(prenotazioneConAulaImpegnata));
    }

    @Test
    void testRemovePrenotazioneValida() throws ErroreEccezione {
  
        Prenotazione prenotazioneDaRimuovere = new Prenotazione(4,"A1","prof2@unisa.it","Chimica III","lezione",LocalDateTime.of(2021, 3, 31, 14, 0),LocalDateTime.of(2021, 3, 31, 19, 0),null,null);

        Prenotazione result = a.removePrenotazione(prenotazioneDaRimuovere);

        assertNotNull(result);
        assertEquals(4, result.getIdPrenotazione());

    }

    @Test
    void testRemovePrenotazioneInesistente() throws ErroreEccezione {

        prenotazioneFittizia.setIdPrenotazione(10122026);

        assertNull(a.getPrenotazione(10122026));

        Prenotazione result = a.removePrenotazione(prenotazioneFittizia);

        assertNotNull(result);

        assertSame(prenotazioneFittizia, result);
    }

    @Test
    void testRemoveIdNegativo() throws ErroreEccezione {

        prenotazioneFittizia.setIdPrenotazione(-1);

        Prenotazione result = a.removePrenotazione(prenotazioneFittizia);

        assertNotNull(result);

        assertSame(prenotazioneFittizia, result);
    }


}