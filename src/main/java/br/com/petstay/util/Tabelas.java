package br.com.petstay.util;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

import java.util.function.Function;

/**
 * Configuração de colunas de TableView com lambdas, evitando repetição nos controllers.
 */
public final class Tabelas {

    private Tabelas() {
    }

    /** Coluna de texto simples. */
    public static <T> void texto(TableColumn<T, String> coluna, Function<T, String> valor) {
        coluna.setCellValueFactory(dados -> new ReadOnlyObjectWrapper<>(valor.apply(dados.getValue())));
    }

    /**
     * Coluna tipada (ordenação pelo valor real, ex.: datas e números) exibida com um formato.
     * O formato também é usado na exportação para CSV.
     */
    public static <T, V> void formatada(TableColumn<T, V> coluna, Function<T, V> valor, Function<V, String> formato) {
        coluna.setCellValueFactory(dados -> new ReadOnlyObjectWrapper<>(valor.apply(dados.getValue())));
        coluna.setUserData(formato);
        coluna.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(V item, boolean vazio) {
                super.updateItem(item, vazio);
                setText(vazio || item == null ? null : formato.apply(item));
            }
        });
    }
}
