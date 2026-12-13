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

public class DialogConfermaEliminazione extends VBox {

    @FXML private Label titoloConferma;
    @FXML private Label testoConferma;
    @FXML private Label titoloElementi;
    @FXML private ListView<Prenotazione> listaElementi;
    @FXML private Label avvisoConferma;
    @FXML private Button btnAnnulla;
    @FXML private Button btnConferma;

    public DialogConfermaEliminazione(Aula aula, List<Prenotazione> prenotazioni) {
        this.getChildren().add(UiUtility.load(this, "dialogConfermaEliminazione.fxml"));
        titoloConferma.setText("Conferma eliminazione aula");
        testoConferma.setText(prenotazioni == null || prenotazioni.isEmpty()
            ? "Vuoi davvero eliminare l'aula " + aula.getCodice() + " (" + aula.getNome() + ")?"
            : "Eliminando l'aula " + aula.getCodice() + " verranno eliminate anche le seguenti prenotazioni associate:");
        inizializzaLista(prenotazioni);
    }

    public DialogConfermaEliminazione(Docente docente, List<Prenotazione> prenotazioni) {
        this.getChildren().add(UiUtility.load(this, "dialogConfermaEliminazione.fxml"));
        titoloConferma.setText("Conferma eliminazione docente");
        testoConferma.setText(prenotazioni == null || prenotazioni.isEmpty()
            ? "Vuoi davvero eliminare il docente " + docente.getNome() + " " + docente.getCognome() + "?"
            : "Eliminando il docente " + docente.getNome() + " " + docente.getCognome() + " verranno eliminate anche le seguenti prenotazioni associate:");
        inizializzaLista(prenotazioni);
    }

    /** Conferma la rimozione della ricorrenza durante la modifica. */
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

    @FXML
    private void initialize() {
        avvisoConferma.setText("L'operazione non può essere annullata.");
        btnAnnulla.setOnAction(e -> UiUtility.chiudiDialog(btnAnnulla, false));
        btnConferma.setOnAction(e -> UiUtility.chiudiDialog(btnConferma, true));
    }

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
                        p.getDenominazione() + " (" + p.getTipo() + ") — Aula: " + p.getAulaCodice()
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