package it.unisa.ui;

import it.unisa.models.Prenotazione;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Pane;

public class HomeSezione extends Pane {
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra la data e l'ora attuale
	 */
	@FXML private Label dataOra; 
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di aule libere per l'attuale data e ora
	 */
	@FXML private Label aulelibere;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di aule prenotate per l'attuale data e ora
	 */
	@FXML private Label auleprenotate;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di docenti libero per l'attuale data e ora
	 */
	@FXML private Label docentiliberi;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di docenti prenotati per l'attuale data e ora
	 */
	@FXML private Label docentiprenotati;
	/**
	 * [Tabella] Bind {@link FXML} al {@link TableView} dove sono listate le prenotazioni in corso
	 */
	@FXML private TableView<Prenotazione> table; 

	public HomeSezione() {
		// import fxml and css
	}
	
	@FXML
	private void initialize() {
		
	}
}