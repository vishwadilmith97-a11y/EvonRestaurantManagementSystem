package lk.ijse.evon.evonrestaurentmanagementsystem.services;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;

import java.util.function.Function;

// Makes a normal ComboBox searchable: the user types in the box and the list
// shows only the items that match. Keep ALL the items in the master list
// (add / remove there, not in the ComboBox) and call install() once.
public final class SearchableComboBox {

    private SearchableComboBox() {
    }

    // display    = text shown in the box for the selected item, e.g. "3 - Kasun Perera"
    // searchText = everything that should be searchable for an item (id, name, phone ...)
    // fallback   = item picked when the box is left empty (null = stay empty)
    public static <T> void install(ComboBox<T> combo, ObservableList<T> master,
                                   Function<T, String> display, Function<T, String> searchText,
                                   String prompt, T fallback) {
        FilteredList<T> filtered = new FilteredList<>(master, t -> true);
        TextField editor = combo.getEditor();

        combo.setEditable(true);
        combo.setItems(filtered);
        combo.setPromptText(prompt);
        editor.setPromptText(prompt);
        combo.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : display.apply(item);
            }

            @Override
            public T fromString(String text) {
                if (text == null) {
                    return null;
                }
                String s = text.trim();
                for (T item : master) {
                    if (display.apply(item).equalsIgnoreCase(s)) {
                        return item;
                    }
                }
                return null;
            }
        });

        // typing -> filter the list
        editor.textProperty().addListener((obs, oldText, newText) -> {
            T value = combo.getValue();
            if (value != null && display.apply(value).equals(newText)) {
                return;   // the text is just the selected item, nothing to search
            }
            final String typed = newText == null ? "" : newText;
            final String q = typed.trim().toLowerCase();
            Platform.runLater(() -> {
                filtered.setPredicate(item -> q.isEmpty() || searchText.apply(item).toLowerCase().contains(q));
                if (!editor.getText().equals(typed)) {     // the ComboBox may wipe the text when the list changes
                    editor.setText(typed);
                    editor.positionCaret(typed.length());
                }
                if (editor.isFocused() && !q.isEmpty()) {
                    if (filtered.isEmpty()) {
                        combo.hide();
                    } else if (!combo.isShowing()) {
                        combo.show();
                    }
                }
            });
        });

        // an item was chosen -> show the full list again next time
        combo.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                Platform.runLater(() -> filtered.setPredicate(t -> true));
            }
        });

        // Enter -> pick the first match
        editor.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER && !filtered.isEmpty()) {
                T value = combo.getValue();
                if (value == null || !display.apply(value).equals(editor.getText())) {
                    combo.setValue(filtered.get(0));
                    combo.hide();
                    e.consume();
                }
            }
        });

        // leaving the box -> never keep half-typed text
        editor.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (!isFocused) {
                Platform.runLater(() -> {
                    T v = combo.getValue();
                    if (v == null && fallback != null) {
                        combo.setValue(fallback);
                        v = fallback;
                    }
                    editor.setText(v == null ? "" : display.apply(v));
                    filtered.setPredicate(t -> true);
                });
            }
        });
    }
}
