package it.unisa.ui.dialogs;

import it.unisa.db.Archivio;
import it.unisa.models.Docente;
import it.unisa.ui.UiUtility;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class DialogDocente extends VBox {

    @FXML private Label titoloDialogDocente;
    @FXML private TextField campoNome;
    @FXML private TextField campoCognome;
    @FXML private TextField campoEmail;
    @FXML private Label messaggioDocente;
    @FXML private Button btnAnnulla;
    @FXML private Button btnSalva;

    public DialogDocente() {
        this.getChildren().add(UiUtility.load(this, "dialogDocente.fxml"));
    }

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

    @FXML
    private void initialize() {
        btnAnnulla.setOnAction(e -> annulla());
        btnSalva.setOnAction(e -> salvaDocente());
    }

    private void annulla() {
        UiUtility.chiudiDialog(btnAnnulla, null);
    }

    private void mostraErrore(String testo) {
        messaggioDocente.setText(testo);
        messaggioDocente.setVisible(true);
        messaggioDocente.setManaged(true);
    }

    private void salvaDocente() {
        String nome = campoNome.getText().trim();
        String cognome = campoCognome.getText().trim();
        String email = campoEmail.getText().trim();

        // 1. Verifica che non ci siano campi vuoti
        if (nome.isEmpty() || cognome.isEmpty() || email.isEmpty()) {
            mostraErrore("Tutti i campi sono obbligatori.");
            return;
        }

        // 2. Controllo formato email di base
        if (!email.contains("@") || !email.contains(".")) {
            mostraErrore("Inserisci un indirizzo email istituzionale valido.");
            return;
        }

        // 3. Se stiamo creando un nuovo docente (campoEmail abilitato), verifica che l'email sia univoca
        if (!campoEmail.isDisabled() && Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.getDocente() != null) {
            for (Docente esistente : Archivio.gestioneArchivio.getDocente()) {
                if (esistente.getEmail().equalsIgnoreCase(email)) {
                    mostraErrore("Esiste già un docente con questa email.");
                    return;
                }
            }
        }

        // 4. Crea l'oggetto Docente e chiude l'overlay restituendo il risultato
        Docente docente = new Docente(email, nome, cognome);
        UiUtility.chiudiDialog(btnSalva, docente);
    }
}