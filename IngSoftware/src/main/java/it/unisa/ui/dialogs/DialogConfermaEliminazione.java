package it.unisa.ui.dialogs;

import java.util.List;

import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.UiUtility;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

/**
 * Dialog per la conferma dell'eliminazione di un elemento
 */
public class DialogConfermaEliminazione extends VBox {
    /**
     * [Titolo] Bind {@link FXML} al {@link Label} che contiene il titolo del dialog
     */
    @FXML private Label titoloConferma;
    /**
     * [Testo] Bind {@link FXML} al {@link Label} che contiene il testo del dialog
     */
    @FXML private Label testoConferma;
    /**
     * [Titolo Lista] Bind {@link FXML} al {@link Label} che contiene il titolo della lista degli elementi
     */
    @FXML private Label titoloElementi;
    /**
     * [Lista] Bind {@link FXML} alla {@link ListView} che contiene la lista degli elementi
     */
    @FXML private ListView<Prenotazione> listaElementi;
    /**
     * [Avviso] Bind {@link FXML} al {@link Label} che contiene l'avviso di conferma
     */
    @FXML private Label avvisoConferma;
    /**
     * [Annulla Eliminazione] Bind {@link FXML} al {@link Button} che annulla l'eliminazione
     */
    @FXML private Button btnAnnulla;
    /**
     * [Conferma Eliminazione] Bind {@link FXML} al {@link Button} che conferma l'eliminazione
     */
    @FXML private Button btnConferma;

    /**
     * Costruttore per eliminazione aula
     * @param aula L'aula da eliminare
     * @param prenotazioni Le prenotazioni associate all'aula
     */
    public DialogConfermaEliminazione(Aula aula, List<Prenotazione> prenotazioni) {
        this.getChildren().add(UiUtility.load(this, "dialogConfermaEliminazione.fxml"));
        titoloConferma.setText("Conferma eliminazione aula");
        testoConferma.setText(prenotazioni == null || prenotazioni.isEmpty()
            ? "Vuoi davvero eliminare l'aula " + aula.getCodice() + " (" + aula.getNome() + ")?"
            : "Eliminando l'aula " + aula.getCodice() + " verranno eliminate anche le seguenti prenotazioni associate:");
        inizializzaLista(prenotazioni);
    }

    /**
     * Costruttore per eliminazione docente
     * @param docente Il docente da eliminare
     * @param prenotazioni Le prenotazioni associate al docente
     */
    public DialogConfermaEliminazione(Docente docente, List<Prenotazione> prenotazioni) {
        this.getChildren().add(UiUtility.load(this, "dialogConfermaEliminazione.fxml"));
        titoloConferma.setText("Conferma eliminazione docente");
        testoConferma.setText(prenotazioni == null || prenotazioni.isEmpty()
            ? "Vuoi davvero eliminare il docente " + docente.getNome() + " " + docente.getCognome() + "?"
            : "Eliminando il docente " + docente.getNome() + " " + docente.getCognome() + " verranno eliminate anche le seguenti prenotazioni associate:");
        inizializzaLista(prenotazioni);
    }

    /**
     * Conferma la rimozione della ricorrenza durante la modifica.
     * @param successive Le prenotazioni successive da eliminare
     */
    public DialogConfermaEliminazione(List<Prenotazione> successive) {
        this.getChildren().add(UiUtility.load(this, "dialogConfermaEliminazione.fxml"));
        titoloConferma.setText("Conferma rimozione ricorrenza");
        testoConferma.setText(successive.isEmpty()
            ? "La prenotazione diventerà singola. Non ci sono occorrenze successive da eliminare."
            : "La prenotazione diventerà singola e le seguenti occorrenze successive verranno eliminate:");
        inizializzaLista(successive);
        if (!successive.isEmpty()) {
            titoloElementi.setText("Occorrenze successive (" + successive.size() + ")");
        }
        btnConferma.setText("Conferma modifica");
    }

    /**
     * Inizializza il dialog
     */
    @FXML
    private void initialize() {
        avvisoConferma.setText("L'operazione non può essere annullata.");
        btnAnnulla.setOnAction(e -> UiUtility.chiudiDialog(btnAnnulla, false));
        btnConferma.setOnAction(e -> UiUtility.chiudiDialog(btnConferma, true));
    }

    /**
     * Inizializza la lista delle prenotazioni
     * @param prenotazioni Le prenotazioni da mostrare
     */
    private void inizializzaLista(List<Prenotazione> prenotazioni) {
        boolean ciSono = (prenotazioni != null && !prenotazioni.isEmpty());
        titoloElementi.setVisible(ciSono);
        titoloElementi.setManaged(ciSono);
        listaElementi.setVisible(ciSono);
        listaElementi.setManaged(ciSono);

        if (ciSono) {
            titoloElementi.setText("Prenotazioni coinvolte (" + prenotazioni.size() + ")");
            listaElementi.setCellFactory(lv -> new ListCell<Prenotazione>() {
                @Override
                protected void updateItem(Prenotazione p, boolean empty) {
                    super.updateItem(p, empty);
                    setText((empty || p == null) ? null :
                        p.getDenominazione() + " (" + p.getTipo() + ") - Aula: " + p.getAulaCodice()
                        + " | Docente: " + p.getDocenteEmail()
                        + " [" + UiUtility.DATA.format(p.getInizio()) + " - " + UiUtility.DATA.format(p.getFine()) + "]");
                }
            });
            listaElementi.setItems(FXCollections.observableArrayList(prenotazioni));
        } else {
            setPrefHeight(240.0);
        }
    }
}