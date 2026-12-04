package it.unisa.ui.components;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;

/**
 * Raggruppa un DatePicker e un TimePicker, il suo valore è gestito tramite la classe {@link LocalDateTime}
 */
public class DateTimePicker {
    /**
     * Il valore attuale del picker
     */
    private ObjectProperty<LocalDateTime> data;

    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} del campo di inserimento della data; 
	 */
	@FXML private DatePicker datePicker;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} del campo di inserimento dell'ora; 
	 */
	@FXML private TimePicker timePicker;
    /**
     * Restituisce il valore del picker
     * @return il valore del picker
     */
    public ObjectProperty<LocalDateTime> getData() {
        return data;
    }
}
