package view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Interfaz funcional auxiliar para simplificar DocumentListener en campos de texto Swing.
 */
@FunctionalInterface
public interface SimpleDocumentListener extends DocumentListener {

    void alCambiar(DocumentEvent e);

    @Override
    default void insertUpdate(DocumentEvent e) {
        alCambiar(e);
    }

    @Override
    default void removeUpdate(DocumentEvent e) {
        alCambiar(e);
    }

    @Override
    default void changedUpdate(DocumentEvent e) {
        alCambiar(e);
    }
}
