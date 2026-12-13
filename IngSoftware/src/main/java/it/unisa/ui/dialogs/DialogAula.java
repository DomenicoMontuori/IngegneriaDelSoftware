package it.unisa.ui.dialogs;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.ui.UiUtility;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;

/**
 * Dialog per l'inserimento di una nuova Aula
 */
public class DialogAula extends VBox {
    /**
     * [Titolo] Bind {@link FXML} al {@link Label} che mostra il titolo del dialog
     */
    @FXML private Label titoloDialogAula;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene il codice dell'aula
     */
    @FXML private TextField campoCodice;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene il nome dell'aula
     */
    @FXML private TextField campoNome;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene l'edificio dell'aula
     */
    @FXML private TextField campoEdificio;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene il piano dell'aula
     */
    @FXML private TextField campoPiano;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene la capienza dell'aula
     */
    @FXML private TextField campoCapienza;
    /**
     * [Messaggio di Errore] Bind {@link FXML} al {@link Label} che mostra il messaggio di errore
     */
    @FXML private Label messaggioAula;
    /**
     * [Annulla Aula] Bind {@link FXML} al {@link Button} che annulla l'operazione
     */
    @FXML private Button btnAnnulla;
    /**
     * [Salva Aula] Bind {@link FXML} al {@link Button} che salva l'aula
     */
    @FXML private Button btnSalva;

    /**
     * Costruttore di default
     */
    public DialogAula() {
        this.getChildren().add(UiUtility.load(this, "dialogAula.fxml"));
    }

    /**
     * Costruttore con aula
     * @param aula L'aula da modificare
     */
    public DialogAula(Aula aula) {
        this();
        if (aula != null) {
            titoloDialogAula.setText("Modifica aula");
            campoCodice.setText(aula.getCodice());
            campoCodice.setDisable(true);
            campoNome.setText(aula.getNome());
            campoEdificio.setText(aula.getEdificio());
            campoPiano.setText(String.valueOf(aula.getPiano()));
            campoCapienza.setText(String.valueOf(aula.getCapienza()));
        }
    }

    /**
     * Inizializza il dialog
     */
    @FXML
    private void initialize() {
        campoPiano.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("-?[0-9]*") ? change : null));
        campoCapienza.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("[0-9]*") ? change : null));

        btnAnnulla.setOnAction(e -> annulla());
        btnSalva.setOnAction(e -> salvaAula());
    }

    /**
     * Annulla l'operazione
     */
    private void annulla() {
        UiUtility.chiudiDialog(btnAnnulla, null);
    }

    /**
     * Mostra un errore
     * @param testo Il testo dell'errore
     */
    private void mostraErrore(String testo) {
        messaggioAula.setText(testo);
        messaggioAula.setVisible(true);
        messaggioAula.setManaged(true);
    }

    /**
     * Salva l'aula
     */
    private void salvaAula() {
        String codice = campoCodice.getText().trim();
        String nome = campoNome.getText().trim();
        String edificio = campoEdificio.getText().trim();
        String pianoStr = campoPiano.getText().trim();
        String capienzaStr = campoCapienza.getText().trim();

        if (codice.isEmpty() || nome.isEmpty() || edificio.isEmpty() || pianoStr.isEmpty() || capienzaStr.isEmpty()) {
            mostraErrore("Tutti i campi sono obbligatori.");
            return;
        }

        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(pianoStr);
            capienza = Integer.parseInt(capienzaStr);
        } catch (NumberFormatException e) {
            mostraErrore("Piano e capienza devono essere numeri interi.");
            return;
        }

        if (capienza <= 0) {
            mostraErrore("La capienza deve essere maggiore di 0.");
            return;
        }

        if (!campoCodice.isDisabled() && Archivio.gestioneArchivio != null) {
            try {
                Iterable<Aula> aule = Archivio.gestioneArchivio.getAule();
                if (aule != null) {
                    for (Aula esistente : aule) {
                        if (esistente.getCodice().equalsIgnoreCase(codice)) {
                            mostraErrore("Esiste già un'aula con questo codice.");
                            return;
                        }
                    }
                }
            } catch (ErroreEccezione ex) {
                mostraErrore(ex.getMessage() != null ? ex.getMessage() : "Impossibile verificare il codice aula nel database.");
                return;
            }
        }

        Aula aula = new Aula(codice, nome, edificio, piano, capienza);
        UiUtility.chiudiDialog(btnSalva, aula);
    }
}