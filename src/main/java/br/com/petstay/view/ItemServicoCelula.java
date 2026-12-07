package br.com.petstay.view;

import br.com.petstay.model.ItemReserva;
import br.com.petstay.util.Formatador;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.function.Consumer;

/**
 * Célula personalizada da lista de serviços da reserva, com subtotal e botão de remoção.
 */
public class ItemServicoCelula extends ListCell<ItemReserva> {

    private final Label descricao = new Label();
    private final Label subtotal = new Label();
    private final Button remover = new Button("Remover");
    private final HBox conteudo;

    public ItemServicoCelula(Consumer<ItemReserva> aoRemover) {
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        subtotal.getStyleClass().add("item-subtotal");
        remover.getStyleClass().addAll("botao-link", "perigo");
        remover.setOnAction(evento -> aoRemover.accept(getItem()));
        conteudo = new HBox(10, descricao, espaco, subtotal, remover);
        conteudo.getStyleClass().add("item-servico");
        // Não exige mais largura que a da lista (evita barra de rolagem horizontal)
        setPrefWidth(0);
        descricao.setMinWidth(0);
        subtotal.setMinWidth(Region.USE_PREF_SIZE);
        remover.setMinWidth(Region.USE_PREF_SIZE);
    }

    /** Versão somente leitura, sem botão de remoção. */
    public static ItemServicoCelula somenteLeitura() {
        ItemServicoCelula celula = new ItemServicoCelula(item -> { });
        celula.remover.setVisible(false);
        celula.remover.setManaged(false);
        return celula;
    }

    @Override
    protected void updateItem(ItemReserva item, boolean vazio) {
        super.updateItem(item, vazio);
        if (vazio || item == null) {
            setGraphic(null);
            return;
        }
        descricao.setText(item.getQuantidade() + "x " + item.getServico().getNome());
        setTooltip(new Tooltip(Formatador.moeda(item.getValorUnitario()) + " cada"));
        subtotal.setText(Formatador.moeda(item.getSubtotal()));
        setGraphic(conteudo);
    }
}
