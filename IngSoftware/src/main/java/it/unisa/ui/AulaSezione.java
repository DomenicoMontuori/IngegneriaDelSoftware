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

/**
 * Sezione per la gestione delle aule
 */
public class AulaSezione extends BorderPane {
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del codice dell'aula
     */
    @FXML private TextField txtCodiceAula;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del nome dell'aula
     */
    @FXML private TextField txtNomeAula;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} della capienza minima dell'aula
     */
    @FXML private TextField txtCapienzaMinima;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} dell'edificio dell'aula
     */
    @FXML private TextField txtEdificio;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del piano dell'aula
     */
    @FXML private TextField txtPiano;
    /**
     * [Cerca Aule] Bind {@link FXML} al {@link Button} che cerca le aule
     */
    @FXML private Button btnCercaAule;
    /**
     * [Tutte le Aule] Bind {@link FXML} al {@link Button} che mostra tutte le aule
     */
    @FXML private Button btnTutteAule;
    /**
     * [Nuova Aula] Bind {@link FXML} al {@link Button} che apre il dialog per inserire una nuova aula
     */
    @FXML private Button btnNuovaAula;
    /**
     * [Tabella] Bind {@link FXML} alla {@link TableView} che mostra le aule
     */
    @FXML private TableView<Aula> tabellaAule;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra il codice dell'aula
     */
    @FXML private TableColumn<Aula, String> colCodiceAula;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra il nome dell'aula
     */
    @FXML private TableColumn<Aula, String> colNomeAula;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra l'edificio dell'aula
     */
    @FXML private TableColumn<Aula, String> colEdificioAula;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra il piano dell'aula
     */
    @FXML private TableColumn<Aula, String> colPianoAula;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra la capienza dell'aula
     */
    @FXML private TableColumn<Aula, String> colCapienzaAula;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra le azioni sull'aula
     */
    @FXML private TableColumn<Aula, Void> colAzioniAula;

    /**
     * [Lista] Observable list delle aule
     */
    private final ObservableList<Aula> listaAule = FXCollections.observableArrayList();

    /**
     * Inizializza la sezione delle aule
     */
    public AulaSezione() {
        setCenter(UiUtility.load(this, "AulaSezione.fxml"));
    }

    /**
     * Inizializza la sezione delle aule
     */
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

    /**
     * Carica le aule dall'archivio
     */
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

    /**
     * Cerca le aule in base ai criteri di ricerca
     */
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

    /**
     * Azzera i criteri di ricerca e ricarica tutte le aule
     */
    private void azzeraRicerca() {
        txtCodiceAula.clear();
        txtNomeAula.clear();
        txtCapienzaMinima.clear();
        txtEdificio.clear();
        txtPiano.clear();
        caricaAule();
    }

    /**
     * Crea una nuova aula
     */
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

    /**
     * Modifica un'aula esistente
     * @param aula L'aula da modificare
     */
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

    /**
     * Elimina un'aula e le prenotazioni associate
     * @param aula L'aula da eliminare
     */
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