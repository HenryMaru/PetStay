package br.com.petstay.view;

import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;

import java.util.function.Function;

/**
 * Célula de tabela personalizada que exibe o valor como uma "etiqueta" colorida.
 * A cor é definida no CSS pela classe retornada (ex.: badge-reservada).
 */
public class BadgeCelula<T, V> extends TableCell<T, V> {

    private final Label etiqueta = new Label();
    private final Function<V, String> classeCss;

    public BadgeCelula(Function<V, String> classeCss) {
        this.classeCss = classeCss;
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    }

    /** Etiqueta para enums: a classe CSS é "badge-" + nome da constante. */
    public static <T, E extends Enum<E>> BadgeCelula<T, E> paraEnum() {
        return new BadgeCelula<>(valor -> "badge-" + valor.name().toLowerCase());
    }

    @Override
    protected void updateItem(V item, boolean vazio) {
        super.updateItem(item, vazio);
        if (vazio || item == null) {
            setGraphic(null);
            return;
        }
        etiqueta.setText(item.toString());
        etiqueta.getStyleClass().setAll("badge", classeCss.apply(item));
        setGraphic(etiqueta);
    }
}
