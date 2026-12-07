package br.com.petstay;

import br.com.petstay.persistencia.JPAUtil;
import br.com.petstay.service.DadosIniciaisService;
import br.com.petstay.util.Alertas;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Sessao;
import br.com.petstay.util.Telas;
import br.com.petstay.util.TratadorErros;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Locale;

/**
 * Ponto de entrada da aplicação JavaFX.
 */
public class App extends Application {

    public static final String TITULO = "PetStay - Pet Shop & Hotel para Cães";

    private static Stage palco;

    @Override
    public void start(Stage stage) {
        Locale.setDefault(Formatador.BRASIL);
        // Nenhuma exceção não tratada encerra a aplicação: o usuário é avisado e pode continuar
        Thread.currentThread().setUncaughtExceptionHandler((thread, erro) -> TratadorErros.tratarInesperado(erro));

        palco = stage;
        palco.setTitle(TITULO);
        Alertas.definirJanelaPrincipal(palco);

        try {
            JPAUtil.inicializar();
            new DadosIniciaisService().popularSeNecessario();
        } catch (RuntimeException e) {
            Alertas.erro("Não foi possível iniciar o banco de dados", e.getMessage()
                    + "\n\nVerifique se o arquivo " + JPAUtil.caminhoBanco() + " não está aberto em outro programa.");
            Platform.exit();
            return;
        }
        exibirLogin();
        palco.show();
    }

    @Override
    public void stop() {
        JPAUtil.fechar();
    }

    public static void exibirLogin() {
        Sessao.encerrar();
        trocarCena(Telas.carregar("Login.fxml").raiz(), 960, 640);
        palco.setMaximized(false);
        palco.centerOnScreen();
    }

    public static void exibirPrincipal() {
        // Usa até 1400x860, respeitando a área disponível da tela (notebooks menores)
        Rectangle2D area = Screen.getPrimary().getVisualBounds();
        trocarCena(Telas.carregar("Principal.fxml").raiz(),
                Math.min(1400, area.getWidth()), Math.min(860, area.getHeight()));
        palco.setMinWidth(1100);
        palco.setMinHeight(680);
        palco.centerOnScreen();
    }

    private static void trocarCena(Parent raiz, double largura, double altura) {
        Scene cena = new Scene(raiz, largura, altura);
        cena.getStylesheets().add(Telas.css());
        palco.setScene(cena);
    }

    public static Stage getPalco() {
        return palco;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
