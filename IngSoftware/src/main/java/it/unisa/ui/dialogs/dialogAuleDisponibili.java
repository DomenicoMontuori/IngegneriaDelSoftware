package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import it.unisa.ui.components.DateTimePicker;
import it.unisa.ui.components.TimePicker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class dialogAuleDisponibili extends Dialog<Boolean> {
    /**
	 * [Form di Ricerca] Bind {@link FXML} al {@link DateTimePicker} della data e ora di inizio della prenotazione
	 */
	@FXML private DatePicker dataOraInizio;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TimePicker} della data e ora di fine della prenotazione
	 */
	@FXML private DateTimePicker dataOraFine;
    /**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TimePicker} della capienza minima dell'aula
	 */
	@FXML private TextField capienza;
    /**
	 * [Visualizzazione] Bind {@link FXML} al {@link ListView} per la visualizzazione delle aule libere
	 */
	@FXML private ListView<Aula> auleLibere;
    /**
	 * [Bottoni di Ricerca] Bind {@link FXML} al {@link Button} per effettuare la ricerca
	 */
	@FXML private Button cerca;
	@FXML
	private void initialize() {

    }
}
