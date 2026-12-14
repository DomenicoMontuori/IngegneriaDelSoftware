package it.unisa.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.api.FxRobot;
import org.testfx.util.WaitForAsyncUtils;

import it.unisa.Main;
import it.unisa.db.Archivio;
import it.unisa.exception.ConflictsEccezione;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

@EnabledIfSystemProperty(named = "test.gui", matches = "true")
@org.junit.jupiter.api.extension.ExtendWith(ApplicationExtension.class)
class InterfacciaTest {
    private static Archivio archivioPrecedente;
    private static Archivio archivioTest;

    private Stage stage;

    @BeforeAll
    static void preparaArchivio() throws SQLException {
        archivioPrecedente = Archivio.gestioneArchivio;
        // Archivio non espone una connessione in memoria: si usa un file
        // separato dall'archivio dell'applicazione.
        archivioTest = new Archivio("testfx-gui.db");
    }

    @Start
    void avviaApp(Stage stage) throws Exception {
        this.stage = stage;
        pulisciArchivioTest();
        Archivio.gestioneArchivio = archivioTest;
        new Main().start(stage);
    }

    @AfterEach
    void ripristinaArchivio() {
        Archivio.gestioneArchivio = archivioPrecedente;
    }

    @Test
    void navigazioneApp(FxRobot robot) {
        selezionaSezione(robot, "#btnAule", "Aule");
        selezionaSezione(robot, "#btnDocenti", "Docenti");
        selezionaSezione(robot, "#btnPrenotazioni", "Prenotazioni");
        selezionaSezione(robot, "#btnHome", "Home");

        robot.clickOn("#comboTema");
        robot.clickOn("Scuro");
        WaitForAsyncUtils.waitForFxEvents();
        assertTrue(stage.getScene().getStylesheets().stream()
                .anyMatch(stylesheet -> stylesheet.endsWith("/scuro.css")));
    }

    @Test
    void creaAula(FxRobot robot) throws Exception {
        robot.clickOn("#btnAule");
        robot.clickOn("#btnNuovaAula");

        scrivi(robot, "#campoCodice", "GUI-A1");
        scrivi(robot, "#campoNome", "Aula di prova");
        scrivi(robot, "#campoEdificio", "Edificio E1");
        scrivi(robot, "#campoPiano", "-1");
        scrivi(robot, "#campoCapienza", "24");
        robot.clickOn("#btnSalva");

        TableView<?> tabella = robot.lookup("#tabellaAule").queryAs(TableView.class);
        assertEquals(1, tabella.getItems().size());
        Aula salvata = (Aula) tabella.getItems().get(0);
        assertEquals("GUI-A1", salvata.getCodice());
        assertEquals(-1, salvata.getPiano());
        assertEquals(24, salvata.getCapienza());
    }

    @Test
    void erroreCapienzaAula(FxRobot robot) throws Exception {
        robot.clickOn("#btnAule");
        robot.clickOn("#btnNuovaAula");

        scrivi(robot, "#campoCodice", "GUI-ZERO");
        scrivi(robot, "#campoNome", "Aula non valida");
        scrivi(robot, "#campoEdificio", "Edificio E1");
        scrivi(robot, "#campoPiano", "0");
        scrivi(robot, "#campoCapienza", "0");
        robot.clickOn("#btnSalva");

        Label messaggio = robot.lookup("#messaggioAula").queryAs(Label.class);
        assertTrue(messaggio.isVisible());
        assertTrue(messaggio.getText().contains("maggiore di 0"));
        robot.clickOn("#btnAnnulla");
        assertFalse(archivioTest.getAule().iterator().hasNext());
    }

    @Test
    void creaDocenteFiltraTabella(FxRobot robot) {
        robot.clickOn("#btnDocenti");
        robot.clickOn("#btnNuovoDocente");

        scrivi(robot, "#campoCognome", "Rossi");
        scrivi(robot, "#campoNome", "Ada");
        scrivi(robot, "#campoEmail", "ada.rossi@example.edu");
        robot.clickOn("#btnSalva");

        TableView<?> tabella = robot.lookup("#tabellaDocenti").queryAs(TableView.class);
        assertEquals(1, tabella.getItems().size());
        assertEquals("ada.rossi@example.edu",
                ((Docente) tabella.getItems().get(0)).getEmail());

        scrivi(robot, "#txtCognomeDocente", "Rossi");
        robot.clickOn("#btnCercaDocenti");
        assertEquals(1, tabella.getItems().size());
        assertEquals("Rossi", ((Docente) tabella.getItems().get(0)).getCognome());
    }

