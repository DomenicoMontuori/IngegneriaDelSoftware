package it.unisa.db;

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
import org.junit.jupiter.api.Test;

import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.utility.TestUtility;

public class ArchivioTest {
    private Archivio a;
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
    }     

    @Test
    void gestioneArchivioAule() {
        // Crea nuove aule
        ArrayList<Aula> aule = new ArrayList<>();
            aule.add(new Aula("aul-011", "Aula A", "E2", 0, 200));
            aule.add(new Aula("aul-012", "Aula B", "E2", 0, 200));
            aule.add(new Aula("aul-013", "Aula C", "E2", 1, 2));
            aule.add(new Aula("aul-014", "Aula D", "E2", 1, 200));
            aule.add(new Aula("aul-015", "Aula E", "E1", 0, 20));
        
        // inserisci aule in archivio
        TestUtility.printSection("Insert");
        TestUtility.Formatter form = new TestUtility.Formatter(Integer.valueOf(aule.size()));
        for (Aula a : aule) {
            try {
                assertNotNull(this.a.insertAula(a));
                form.add(a.getCodice());
            } catch (ErroreEccezione e) {
                form.notAdd(a.getCodice(),e.getMessage());
            }
        }

        // edit 2 aule aumentando la loro capienza di un numero casuale
        TestUtility.printSection("Edit");
        Random r = new Random();
        int i = 0;
        for (Aula a : aule) {
            if (i%2 == 0) {
                int v = a.getCapienza()+r.nextInt(40);
                a.setCapienza(v);
                assertEquals(a.getCapienza(), v, "{"+a.getCodice()+"} setCapienza non ha correttamente impostato il valore: "+Integer.valueOf(v).toString());
                try {
                    this.a.editAula(a);
                } catch (ErroreEccezione e) {
                    TestUtility.printWarning(a.getCodice()+":"+e.getMessage());
                }
            }
        }

        // print all
        TestUtility.printSection("Print");
        form.reset(aule.size());
        ArrayList<Aula> read_aule = (ArrayList<Aula>) this.a.getAule();
        for (int b = 0; b < read_aule.size(); b++) {
            form.list(read_aule.get(b).getCodice(), read_aule.get(b).toString());
            String startmsg = "{"+aule.get(b).getCodice()+"} - {"+read_aule.get(b).getCodice()+"}";
            assertEquals(aule.get(b).getCodice(),read_aule.get(b).getCodice(), startmsg + "codice non combiacia");
            assertEquals(aule.get(b).getNome(),read_aule.get(b).getNome(), startmsg + "nome non combiacia");
            assertEquals(aule.get(b).getEdificio(),read_aule.get(b).getEdificio(), startmsg + "edificio non combiacia");
            assertEquals(aule.get(b).getPiano(),read_aule.get(b).getPiano(), startmsg + "piano non combiacia");
            assertEquals(aule.get(b).getCapienza(),read_aule.get(b).getCapienza(), startmsg + "capienza non combiacia");
        }

        // remove first and print
        TestUtility.printSection("Remove first");
        Aula a_to_remove = aule.remove(0);
        this.a.removeAula(a_to_remove);
        
        form.reset(aule.size());
        read_aule = (ArrayList<Aula>) this.a.getAule();
        for (int b = 0; b < read_aule.size(); b++) {
            form.list(read_aule.get(b).getCodice(), read_aule.get(b).toString());
            String startmsg = "{"+aule.get(b).getCodice()+"} - {"+read_aule.get(b).getCodice()+"}";
            assertEquals(aule.get(b).getCodice(),read_aule.get(b).getCodice(), startmsg + "codice non combiacia");
            assertEquals(aule.get(b).getNome(),read_aule.get(b).getNome(), startmsg + "nome non combiacia");
            assertEquals(aule.get(b).getEdificio(),read_aule.get(b).getEdificio(), startmsg + "edificio non combiacia");
            assertEquals(aule.get(b).getPiano(),read_aule.get(b).getPiano(), startmsg + "piano non combiacia");
            assertEquals(aule.get(b).getCapienza(),read_aule.get(b).getCapienza(), startmsg + "capienza non combiacia");
        }
    }
    @Test
    void gestioneArchivioDocente() {
        // Crea nuove aule
        ArrayList<Docente> docenti = new ArrayList<>();
            docenti.add(new Docente("a.b@gmail.com","a","b"));
            docenti.add(new Docente("d.m@gmail.com","Domenico","Montuori"));
            docenti.add(new Docente("c.d@gmail.com","c","d"));
            docenti.add(new Docente("e.f@gmail.com","e","f"));
            docenti.add(new Docente("g.h@gmail.com","g","h"));
        
        // inserisci aule in archivio
        TestUtility.printSection("Insert");
        TestUtility.Formatter form = new TestUtility.Formatter(Integer.valueOf(docenti.size()));
        for (Docente d : docenti) {
            try {
                assertNotNull(this.a.insertDocente(d));
                form.add(d.getEmail());
            } catch (ErroreEccezione e) {
                form.notAdd(d.getEmail(),e.getMessage());
            }
        }

        // edit 2 aule aumentando la loro capienza di un numero casuale
        TestUtility.printSection("Edit");
        Random r = new Random();
        int i = 0;
        String randomchar = "abcdef";
        for (Docente d : docenti) {
            if (i%2 == 0) {
                String v = d.getNome()+randomchar.charAt(r.nextInt(6));
                d.setNome(v);
                assertEquals(d.getNome(), v, "{"+d.getNome()+"} setCapienza non ha correttamente impostato il valore: "+v);
                try {
                    this.a.editDocente(d);
                } catch (ErroreEccezione e) {
                    TestUtility.printWarning(d.getEmail()+":"+e.getMessage());
                }
            }
        }

        // print all
        TestUtility.printSection("Print");
        form.reset(docenti.size());
        ArrayList<Docente> read_doc = (ArrayList<Docente>) this.a.getDocente();
        for (int b = 0; b < read_doc.size(); b++) {
            form.list(read_doc.get(b).getEmail(), read_doc.get(b).toString());
            String startmsg = "{"+docenti.get(b).getEmail()+"} - {"+read_doc.get(b).getEmail()+"}";
            assertEquals(docenti.get(b).getEmail(),read_doc.get(b).getEmail(), startmsg + "email non combiacia");
            assertEquals(docenti.get(b).getNome(),read_doc.get(b).getNome(), startmsg + "nome non combiacia");
            assertEquals(docenti.get(b).getCognome(),read_doc.get(b).getCognome(), startmsg + "nome non combiacia");
        }

        // remove first and print
        TestUtility.printSection("Remove first");
        Docente d_to_remove = docenti.remove(0);
        this.a.removeDocente(d_to_remove);
        
        form.reset(docenti.size());
        read_doc = (ArrayList<Docente>) this.a.getDocente();
        for (int b = 0; b < read_doc.size(); b++) {
            form.list(read_doc.get(b).getEmail(), read_doc.get(b).toString());
            String startmsg = "{"+docenti.get(b).getEmail()+"} - {"+read_doc.get(b).getEmail()+"}";
            assertEquals(docenti.get(b).getEmail(),read_doc.get(b).getEmail(), startmsg + "email non combiacia");
            assertEquals(docenti.get(b).getNome(),read_doc.get(b).getNome(), startmsg + "nome non combiacia");
            assertEquals(docenti.get(b).getCognome(),read_doc.get(b).getCognome(), startmsg + "nome non combiacia");
        }
    }

    
}
