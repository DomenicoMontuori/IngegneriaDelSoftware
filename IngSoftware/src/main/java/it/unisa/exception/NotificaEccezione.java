package it.unisa.exception;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;

/**
 * Rappresenta la più generica eccezione che può essere lanciata verso l'applicazione di JavaFX
 */
public class NotificaEccezione extends Exception {
    private String message;
	NotificaEccezione(String message) {
        this.message=message;
    }

	Label toJavaFxLabel() {
		Label l = new Label(this.message);
		// Styling l;
		return l;	
	}

	Alert toAlert() {
        return new Alert(AlertType.INFORMATION, this.message);
    }
}
