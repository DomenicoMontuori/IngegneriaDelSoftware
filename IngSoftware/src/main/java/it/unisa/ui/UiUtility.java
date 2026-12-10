package it.unisa.ui;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

public class UiUtility {
    /**
     * Formattatore per le date e ore
     */
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    /**
     * Carica uno degli FXML esistenti collegando il relativo controller.
     * @param controller Il controller da collegare all'FXML.
     * @param nome Il nome del file FXML da caricare.
     * @return Il nodo radice del FXML caricato.
     * @throws IllegalStateException se si verifica un errore durante il caricamento
     */
    public static Parent load(Object controller, String nome) {
        FXMLLoader loader = new FXMLLoader(UiUtility.class.getResource("/fxml/" + nome));
        loader.setController(controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Errore nel caricamento di " + nome, e);
        }
    }

    
	/**
	 * Crea una colonna per una {@link TableView} che mostra una stringa.
	 * @param column La colonna da configurare.
	 * @param valore La funzione che restituisce la stringa da mostrare.
	 * @param <T> Il tipo di oggetto nella tabella.
	 */
	public static <T> void colonna(TableColumn<T, String> column, Function<T, String> valore) {
		column.setCellValueFactory(c -> new ReadOnlyStringWrapper(valore.apply(c.getValue())));
	}

    /**
     * Crea una colonna per una {@link TableView} che mostra un menu di azioni.
     * @param column La colonna da configurare.
     * @param modifica La funzione da eseguire quando viene selezionata l'opzione "Modifica".
     * @param elimina La funzione da eseguire quando viene selezionata l'opzione "Elimina".
     * @param <T> Il tipo di oggetto nella tabella.
     */
    public static <T> void azioni(TableColumn<T, Void> column, Consumer<T> modifica, Consumer<T> elimina) {
        column.setSortable(false);
        column.setResizable(false);
        column.setMinWidth(70);
        column.setMaxWidth(70);
        column.setPrefWidth(70);

        column.setCellFactory(c -> new TableCell<T, Void>() {
            private final Button button = new Button("•••");
            private final MenuItem edit = new MenuItem("Modifica");
            private final MenuItem delete = new MenuItem("Elimina");
            private final ContextMenu menu = new ContextMenu(edit, delete);

            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                menu.getStyleClass().add("action-menu");
                button.getStyleClass().addAll("quiet", "action-button");
                button.setAccessibleText("Azioni per questa riga");

                button.setOnAction(e -> {
                    if (menu.isShowing()) {
                        menu.hide();
                    } else if (riga() != null) {
                        menu.show(button, Side.BOTTOM, 0, 0);
                    }
                });

                edit.setOnAction(e -> esegui(modifica));
                delete.setOnAction(e -> esegui(elimina));
            }

            private T riga() {
                int i = getIndex();
                return isEmpty() || i < 0 || i >= getTableView().getItems().size()
                    ? null
                    : getTableView().getItems().get(i);
            }

            private void esegui(Consumer<T> azione) {
                T item = riga();
                menu.hide();
                if (item != null && azione != null) {
                    azione.accept(item);
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                menu.hide();
                setGraphic(empty ? null : button);
            }
        });
    }
}