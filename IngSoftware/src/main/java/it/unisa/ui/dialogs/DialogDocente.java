package it.unisa.ui.dialogs;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Docente;
import it.unisa.ui.UiUtility;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Dialog per l'inserimento di un nuovo Docente
 */
public class DialogDocente extends VBox {
    
    /**
     * [Titolo Dialog Docente] Bind {@link FXML} al {@link Label} che contiene il titolo del dialog
     */
    @FXML private Label titoloDialogDocente;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene il nome del docente
     */
    @FXML private TextField campoNome;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene il cognome del docente
     */
    @FXML private TextField campoCognome;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} che contiene l'email del docente
     */
    @FXML private TextField campoEmail;
    /**
     * [Messaggio di Errore] Bind {@link FXML} al {@link Label} che contiene il messaggio di errore
     */
    @FXML private Label messaggioDocente;
    /**
     * [Annulla Docente] Bind {@link FXML} al {@link Button} che annulla l'operazione
     */
    @FXML private Button btnAnnulla;
    /**
     * [Salva Docente] Bind {@link FXML} al {@link Button} che salva il docente
     */
    @FXML private Button btnSalva;

    /**
     * Costruttore di default
     */
    public DialogDocente() {
        this.getChildren().add(UiUtility.load(this, "dialogDocente.fxml"));
    }

    /**
     * Costruttore con docente
     * @param docente Il docente da modificare
     */
    public DialogDocente(Docente docente) {
        this();
        if (docente != null) {
            titoloDialogDocente.setText("Modifica docente");
            campoNome.setText(docente.getNome());
            campoCognome.setText(docente.getCognome());
            campoEmail.setText(docente.getEmail());
            campoEmail.setDisable(true);
        }
    }

    /**
     * Inizializza il dialog
     */
    @FXML
    private void initialize() {
        btnAnnulla.setOnAction(e -> annulla());
        btnSalva.setOnAction(e -> salvaDocente());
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
        messaggioDocente.setText(testo);
        messaggioDocente.setVisible(true);
        messaggioDocente.setManaged(true);
    }

    /**
     * Salva il docente
     */
    private void salvaDocente() {
        String nome = campoNome.getText().trim();
        String cognome = campoCognome.getText().trim();
        String email = campoEmail.getText().trim();

        if (nome.isEmpty() || cognome.isEmpty() || email.isEmpty()) {
            mostraErrore("Tutti i campi sono obbligatori.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            mostraErrore("Inserisci un indirizzo email istituzionale valido.");
            return;
        }

        if (!campoEmail.isDisabled() && Archivio.gestioneArchivio != null) {
            try {
                Iterable<Docente> docenti = Archivio.gestioneArchivio.getDocenti();
                if (docenti != null) {
                    for (Docente esistente : docenti) {
                        if (esistente.getEmail().equalsIgnoreCase(email)) {
                            mostraErrore("Esiste già un docente con questa email.");
                            return;
                        }
                    }
                }
            } catch (ErroreEccezione ex) {
                mostraErrore(ex.getMessage() != null ? ex.getMessage() : "Impossibile verificare l'email nel database.");
                return;
            }
        }

        Docente docente = new Docente(email, nome, cognome);
        UiUtility.chiudiDialog(btnSalva, docente);
    }
}