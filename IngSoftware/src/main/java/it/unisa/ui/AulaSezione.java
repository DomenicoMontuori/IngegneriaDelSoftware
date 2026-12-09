package it.unisa.ui;
import it.unisa.models.Aula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

public class AulaSezione extends Pane {
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} del codice dell'aula
	 */
	@FXML private TextField codice;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} del nome dell'aula
	 */
	@FXML private TextField nome;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} della capienza dell'aula
	 */
	@FXML private TextField capienza;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} dell'edificio in cui è ubicata l'aula
	 */
	@FXML private TextField edificio;
	/**
	 * [Form di Ricerca] Bind {@link FXML} al {@link TextField} del piano su cui è situata l'aula 
	 */
	@FXML private TextField piano;
	/**
	 * [Bottoni di Ricerca] Bind {@link FXML} al {@link Button} per effettuare la ricerca
	 */
	@FXML private Button cerca;
	/**
	 * [Bottoni di Ricerca] Bind {@link FXML} al {@link Button} per azzerare i criteri di ricerca
	 */
	@FXML private Button azzera;
	/**
	 * [Nuova Aula] Bind {@link FXML} al {@link Button} per creare una nuova aula {@link Aula}
	 */
	@FXML private Button nuova;
	/**
	 * [Tabella] Bind {@link FXML} al {@link TableView} dove sono listate le aule
	 */
	@FXML private TableView<Aula> tabella; 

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

    }
}