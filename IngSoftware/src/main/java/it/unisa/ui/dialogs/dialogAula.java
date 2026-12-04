package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextField;

/**
 * {@link Dialog} di inserimento di una nuova Aula
 */
public class dialogAula extends Dialog<Boolean> {
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del codice dell'aula
	 */
	@FXML private TextField codice;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del nome dell'aula
	 */
	@FXML private TextField nome;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} della capienza dell'aula
	 */
	@FXML private TextField capienza;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} dell'edificio in cui è ubicata l'aula
	 */
	@FXML private TextField edificio;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del piano su cui è situata l'aula 
	 */
	@FXML private TextField piano;
    /**
	 * [Nuova Aula] Bind {@link FXML} al {@link Button} per confermare la creazione dell'{@link Aula}
	 */
	@FXML private Button salva;
    /**
     * [Nuova Aula] Bind {@link FXML} al {@link Button} per annullare la creazione dell'{@link Aula}
     */
	@FXML private Button annulla;

	@FXML
	private void initialize() {

    }
}
