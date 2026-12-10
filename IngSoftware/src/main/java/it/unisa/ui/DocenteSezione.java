package it.unisa.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.dialogs.DialogConfermaEliminazione;
import it.unisa.ui.dialogs.DialogDocente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;

public class DocenteSezione extends Pane {

    @FXML private TextField txtCognomeDocente;
    @FXML private TextField txtNomeDocente;
    @FXML private TextField txtEmailDocente;

    @FXML private Button btnCercaDocenti;
    @FXML private Button btnTuttiDocenti;
    @FXML private Button btnNuovoDocente;

    @FXML private TableView<Docente> tabellaDocenti;

    @FXML private TableColumn<Docente, String> colCognomeDocente;
    @FXML private TableColumn<Docente, String> colNomeDocente;
    @FXML private TableColumn<Docente, String> colEmailDocente;
    @FXML private TableColumn<Docente, Void> colAzioniDocente;

    // Lista dinamica collegata alla tabella
    private ObservableList<Docente> listaDocenti = FXCollections.observableArrayList();

    public DocenteSezione() {
        this.getChildren().add(UiUtility.load(this, "DocenteSezione.fxml"));
        this.getStylesheets().add(getClass().getResource("/css/base.css").toExternalForm());
    }

    @FXML
    private void initialize() {
        colCognomeDocente.setCellValueFactory(new PropertyValueFactory<>("cognome"));
        colNomeDocente.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEmailDocente.setCellValueFactory(new PropertyValueFactory<>("email"));

        tabellaDocenti.setItems(listaDocenti);
        caricaDocenti();

        btnCercaDocenti.setOnAction(e -> cercaDocenti());
        btnTuttiDocenti.setOnAction(e -> azzeraRicerca());
        btnNuovoDocente.setOnAction(e -> nuovoDocente());
        UiUtility.azioni(colAzioniDocente, this::modificaDocente, this::eliminaDocente);
    }

    private void caricaDocenti() {
        listaDocenti.clear();
        if (Archivio.gestioneArchivio != null) {
            Iterable<Docente> docenti = Archivio.gestioneArchivio.getDocente();
            if (docenti != null) {
                for (Docente d : docenti) {
                    listaDocenti.add(d);
                }
            }
        }
    }

    private void cercaDocenti() {
        String cognome = txtCognomeDocente.getText().trim().toLowerCase();
        String nome = txtNomeDocente.getText().trim().toLowerCase();
        String email = txtEmailDocente.getText().trim().toLowerCase();

        listaDocenti.clear();
        if (Archivio.gestioneArchivio != null) {
            Iterable<Docente> docenti = Archivio.gestioneArchivio.getDocente();
            if (docenti != null) {
                for (Docente d : docenti) {
                    boolean okCognome = cognome.isEmpty() || d.getCognome().toLowerCase().contains(cognome);
                    boolean okNome = nome.isEmpty() || d.getNome().toLowerCase().contains(nome);
                    boolean okEmail = email.isEmpty() || d.getEmail().toLowerCase().contains(email);

                    if (okCognome && okNome && okEmail) {
                        listaDocenti.add(d);
                    }
                }
            }
        }

        if (listaDocenti.isEmpty()) {
            mostraMessaggio(Alert.AlertType.INFORMATION, "Ricerca docenti", "Nessun docente trovato.");
        }
    }

    private void azzeraRicerca() {
        txtCognomeDocente.clear();
        txtNomeDocente.clear();
        txtEmailDocente.clear();
        caricaDocenti();
    }

    private void nuovoDocente() {
        DialogDocente dialog = new DialogDocente();
        UiUtility.mostraDialog(this, dialog, (Docente nuovo) -> {
            if (nuovo != null) {
                try {
                    if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.insertDocente(nuovo)) {
                        caricaDocenti();
                    } else {
                        mostraMessaggio(Alert.AlertType.ERROR, "Errore inserimento", "Email docente già esistente o dati non validi.");
                    }
                } catch (ErroreEccezione ex) {
                    mostraMessaggio(Alert.AlertType.ERROR, "Errore inserimento", ex.getMessage());
                }
            }
        });
    }

    private void modificaDocente(Docente docente) {
        DialogDocente dialog = new DialogDocente(docente);
        UiUtility.mostraDialog(this, dialog, (Docente docenteModificato) -> {
            if (docenteModificato != null) {
                try {
                    if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.editDocente(docenteModificato)) {
                        caricaDocenti();
                    } else {
                        mostraMessaggio(Alert.AlertType.ERROR, "Errore modifica", "Impossibile aggiornare il docente.");
                    }
                } catch (ErroreEccezione ex) {
                    mostraMessaggio(Alert.AlertType.ERROR, "Errore modifica", ex.getMessage());
                }
            }
        });
    }

    private void eliminaDocente(Docente docente) {
        // 1. Prima conferma semplice
        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);
        conferma.setContentText("Vuoi davvero eliminare il docente " + docente.getNome() + " " + docente.getCognome() + "?");

        Optional<ButtonType> scelta = conferma.showAndWait();
        if (!scelta.isPresent() || scelta.get() != ButtonType.OK) {
            return;
        }

        // 2. Controlla se ci sono prenotazioni collegate a questo docente
        List<Prenotazione> prenotazioniAssociate = new ArrayList<>();
        if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.getPrenotazione() != null) {
            for (Prenotazione p : Archivio.gestioneArchivio.getPrenotazione()) {
                if (p.getDocenteEmail().equals(docente.getEmail())) {
                    prenotazioniAssociate.add(p);
                }
            }
        }

        // 3. Se ci sono prenotazioni collegate, mostra il dialog dedicato
        if (!prenotazioniAssociate.isEmpty()) {
            DialogConfermaEliminazione dialogConferma = new DialogConfermaEliminazione(prenotazioniAssociate);
            Optional<Boolean> confermaSerie = dialogConferma.showAndWait();
            if (!confermaSerie.isPresent() || !confermaSerie.get()) {
                return;
            }
        }

        // 4. Elimina il docente dall'archivio (e a cascata le prenotazioni) e aggiorna la tabella
        if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.removeDocente(docente)) {
            caricaDocenti();
        } else {
            mostraMessaggio(Alert.AlertType.ERROR, "Errore eliminazione", "Impossibile eliminare il docente.");
        }
    }

    private void mostraMessaggio(Alert.AlertType tipo, String titolo, String testo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(testo);
        alert.showAndWait();
    }
}