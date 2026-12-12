package it.unisa.ui.components;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

/**
 * Raggruppa un DatePicker e un TimePicker, il suo valore è gestito tramite la classe {@link LocalDateTime}
 */
public class DateTimePicker {
    /**
     * Il valore attuale del picker
     */
    private final ObjectBinding<LocalDateTime> data;

    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} del campo di inserimento della data; 
	 */
    private final DatePicker datePicker;

    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} del campo di inserimento dell'ora; 
	 */
    private final TimePicker timePicker;

    /**
     * Costruisce un DateTimePicker
     * @param datePicker il DatePicker
     * @param tfOre il TextField per le ore
     * @param tfMinuti il TextField per i minuti
     */
    public DateTimePicker(DatePicker datePicker, TextField tfOre, TextField tfMinuti) {
        this.datePicker = datePicker;
        this.timePicker = new TimePicker(tfOre, tfMinuti);
        this.data = Bindings.createObjectBinding(this::leggiData, datePicker.valueProperty(), timePicker.oraProperty());
    }

    /**
     * Restituisce il valore del picker
     * @return il valore del picker
     */
    public LocalDateTime getData() {
        return data.get();
    }

    /**
     * Imposta il valore del picker
     * @param valore il valore del picker
     */
    public void setData(LocalDateTime valore) {
        if (valore == null) {
            datePicker.setValue(null);
            timePicker.setOra(null);
        } else {
            datePicker.setValue(valore.toLocalDate());
            timePicker.setOra(valore.toLocalTime());
        }
    }

    /**
     * Restituisce la binding che contiene il valore del picker
     * @return la binding che contiene il valore del picker
     */
    public ObjectBinding<LocalDateTime> dataProperty() {
        return data;
    }

    /**
     * Legge il valore del picker
     * @return il valore del picker
     */
    private LocalDateTime leggiData() {
        LocalDate d = datePicker.getValue();
        LocalTime t = timePicker.getOra();
        return (d != null && t != null) ? LocalDateTime.of(d, t) : null;
    }
}
