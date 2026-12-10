package it.unisa.ui.components;

import java.time.LocalTime;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.ObjectBinding;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/**
 * Classe che implementa un selettore di ora e minuti sottoforma utilizzando due TextField raggruppati
 */
public class TimePicker {
    /**
     * Valore del picker
     */
    private final ObjectBinding<LocalTime> ora;

    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del campo di testo dell'ora; 
	 */
	private final TextField tfOre;
    
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del campo di testo dei minuti;
	 */
	private final TextField tfMinuti;
    
    /**
     * Costruisce un TimePicker
     * @param tfOre il TextField per le ore
     * @param tfMinuti il TextField per i minuti
     */
    public TimePicker(TextField tfOre, TextField tfMinuti) {
        this.tfOre = tfOre;
        this.tfMinuti = tfMinuti;
        soloCifre(this.tfOre);
        soloCifre(this.tfMinuti);
        this.ora = Bindings.createObjectBinding(this::leggiOra, tfOre.textProperty(), tfMinuti.textProperty());
    }

    /**
     * Restituisce il valore del picker
     * @return il valore del picker
     */
    public LocalTime getOra() {
        return ora.get();
    }
    
    /**
     * Imposta il valore del picker
     * @param valore il valore del picker
     */
    public void setOra(LocalTime valore) {
        if (valore == null) {
            tfOre.clear();
            tfMinuti.clear();
        } else {
            tfOre.setText(String.format("%02d", valore.getHour()));
            tfMinuti.setText(String.format("%02d", valore.getMinute()));
        }
    }

    /**
     * Restituisce la binding che contiene il valore del picker
     * @return la binding che contiene il valore del picker
     */
    public ObjectBinding<LocalTime> oraProperty() {
        return ora;
    }

    /**
     * Legge il valore del picker
     * @return il valore del picker
     */
    private LocalTime leggiOra() {
        try {
            int h = Integer.parseInt(tfOre.getText().trim());
            int m = Integer.parseInt(tfMinuti.getText().trim());
            return (h >= 0 && h <= 23 && m >= 0 && m <= 59) ? LocalTime.of(h, m) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Imposta il formatter per il campo di testo
     * @param campo il campo di testo
     */
    private static void soloCifre(TextField campo) {
        campo.setTextFormatter(new TextFormatter<String>(change -> {
            String nuovoTesto = change.getControlNewText();
            return nuovoTesto.matches("\\d{0,2}") ? change : null;
        }));
    }
}