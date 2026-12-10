package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import it.unisa.ui.UiUtility;
import javafx.scene.Parent;
import it.unisa.db.Archivio;

/**
 * {@link Dialog} di inserimento di una nuova Aula
 */
public class DialogAula extends Dialog<Aula> {

	@FXML private Label titoloDialogAula;
	@FXML private TextField campoCodice;
	@FXML private TextField campoNome;
	@FXML private TextField campoEdificio;
	@FXML private TextField campoPiano;
	@FXML private TextField campoCapienza;
	@FXML private Label messaggioAula;
	@FXML private Button btnAnnulla;
	@FXML private Button btnSalva;

	public DialogAula() {
		Parent root = UiUtility.load(this, "dialogAula.fxml");
		this.getDialogPane().setContent(root);
		this.getDialogPane().getStylesheets().add(getClass().getResource("/css/base.css").toExternalForm());
		this.setTitle("Nuova aula");
	}

	public DialogAula(Aula aula) {
		this();
		if (aula != null) {
			this.setTitle("Modifica aula");
			titoloDialogAula.setText("Modifica aula");
			campoCodice.setText(aula.getCodice());
			campoCodice.setDisable(true);
			campoNome.setText(aula.getNome());
			campoEdificio.setText(aula.getEdificio());
			campoPiano.setText(String.valueOf(aula.getPiano()));
			campoCapienza.setText(String.valueOf(aula.getCapienza()));
		}
	}

	@FXML
	private void initialize() {
		btnAnnulla.setOnAction(e -> annulla());
		btnSalva.setOnAction(e -> salvaAula());
	}

	private void annulla() {
		setResult(null);
		close();
	}

	private void mostraErrore(String testo) {
		messaggioAula.setText(testo);
		messaggioAula.setVisible(true);
		messaggioAula.setManaged(true);
		if (getDialogPane().getScene() != null && getDialogPane().getScene().getWindow() != null) {
			getDialogPane().getScene().getWindow().sizeToScene();
		}
	}

	private void salvaAula() {
		String codice = campoCodice.getText().trim();
		String nome = campoNome.getText().trim();
		String edificio = campoEdificio.getText().trim();
		String pianoStr = campoPiano.getText().trim();
		String capienzaStr = campoCapienza.getText().trim();

		// 1. Verifica che non ci siano campi vuoti
		if (codice.isEmpty() || nome.isEmpty() || edificio.isEmpty() || pianoStr.isEmpty() || capienzaStr.isEmpty()) {
			mostraErrore("Tutti i campi sono obbligatori.");
			return;
		}

		// 2. Converte piano e capienza da testo a numeri interi
		int piano;
		int capienza;
		try {
			piano = Integer.parseInt(pianoStr);
			capienza = Integer.parseInt(capienzaStr);
		} catch (NumberFormatException e) {
			mostraErrore("Piano e capienza devono essere numeri interi.");
			return;
		}

		// 3. Controlla che la capienza sia positiva (vincolo del costruttore Aula)
		if (capienza <= 0) {
			mostraErrore("La capienza deve essere maggiore di 0.");
			return;
		}

		// 4. Se stiamo creando una nuova aula (campoCodice abilitato), verifica che il codice sia univoco (UC01, flusso 5a)
		if (!campoCodice.isDisabled() && Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.getAule() != null) {
			for (Aula esistente : Archivio.gestioneArchivio.getAule()) {
				if (esistente.getCodice().equalsIgnoreCase(codice)) {
					mostraErrore("Esiste già un'aula con questo codice.");
					return;
				}
			}
		}

		// 5. Crea l'oggetto Aula, imposta il risultato del Dialog e chiude la finestra
		Aula aula = new Aula(codice, nome, edificio, piano, capienza);
		setResult(aula);
		close();

	}
		
}
