package it.unisa.ui;


import it.unisa.models.Docente;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class DocenteSezione extends Pane {
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} dell'email del docente
	 */
	@FXML private TextField email;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} del nome del docente
	 */
	@FXML private TextField nome;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} del cognome del docente
	 */
	@FXML private TextField cognome;
	/**
	 * [Bottoni di Ricerca] Bind {@link FXML} al {@link Button} per effettuare la ricerca
	 */
	@FXML private Button cerca;
	/**
	 * [Bottoni di Ricerca] Bind {@link FXML} al {@link Button} per azzerare i criteri di ricerca
	 */
	@FXML private Button azzera;
	/**
	 * [Nuova Aula] Bind {@link FXML} al {@link Button} per creare un nuovo docente {@link Docente}
	 */
	@FXML private Button nuova;
	/**
	 * [Tabella] Bind {@link FXML} al {@link TableView} dove sono listati i docenti
	 */
	@FXML private TableView<Docente> tabella; 

	public DocenteSezione() {
		// import fxml and css
	}
	
	@FXML
	private void initialize() {}
}