package it.unisa.ui;
import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;

public class AulaSezione extends Pane {
	//Ricerca
	@FXML private TextField cognome;
	@FXML private TextField nome;
	@FXML private TextField email;
	@FXML private TextField edificio;
	@FXML private TextField piano;
	// Bottoni di ricerca
	@FXML private Button cerca;
	@FXML private Button azzera;
	// Nuova
	@FXML private Button nuova;
	// visualizzazione
	@FXML private TableView<Aula> table; 

	public AulaSezione() {
		// import fxml and css
	}
	
	@FXML
	private void initialize() {

    }
}