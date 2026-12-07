package br.com.petstay.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/**
 * Mensagens padronizadas de sucesso, aviso, erro e confirmação.
 */
public final class Alertas {

    private static Window janelaPrincipal;

    private Alertas() {
    }

    public static void definirJanelaPrincipal(Window janela) {
        janelaPrincipal = janela;
    }

    public static void sucesso(String mensagem) {
        exibir(Alert.AlertType.INFORMATION, "Sucesso", "Operação concluída", mensagem);
    }

    public static void aviso(String titulo, String mensagem) {
        exibir(Alert.AlertType.WARNING, "Atenção", titulo, mensagem);
    }

    public static void erro(String titulo, String mensagem) {
        exibir(Alert.AlertType.ERROR, "Erro", titulo, mensagem);
    }

    public static boolean confirmar(String titulo, String mensagem) {
        ButtonType sim = new ButtonType("Sim", ButtonBar.ButtonData.YES);
        ButtonType nao = new ButtonType("Não", ButtonBar.ButtonData.NO);
        Alert alerta = criar(Alert.AlertType.CONFIRMATION, "Confirmação", titulo, mensagem);
        alerta.getButtonTypes().setAll(sim, nao);
        return alerta.showAndWait().filter(sim::equals).isPresent();
    }

    public static Alert criar(Alert.AlertType tipo, String tituloJanela, String cabecalho, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(tituloJanela);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(mensagem);
        alerta.getDialogPane().getStylesheets().add(Telas.css());
        alerta.getDialogPane().getStyleClass().add("alerta");
        if (janelaPrincipal != null && janelaPrincipal.isShowing()) {
            alerta.initOwner(janelaPrincipal);
        }
        return alerta;
    }

    private static void exibir(Alert.AlertType tipo, String tituloJanela, String cabecalho, String mensagem) {
        criar(tipo, tituloJanela, cabecalho, mensagem).showAndWait();
    }
}
