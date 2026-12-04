package it.unisa.ui.dialogs;

import it.unisa.models.Docente;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextField;

/**
 * {@link Dialog} di inserimento di una nuova Aula
 */
public class dialogDocente extends Dialog<Boolean> {
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del email del docente
	 */
	@FXML private TextField email;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del nome del docente
	 */
	@FXML private TextField nome;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} della cognome del docente
	 */
	@FXML private TextField cognome;
	/**
	 * [Nuova Docente] Bind {@link FXML} al {@link Button} per confermare la creazione del {@link Docente}
	 */
	@FXML private Button salva;
    /**
     * [Nuova Docente] Bind {@link FXML} al {@link Button} per annullare la creazione del {@link Docente}
     */
	@FXML private Button annulla;
	@FXML
	private void initialize() {

    }
}
