package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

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

	@FXML
	private void initialize() {

    }
}
