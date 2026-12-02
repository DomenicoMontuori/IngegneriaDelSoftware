package it.unisa.exception;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;

public class ErroreEccezione extends NotificaEccezione {
    private String message;
	ErroreEccezione(String message) {super(message);}
	@Override 
	Label toJavaFxLabel() {
        Label l = new Label(this.message);
        // Styling Label
        return l;
    }
	
	@Override
	Alert toAlert() {
        return  new Alert(AlertType.ERROR,this.message);
    }
}
