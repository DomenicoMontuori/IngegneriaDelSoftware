package it.unisa.ui.components;

import java.time.LocalDateTime;

/**
 * Raggruppa un DatePicker e un TimePicker, il suo valore è gestito tramite la classe {@link LocalDateTime}
 */
public class DateTimePicker {
    /**
     * Il valore attuale del picker
     */
    private LocalDateTime valore;

    /**
     * Restituisce il valore del picker
     * @return il valore del picker
     */
    public LocalDateTime getValore() {
        return valore;
    }
    /**
     * Imposta il valore del picker
     * @param valore il valore da impostare
     */
    public void setValore(LocalDateTime valore) {
        this.valore = valore;
    }

}
