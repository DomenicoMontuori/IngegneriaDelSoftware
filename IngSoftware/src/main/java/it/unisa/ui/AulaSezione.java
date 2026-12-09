package it.unisa.ui;
import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class AulaSezione extends Pane {
	
	@FXML private TextField txtCodiceAula;
	@FXML private TextField txtNomeAula;
	@FXML private TextField txtCapienzaMinima;
	@FXML private TextField txtEdificio;
	@FXML private TextField txtPiano;

	@FXML private Button btnCercaAule;
	@FXML private Button btnTutteAule;
	@FXML private Button btnNuovaAula;

	@FXML private Label lblConteggioAule;
	@FXML private TableView<Aula> tabellaAule;

	@FXML private TableColumn<Aula, String> colCodiceAula;
	@FXML private TableColumn<Aula, String> colNomeAula;
	@FXML private TableColumn<Aula, String> colEdificioAula;
	@FXML private TableColumn<Aula, Integer> colPianoAula;
	@FXML private TableColumn<Aula, Integer> colCapienzaAula;
	@FXML private TableColumn<Aula, Void> colAzioniAula;

	public AulaSezione() {
		try {
			// 1. Carica il layout grafico dal file FXML in resources/fxml
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AulaSezione.fxml"));
			// 2. Indica a JavaFX che questa classe Java gestisce gli eventi dell'FXML
			loader.setController(this);
			// 3. Crea i nodi grafici e li aggiunge dentro questo Pane
			Parent root = loader.load();
			this.getChildren().add(root);
			// 4. Applica il foglio di stile CSS presente in resources/css
			this.getStylesheets().add(getClass().getResource("/css/base.css").toExternalForm());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	@FXML
	private void initialize() {
		// Collega ogni colonna della tabella al relativo attributo della classe Aula
		colCodiceAula.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNomeAula.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colEdificioAula.setCellValueFactory(new PropertyValueFactory<>("edificio"));
		colPianoAula.setCellValueFactory(new PropertyValueFactory<>("piano"));
		colCapienzaAula.setCellValueFactory(new PropertyValueFactory<>("capienza"));
	}
	
}