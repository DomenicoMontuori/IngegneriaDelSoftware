package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.components.DateTimePicker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.TextField;

/**
 * {@link Dialog} di inserimento di una nuova Aula
 */
public class dialogPrenotazione extends Dialog<Boolean> {
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del tipo di attività della prenotazione
	 */
	@FXML private TextField tipo;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} della denominazione della attività della prenotazione
	 */
	@FXML private TextField denominazione;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} della data e ora di inizio della prenotazione
	 */
	@FXML private DateTimePicker dataOraInizio;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} della data e ora di fine della prenotazione
	 */
	@FXML private DateTimePicker dataOraFine;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link ChoiceBox} di selezione di un'aula
	 */
	@FXML private ChoiceBox<Aula> aula;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link ChoiceBox} di selezione di un docente
	 */
	@FXML private ChoiceBox<Docente> docente;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link CheckBox} di scelta di ricorrenza
	 */
	@FXML private CheckBox isRicorrente;
	/**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} della data inclusa di fine della Ricorrenza
	 */
	@FXML private DatePicker dataFineRicorrenza;
	/**
	 * [Nuova Prenotazione] Bind {@link FXML} al {@link Button} per confermare la creazione della {@link Prenotazione}
	 */
	@FXML private Button salva;
    /**
     * [Nuova Prenotazione] Bind {@link FXML} al {@link Button} per annullare la creazione della {@link Prenotazione}
     */
	@FXML private Button annulla;
	/**
	 * [Utilità] Bind {@link FXML} al {@link Button} per la ricerca di aule disponibili
     */
	@FXML private Button cercaAuleDisponibili;
	@FXML
	private void initialize() {

    }
}
