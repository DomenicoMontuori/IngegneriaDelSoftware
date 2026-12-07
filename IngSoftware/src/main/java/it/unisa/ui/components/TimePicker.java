package it.unisa.ui.components;

import java.time.LocalTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

/**
 * Classe che implementa un selettore di ora e minuti sottoforma utilizzando due TextField raggruppati
 */
public class TimePicker extends HBox {
    /**
     * Valore del picker
     */
    private final ObjectProperty<LocalTime> ora = new SimpleObjectProperty<LocalTime>();
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del campo di testo dell'ora; 
	 */
	@FXML private TextField tfOre;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del campo di testo dei minuti;
	 */
	@FXML private TextField tfMinuti;
    public ObjectProperty<LocalTime> getOra() {
        return ora;
    }

}