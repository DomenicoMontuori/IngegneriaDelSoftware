package it.unisa.ui;

import it.unisa.ui.components.TimePicker;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.Pane;

public class NuovaPrenotazione extends Pane {
	@FXML private DatePicker dataInizio;
	@FXML private DatePicker dataFine;
	@FXML private TimePicker oraInizio;
}