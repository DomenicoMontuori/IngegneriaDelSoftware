package it.unisa.ui;

import java.util.ArrayList;
import java.util.List;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Prenotazione;
import it.unisa.ui.dialogs.DialogAula;
import it.unisa.ui.dialogs.DialogConfermaEliminazione;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class AulaSezione extends Pane {

    @FXML private TextField txtCodiceAula;
    @FXML private TextField txtNomeAula;
    @FXML private TextField txtCapienzaMinima;
    @FXML private TextField txtEdificio;
    @FXML private TextField txtPiano;

    @FXML private Button btnCercaAule;
    @FXML private Button btnTutteAule;
    @FXML private Button btnNuovaAula;

    @FXML private TableView<Aula> tabellaAule;

    @FXML private TableColumn<Aula, String> colCodiceAula;
    @FXML private TableColumn<Aula, String> colNomeAula;
    @FXML private TableColumn<Aula, String> colEdificioAula;
    @FXML private TableColumn<Aula, String> colPianoAula;
    @FXML private TableColumn<Aula, String> colCapienzaAula;
    @FXML private TableColumn<Aula, Void> colAzioniAula;

    private final ObservableList<Aula> listaAule = FXCollections.observableArrayList();

    public AulaSezione() {
        getChildren().setAll(UiUtility.load(this, "AulaSezione.fxml"));
        getStylesheets().add(getClass().getResource("/css/base.css").toExternalForm());
    }

    @FXML
    private void initialize() {
        UiUtility.colonna(colCodiceAula, Aula::getCodice);
        UiUtility.colonna(colNomeAula, Aula::getNome);
        UiUtility.colonna(colEdificioAula, Aula::getEdificio);
        UiUtility.colonna(colPianoAula, a -> String.valueOf(a.getPiano()));
        UiUtility.colonna(colCapienzaAula, a -> String.valueOf(a.getCapienza()));

        tabellaAule.setItems(listaAule);
        caricaAule();

        btnCercaAule.setOnAction(e -> cercaAule());
        btnTutteAule.setOnAction(e -> azzeraRicerca());
        btnNuovaAula.setOnAction(e -> nuovaAula());
        UiUtility.azioni(colAzioniAula, this::modificaAula, this::eliminaAula);
    }

    private void caricaAule() {
        listaAule.clear();
        if (Archivio.gestioneArchivio != null) {
            Iterable<Aula> aule = Archivio.gestioneArchivio.getAule();
            if (aule != null) {
                for (Aula a : aule) {
                    listaAule.add(a);
                }
            }
        }
    }

    private void cercaAule() {
        String codice = txtCodiceAula.getText().trim().toLowerCase();
        String nome = txtNomeAula.getText().trim().toLowerCase();
        String edificio = txtEdificio.getText().trim().toLowerCase();
        String capienzaStr = txtCapienzaMinima.getText().trim();
        String pianoStr = txtPiano.getText().trim();

        Integer capienzaMin = null;
        Integer piano = null;

        try {
            if (!capienzaStr.isEmpty()) {
                capienzaMin = Integer.parseInt(capienzaStr);
                if (capienzaMin < 0) {
                    mostraMessaggio(Alert.AlertType.ERROR, "Criterio non valido", "La capienza minima deve essere un numero positivo.");
                    return;
                }
            }
            if (!pianoStr.isEmpty()) {
                piano = Integer.parseInt(pianoStr);
            }
        } catch (NumberFormatException ex) {
            mostraMessaggio(Alert.AlertType.ERROR, "Criterio non valido", "Capienza e piano devono essere numeri interi.");
            return;
        }

        listaAule.clear();
        if (Archivio.gestioneArchivio != null) {
            Iterable<Aula> aule = Archivio.gestioneArchivio.getAule();
            if (aule != null) {
                for (Aula a : aule) {
                    boolean okCodice = codice.isEmpty() || a.getCodice().toLowerCase().contains(codice);
                    boolean okNome = nome.isEmpty() || a.getNome().toLowerCase().contains(nome);
                    boolean okEdificio = edificio.isEmpty() || a.getEdificio().toLowerCase().contains(edificio);
                    boolean okCapienza = (capienzaMin == null) || (a.getCapienza() >= capienzaMin);
                    boolean okPiano = (piano == null) || (a.getPiano() == piano);

                    if (okCodice && okNome && okEdificio && okCapienza && okPiano) {
                        listaAule.add(a);
                    }
                }
            }
        }

        if (listaAule.isEmpty()) {
            mostraMessaggio(Alert.AlertType.INFORMATION, "Ricerca aule", "Nessuna aula trovata.");
        }
    }

    private void azzeraRicerca() {
        txtCodiceAula.clear();
        txtNomeAula.clear();
        txtCapienzaMinima.clear();
        txtEdificio.clear();
        txtPiano.clear();
        caricaAule();
    }

    private void nuovaAula() {
        UiUtility.<Aula>mostraDialog(this, new DialogAula(), nuova -> {
            if (nuova != null) {
                try {
                    if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.insertAula(nuova) != null) {
                        caricaAule();
                    } else {
                        mostraMessaggio(Alert.AlertType.ERROR, "Errore inserimento", "Codice aula già esistente o dati non validi.");
                    }
                } catch (ErroreEccezione ex) {
                    mostraMessaggio(Alert.AlertType.ERROR, "Errore inserimento", ex.getMessage());
                }
            }
        });
    }

    private void modificaAula(Aula aula) {
        UiUtility.<Aula>mostraDialog(this, new DialogAula(aula), aulaModificata -> {
            if (aulaModificata != null) {
                try {
                    if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.editAula(aulaModificata) != null) {
                        caricaAule();
                    } else {
                        mostraMessaggio(Alert.AlertType.ERROR, "Errore modifica", "Impossibile aggiornare l'aula.");
                    }
                } catch (ErroreEccezione ex) {
                    mostraMessaggio(Alert.AlertType.ERROR, "Errore modifica", ex.getMessage());
                }
            }
        });
    }

    private void eliminaAula(Aula aula) {
        if (Archivio.gestioneArchivio == null) return;

        List<Prenotazione> prenotazioniAssociate = new ArrayList<>();
        Iterable<Prenotazione> tutte = Archivio.gestioneArchivio.getPrenotazioni();
        if (tutte != null) {
            for (Prenotazione p : tutte) {
                if (aula.getCodice().equals(p.getAulaCodice())) {
                    prenotazioniAssociate.add(p);
                }
            }
        }

        UiUtility.<Boolean>mostraDialog(this, new DialogConfermaEliminazione(aula, prenotazioniAssociate), confermato -> {
            if (Boolean.TRUE.equals(confermato)) {
                if (Archivio.gestioneArchivio.removeAula(aula) != null) {
                    caricaAule();
                } else {
                    mostraMessaggio(Alert.AlertType.ERROR, "Errore eliminazione", "Impossibile eliminare l'aula.");
                }
            }
        });
    }

    private void mostraMessaggio(Alert.AlertType tipo, String titolo, String testo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(testo);
        alert.showAndWait();
    }
}