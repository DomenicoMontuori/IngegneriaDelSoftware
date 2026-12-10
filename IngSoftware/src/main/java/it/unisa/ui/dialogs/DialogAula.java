package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import it.unisa.ui.UiUtility;
import javafx.scene.Parent;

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
		
	}
}
