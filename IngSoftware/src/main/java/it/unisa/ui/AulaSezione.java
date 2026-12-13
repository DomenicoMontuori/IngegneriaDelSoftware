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
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;

public class AulaSezione extends BorderPane {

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
        setCenter(UiUtility.load(this, "AulaSezione.fxml"));
    }

    @FXML
    private void initialize() {
        UiUtility.colonna(colCodiceAula, Aula::getCodice);
        UiUtility.colonna(colNomeAula, Aula::getNome);
        UiUtility.colonna(colEdificioAula, Aula::getEdificio);
        UiUtility.colonna(colPianoAula, a -> String.valueOf(a.getPiano()));
        UiUtility.colonna(colCapienzaAula, a -> String.valueOf(a.getCapienza()));
        UiUtility.azioni(colAzioniAula, this::modificaAula, this::eliminaAula);

        tabellaAule.setItems(listaAule);
        caricaAule();

        txtPiano.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("-?[0-9]*") ? change : null));
        txtCapienzaMinima.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("[0-9]*") ? change : null));

        btnCercaAule.setOnAction(e -> cercaAule());
        btnTutteAule.setOnAction(e -> azzeraRicerca());
        btnNuovaAula.setOnAction(e -> nuovaAula());
    }

    private void caricaAule() {
        listaAule.clear();
        if (Archivio.gestioneArchivio == null) return;

        try {
            Iterable<Aula> aule = Archivio.gestioneArchivio.getAule();
            if (aule != null) {
                for (Aula a : aule) {
                    listaAule.add(a);
                }
            }
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore caricamento",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile caricare le aule.");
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
                    UiUtility.mostraMessaggio(this, "Criterio non valido", "La capienza minima deve essere un numero positivo.");
                    return;
                }
            }
            if (!pianoStr.isEmpty()) {
                piano = Integer.parseInt(pianoStr);
            }
        } catch (NumberFormatException ex) {
            UiUtility.mostraMessaggio(this, "Criterio non valido", "Capienza e piano devono essere numeri interi.");
            return;
        }

        listaAule.clear();
        if (Archivio.gestioneArchivio != null) {
            try {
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
            } catch (ErroreEccezione ex) {
                UiUtility.mostraMessaggio(this, "Errore ricerca",
                        ex.getMessage() != null ? ex.getMessage() : "Impossibile eseguire la ricerca.");
                return;
            }
        }

        if (listaAule.isEmpty()) {
            UiUtility.mostraMessaggio(this, "Ricerca aule", "Nessuna aula trovata.");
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
                        UiUtility.mostraMessaggio(this, "Errore inserimento", "Codice aula già esistente o dati non validi.");
                    }
                } catch (ErroreEccezione ex) {
                    UiUtility.mostraMessaggio(this, "Errore inserimento",
                            ex.getMessage() != null ? ex.getMessage() : "Impossibile inserire l'aula.");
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
                        UiUtility.mostraMessaggio(this, "Errore modifica", "Impossibile aggiornare l'aula.");
                    }
                } catch (ErroreEccezione ex) {
                    UiUtility.mostraMessaggio(this, "Errore modifica",
                            ex.getMessage() != null ? ex.getMessage() : "Impossibile aggiornare l'aula.");
                }
            }
        });
    }

    private void eliminaAula(Aula aula) {
        if (Archivio.gestioneArchivio == null) return;

        List<Prenotazione> prenotazioniAssociate = new ArrayList<>();
        try {
            Iterable<Prenotazione> tutte = Archivio.gestioneArchivio.getPrenotazioni();
            if (tutte != null) {
                for (Prenotazione p : tutte) {
                    if (aula.getCodice().equals(p.getAulaCodice())) {
                        prenotazioniAssociate.add(p);
                    }
                }
            }
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile verificare le prenotazioni dell'aula.");
            return;
        }

        UiUtility.<Boolean>mostraDialog(this, new DialogConfermaEliminazione(aula, prenotazioniAssociate), confermato -> {
            if (Boolean.TRUE.equals(confermato)) {
                try {
                    if (Archivio.gestioneArchivio.removeAula(aula) != null) {
                        caricaAule();
                    } else {
                        UiUtility.mostraMessaggio(this, "Errore eliminazione", "Impossibile eliminare l'aula.");
                    }
                } catch (ErroreEccezione ex) {
                    UiUtility.mostraMessaggio(this, "Errore eliminazione",
                            ex.getMessage() != null ? ex.getMessage() : "Impossibile eliminare l'aula.");
                }
            }
        });
    }
}