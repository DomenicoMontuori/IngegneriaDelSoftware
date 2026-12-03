package it.unisa.ui.dialogs;

import it.unisa.models.Aula;
import it.unisa.ui.components.TimePicker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class dialogAuleDisponibili  extends Dialog<Boolean> {
    /**
	 * [Form di Ricerca] Bind {@link FXML} al {@link DatePicker} della data di inizio della prenotazione
	 */
	@FXML private DatePicker dataInizio;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TimePicker} dell'ora di inizio della prenotazione
	 */
	@FXML private TimePicker oraInizio;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link DatePicker} della data di fine della prenotazione
	 */
	@FXML private DatePicker dataFine;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TimePicker} dell'ora di fine della prenotazione
	 */
	@FXML private TimePicker oraFine;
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
}
