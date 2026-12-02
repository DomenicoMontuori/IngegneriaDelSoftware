package it.unisa.ui;

import javax.swing.text.TableView;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

public class HomeSezione extends Pane {
	//Ricerca
	@FXML private Label aulelibere;
	@FXML private Label auleprenotate;
	@FXML private Label docentiliberi;
	@FXML private Label docentiprenotati;
	// visualizzazione
	@FXML private TableView table; 

	public HomeSezione() {
		// import fxml and css
	}
	
	@FXML
	private void initialize() {}
}