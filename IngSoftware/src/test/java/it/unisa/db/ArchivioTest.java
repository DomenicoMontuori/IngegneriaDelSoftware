package it.unisa.db;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.abort;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.utility.TestUtility;

public class ArchivioTest {
    private Archivio a;
    ArrayList<Aula> aule = new ArrayList<>();
    ArrayList<Docente> docenti = new ArrayList<>();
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

        // INIT VALUES
        aule.add(new Aula("aul-011", "Aula A", "E2", 0, 200));
        aule.add(new Aula("aul-012", "Aula B", "E2", 0, 200));
        aule.add(new Aula("aul-013", "Aula C", "E2", 1, 2));
        aule.add(new Aula("aul-014", "Aula D", "E2", 1, 200));
        aule.add(new Aula("aul-015", "Aula E", "E1", 0, 20));  

        docenti.add(new Docente("a.b@gmail.com","a","b"));
        docenti.add(new Docente("d.m@gmail.com","Domenico","Montuori"));
        docenti.add(new Docente("c.d@gmail.com","c","d"));
        docenti.add(new Docente("e.f@gmail.com","e","f"));
        docenti.add(new Docente("g.h@gmail.com","g","h")); 



    }
    @Test
    void insertAula() {
        for (Aula a : aule) {
            Aula r = assertDoesNotThrow(()->this.a.insertAula(a));
            assertNotNull(r);            
        }
    }

    @Test
    void insertDocente() {
        for (Docente d : docenti) {
            Docente r = assertDoesNotThrow(()->this.a.insertDocente(d));
            assertNotNull(r);            
        }
    }

    void insertValues() {
        this.insertAula();
        this.insertDocente();
    }
    @Test
    void insertPrenotazione() {}

    @Test
    void insertSerie() {}

    
    @Test
    void editAula() {
        // PRE
        this.insertAula();
        // BODY
        Random r = new Random();
        int i = 0;
        for (Aula au : aule) {
            if (i%2 == 0) {
                int v = au.getCapienza()+r.nextInt(40);
                au.setCapienza(v);
                assertEquals(au.getCapienza(), v, "{"+au.getCodice()+"} setCapienza non ha correttamente impostato il valore: "+Integer.valueOf(v).toString());
                assertDoesNotThrow(()->{
                    this.a.editAula(au);
                });
            }
        }
    }
    @Test
    void editDocente() {
        // PRE
        this.insertValues();
        // BODY
        Random r = new Random();
        int i = 0;
        String randomchar = "abcdef";
        for (Docente d : docenti) {
            if (i%2 == 0) {
                String v = d.getNome()+randomchar.charAt(r.nextInt(6));
                d.setNome(v);
                assertEquals(d.getNome(), v, "{"+d.getNome()+"} setCapienza non ha correttamente impostato il valore: "+v);
                assertDoesNotThrow(()->{
                    try {
                        this.a.editDocente(d);
                    } catch (Exception e) {e.printStackTrace();throw e;}
                });
            }
        }
    }
    @Test
    void removeAula() {
        // PRE
        this.insertValues();
        // BODY
        Aula a_to_remove = aule.remove(0);
        Aula a = assertDoesNotThrow(()->this.a.removeAula(a_to_remove));
        assertEquals(a_to_remove.getCodice(), a.getCodice());
    }
    @Test
    void removeDocente() {
        // PRE
        this.insertValues();
        // BODY
        Docente d_to_remove = docenti.remove(0);
        Docente d = assertDoesNotThrow(()->this.a.removeDocente(d_to_remove));
        assertEquals(d_to_remove.getEmail(), d.getEmail());
    }

    @Test
    void getAule() {
        // PRE
        this.insertValues();
        // BODY
        ArrayList<Aula> read_aule = (ArrayList<Aula>) this.a.getAule();
        for (int b = 0; b < read_aule.size(); b++) {
            System.out.println(read_aule.get(b).toString());
            String startmsg = "{"+aule.get(b).getCodice()+"} - {"+read_aule.get(b).getCodice()+"}";
            assertEquals(aule.get(b).getCodice(),read_aule.get(b).getCodice(), startmsg + "codice non combiacia");
            assertEquals(aule.get(b).getNome(),read_aule.get(b).getNome(), startmsg + "nome non combiacia");
            assertEquals(aule.get(b).getEdificio(),read_aule.get(b).getEdificio(), startmsg + "edificio non combiacia");
            assertEquals(aule.get(b).getPiano(),read_aule.get(b).getPiano(), startmsg + "piano non combiacia");
            assertEquals(aule.get(b).getCapienza(),read_aule.get(b).getCapienza(), startmsg + "capienza non combiacia");
        }
    }
    
    @Test
    void getDocenti() {
        // PRE
        this.insertValues();
        // BODY
        ArrayList<Docente> read_doc = (ArrayList<Docente>) this.a.getDocenti();
        for (int b = 0; b < read_doc.size(); b++) {
            String startmsg = "{"+docenti.get(b).getEmail()+"} - {"+read_doc.get(b).getEmail()+"}";
            assertEquals(docenti.get(b).getEmail(),read_doc.get(b).getEmail(), startmsg + "email non combiacia");
            assertEquals(docenti.get(b).getNome(),read_doc.get(b).getNome(), startmsg + "nome non combiacia");
            assertEquals(docenti.get(b).getCognome(),read_doc.get(b).getCognome(), startmsg + "nome non combiacia");
        }
    }
}