    @Test
    void salvaPrenotazione(FxRobot robot) throws Exception {
        preparaDatiPrenotazione();
        robot.clickOn("#btnPrenotazioni");
        robot.clickOn("#btnNuovaPrenotazione");
        compilaPrenotazione(robot, "Lezione", "Test GUI", 9, 10, 10);
        robot.clickOn("#btnSalva");

        TableView<?> tabella = robot.lookup("#tabellaPrenotazioni").queryAs(TableView.class);
        assertEquals(1, tabella.getItems().size());
        Prenotazione salvata = (Prenotazione) tabella.getItems().get(0);
        assertEquals("GUI-AULA", salvata.getAulaCodice());
        assertEquals("Lezione", salvata.getTipo());
        assertEquals("Test GUI", salvata.getDenominazione());
        assertEquals(LocalDateTime.of(2035, 4, 2, 9, 10), salvata.getInizio());
    }

    @Test
    void conflittoPrenotazione(FxRobot robot) throws Exception {
        preparaDatiPrenotazione();
        archivioTest.insertPrenotazione(new Prenotazione(
                "GUI-AULA",
                "docente.gui@example.edu",
                "Prenotazione già presente",
                "Lezione",
                LocalDateTime.of(2035, 4, 2, 9, 0),
                LocalDateTime.of(2035, 4, 2, 10, 0)));

        robot.clickOn("#btnPrenotazioni");
        robot.clickOn("#btnNuovaPrenotazione");
        compilaPrenotazione(robot, "Esame", "Conflitto GUI", 9, 30, 10);
        robot.clickOn("#btnSalva");

        assertEquals("Conflitto di orario", titoloDialog());
        assertEquals(1, numeroPrenotazioni());
        robot.clickOn("OK");
        assertFalse(robot.lookup(".modal-overlay").tryQuery().isPresent());
    }

    private void selezionaSezione(FxRobot robot, String pulsante, String titolo) {
        robot.clickOn(pulsante);
        assertEquals(titolo, robot.lookup(".page-title").queryAs(Label.class).getText());
    }

    private void scrivi(FxRobot robot, String selettore, String valore) {
        robot.clickOn(selettore).write(valore);
    }

    private void preparaDatiPrenotazione() throws ErroreEccezione {
        archivioTest.insertAula(new Aula("GUI-AULA", "Aula GUI", "E1", 1, 30));
        archivioTest.insertDocente(new Docente(
                "docente.gui@example.edu", "Docente", "Prova"));
    }

    private static void pulisciArchivioTest() throws ErroreEccezione {
        List<Prenotazione> prenotazioni = new ArrayList<Prenotazione>();
        for (Prenotazione prenotazione : archivioTest.getPrenotazioni()) {
            prenotazioni.add(prenotazione);
        }
        for (Prenotazione prenotazione : prenotazioni) {
            archivioTest.removePrenotazione(prenotazione);
        }

        List<Aula> aule = new ArrayList<Aula>();
        for (Aula aula : archivioTest.getAule()) {
            aule.add(aula);
        }
        for (Aula aula : aule) {
            archivioTest.removeAula(aula);
        }

        List<Docente> docenti = new ArrayList<Docente>();
        for (Docente docente : archivioTest.getDocenti()) {
            docenti.add(docente);
        }
        for (Docente docente : docenti) {
            archivioTest.removeDocente(docente);
        }
    }

    private void compilaPrenotazione(FxRobot robot, String tipo, String denominazione, int oraInizio, int minutiInizio, int oraFine) {
        DatePicker dataInizio = robot.lookup("#dataInizio").queryAs(DatePicker.class);
        DatePicker dataFine = robot.lookup("#dataFine").queryAs(DatePicker.class);
        TextField inizioOra = robot.lookup("#oreInizio").queryAs(TextField.class);
        TextField inizioMinuti = robot.lookup("#minutiInizio").queryAs(TextField.class);
        TextField fineOra = robot.lookup("#oreFine").queryAs(TextField.class);
        TextField fineMinuti = robot.lookup("#minutiFine").queryAs(TextField.class);
        ComboBox<?> aula = robot.lookup("#sceltaAula").queryAs(ComboBox.class);
        ComboBox<?> docente = robot.lookup("#sceltaDocente").queryAs(ComboBox.class);

        robot.interact(() -> {
            dataInizio.setValue(LocalDate.of(2035, 4, 2));
            dataFine.setValue(LocalDate.of(2035, 4, 2));
            inizioOra.setText(String.format("%02d", oraInizio));
            inizioMinuti.setText(String.format("%02d", minutiInizio));
            fineOra.setText(String.format("%02d", oraFine));
            fineMinuti.setText("00");
            aula.getSelectionModel().select(0);
            docente.getSelectionModel().select(0);
        });
        scrivi(robot, "#tipoAttivita", tipo);
        scrivi(robot, "#denominazione", denominazione);
    }

    private int numeroPrenotazioni() throws ErroreEccezione {
        List<Prenotazione> prenotazioni = new ArrayList<Prenotazione>();
        for (Prenotazione p : archivioTest.getPrenotazioni()) {
            prenotazioni.add(p);
        }
        return prenotazioni.size();
    }

    private String titoloDialog() {
        StackPane root = (StackPane) stage.getScene().getRoot();
        Node overlay = root.getChildren().get(root.getChildren().size() - 1);
        return ((Label) overlay.lookup(".dialog-title")).getText();
    }
}