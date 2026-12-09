package it.unisa.ui;
import it.unisa.models.Aula;
import it.unisa.ui.dialogs.DialogAula;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Pane;
import java.io.IOException;
import java.lang.classfile.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import it.unisa.db.Archivio;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import it.unisa.ui.dialogs.DialogAula;
import java.util.Optional;
import it.unisa.models.Prenotazione;
import it.unisa.ui.dialogs.DialogConfermaEliminazione;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;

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

	// Lista dinamica collegata alla tabella: quando cambia, la grafica si aggiorna da sola
	private ObservableList<Aula> listaAule = FXCollections.observableArrayList();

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
		colCodiceAula.setCellValueFactory(new PropertyValueFactory<>("codice"));
		colNomeAula.setCellValueFactory(new PropertyValueFactory<>("nome"));
		colEdificioAula.setCellValueFactory(new PropertyValueFactory<>("edificio"));
		colPianoAula.setCellValueFactory(new PropertyValueFactory<>("piano"));
		colCapienzaAula.setCellValueFactory(new PropertyValueFactory<>("capienza"));

		tabellaAule.setItems(listaAule);
		caricaAule();
		btnCercaAule.setOnAction(e -> cercaAule());
		btnTutteAule.setOnAction(e -> azzeraRicerca());
		btnNuovaAula.setOnAction(e -> nuovaAula());
		configuraColonnaAzioni();
	}

	private void caricaAule() {
		listaAule.clear();
		if (Archivio.gestioneArchivio != null) {
			Iterable<Aula> aule = Archivio.gestioneArchivio.getAule();
			if (aule != null) {
				for (Aula a : aule) {
					listaAule.add(a);
				}
			}
		}
	}
	private void cercaAule() {
		String codice = txtCodiceAula.getText().trim().toLowerCase();
		String nome = txtNomeAula.getText().trim().toLowerCase();
		String edificio = txtEdificio.getText().trim().toLowerCase();
		String capienzaStr = txtCapienzaMinima.getText().trim();
		String pianoStr = txtPiano.getText().trim();

		Integer capienzaMin = null;
		Integer piano = null;

		try {
			if (!capienzaStr.isEmpty()) {
				capienzaMin = Integer.parseInt(capienzaStr);
				if (capienzaMin < 0) {
					mostraMessaggio(Alert.AlertType.ERROR, "Criterio non valido", "La capienza minima deve essere un numero positivo.");
					return;
				}
			}
			if (!pianoStr.isEmpty()) {
				piano = Integer.parseInt(pianoStr);
			}
		} catch (NumberFormatException ex) {
			mostraMessaggio(Alert.AlertType.ERROR, "Criterio non valido", "Capienza e piano devono essere numeri interi.");
			return;
		}

		listaAule.clear();
		if (Archivio.gestioneArchivio != null) {
			Iterable<Aula> aule = Archivio.gestioneArchivio.getAule();
			if (aule != null) {
				for (Aula a : aule) {
					boolean okCodice = codice.isEmpty() || a.getCodice().toLowerCase().contains(codice);
					boolean okNome = nome.isEmpty() || a.getNome().toLowerCase().contains(nome);
					boolean okEdificio = edificio.isEmpty() || a.getEdificio().toLowerCase().contains(edificio);
					boolean okCapienza = (capienzaMin == null) || (a.getCapienza() >= capienzaMin);
					boolean okPiano = (piano == null) || (a.getPiano() == piano);

					if (okCodice && okNome && okEdificio && okCapienza && okPiano) {
						listaAule.add(a);
					}
				}
			}
		}

		if (listaAule.isEmpty()) {
			mostraMessaggio(Alert.AlertType.INFORMATION, "Ricerca aule", "Nessuna aula trovata.");
		}
	}

	private void azzeraRicerca() {
		txtCodiceAula.clear();
		txtNomeAula.clear();
		txtCapienzaMinima.clear();
		txtEdificio.clear();
		txtPiano.clear();
		caricaAule();
	}
	private void nuovaAula() {
		DialogAula dialog = new DialogAula();
		Optional<Aula> risultato = dialog.showAndWait();

		if (risultato.isPresent()) {
			Aula nuova = risultato.get();
			if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.insertAula(nuova)) {
				caricaAule();
			} else {
				mostraMessaggio(Alert.AlertType.ERROR, "Errore inserimento", "Codice aula già esistente o dati non validi.");
			}
		}
	}

	private void mostraMessaggio(Alert.AlertType tipo, String titolo, String testo) {
		Alert alert = new Alert(tipo);
		alert.setTitle(titolo);
		alert.setHeaderText(null);
		alert.setContentText(testo);
		alert.showAndWait();
	}

	private void configuraColonnaAzioni() {
		colAzioniAula.setCellFactory(col -> new TableCell<Aula, Void>() {
			private final Button btnAzioni = new Button("...");

			{
				MenuItem voceModifica = new MenuItem("Modifica");
				MenuItem voceElimina = new MenuItem("Elimina");
				ContextMenu menu = new ContextMenu(voceModifica, voceElimina);

				voceModifica.setOnAction(e -> {
					Aula aula = getTableView().getItems().get(getIndex());
					modificaAula(aula);
				});

				voceElimina.setOnAction(e -> {
					Aula aula = getTableView().getItems().get(getIndex());
					eliminaAula(aula);
				});

				btnAzioni.setOnAction(e -> menu.show(btnAzioni, javafx.geometry.Side.BOTTOM, 0, 0));
			}

			@Override
			protected void updateItem(Void item, boolean empty) {
				super.updateItem(item, empty);
				setGraphic(empty ? null : btnAzioni);
			}
		});
	}

	private void modificaAula(Aula aula) {
		DialogAula dialog = new DialogAula(aula);
		Optional<Aula> risultato = dialog.showAndWait();

		if (risultato.isPresent()) {
			Aula aulaModificata = risultato.get();
			if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.editAula(aulaModificata)) {
				caricaAule();
			} else {
				mostraMessaggio(Alert.AlertType.ERROR, "Errore modifica", "Impossibile aggiornare l'aula.");
			}
		}
	}

	private void eliminaAula(Aula aula) {
		// 1. Prima conferma semplice (UC03, passi 3-4)
		Alert conferma = new Alert(Alert.AlertType.CONFIRMATION);
		conferma.setTitle("Conferma eliminazione");
		conferma.setHeaderText(null);
		conferma.setContentText("Vuoi davvero eliminare l'aula " + aula.getCodice() + "?");

		Optional<ButtonType> scelta = conferma.showAndWait();
		if (!scelta.isPresent() || scelta.get() != ButtonType.OK) {
			return;
		}

		// 2. Controlla se ci sono prenotazioni collegate a questa aula (UC03, passo 5)
		List<Prenotazione> prenotazioniAssociate = new ArrayList<>();
		if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.getPrenotazione() != null) {
			for (Prenotazione p : Archivio.gestioneArchivio.getPrenotazione()) {
				if (p.getAulaCodice().equals(aula.getCodice())) {
					prenotazioniAssociate.add(p);
				}
			}
		}

		// 3. Se ci sono prenotazioni collegate, mostra il dialog dedicato (UC03, flussi 5a/5b)
		if (!prenotazioniAssociate.isEmpty()) {
			DialogConfermaEliminazione dialogConferma = new DialogConfermaEliminazione(prenotazioniAssociate);
			Optional<Boolean> confermaSerie = dialogConferma.showAndWait();
			if (!confermaSerie.isPresent() || !confermaSerie.get()) {
				return;
			}
		}

		// 4. Elimina l'aula dall'archivio (e a cascata le prenotazioni) e aggiorna la tabella
		if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.removeAula(aula)) {
			caricaAule();
		} else {
			mostraMessaggio(Alert.AlertType.ERROR, "Errore eliminazione", "Impossibile eliminare l'aula.");
		}
	}

}