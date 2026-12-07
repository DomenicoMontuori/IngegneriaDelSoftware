package it.unisa.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.layout.Pane;

public class NavBar extends Pane {
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Home
	 */
	@FXML private Button home;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Aule
	 */
	@FXML private Button aule;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Docenti
	 */
	@FXML private Button docenti;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link Button} di navigazione Prenotazioni
	 */
	@FXML private Button prenotazioni;
	/**
	 * [Navigazione] Bind {@link FXML} al {@link ChoiceBox} di selezione del tema
	 */
	@FXML private ChoiceBox<String> aspetto;
	public NavBar() {
		// import fxml and css
	}
	
    @FXML
	private void initialize() {}
}