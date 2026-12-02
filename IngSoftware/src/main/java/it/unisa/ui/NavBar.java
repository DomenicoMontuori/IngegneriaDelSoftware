package it.unisa.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.Pane;

public class NavBar extends Pane {
	@FXML private Button home;
	@FXML private Button aule;
	@FXML private Button docenti;
	@FXML private Button prenotazioni;
	@FXML private ChoiceBox<String> theme;
	public NavBar() {
		// import fxml and css
	}
	
    @FXML
	private void initialize() {}
}