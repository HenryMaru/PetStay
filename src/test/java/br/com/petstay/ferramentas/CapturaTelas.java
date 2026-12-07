package br.com.petstay.ferramentas;

import br.com.petstay.App;
import br.com.petstay.controller.ReservaFormController;
import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Servico;
import br.com.petstay.model.Tutor;
import br.com.petstay.service.AutenticacaoService;
import br.com.petstay.service.TutorService;
import br.com.petstay.service.ValidacaoException;
import br.com.petstay.util.Alertas;
import br.com.petstay.util.Sessao;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import javafx.stage.Window;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/**
 * Ferramenta de documentação (não faz parte da aplicação): abre o sistema com um
 * banco temporário, navega pelas telas e salva as imagens usadas no README.
 * Uso: executar a classe com o diretório de saída como argumento.
 */
public final class CapturaTelas {

    private static Path saida;

    public static void main(String[] args) throws Exception {
        saida = Path.of(args.length > 0 ? args[0] : "docs/imagens");
        Files.createDirectories(saida);
        Path banco = Files.createTempFile("petstay-captura", ".db");
        System.setProperty("petstay.db", banco.toString());

        Platform.startup(() -> { });
        Stage[] palco = new Stage[1];
        noFx(() -> {
            palco[0] = new Stage();
            new App().start(palco[0]);
        });
        esperar(900);
        noFx(() -> {
            ((TextField) palco[0].getScene().lookup("#txtLogin")).setText("admin");
            ((PasswordField) palco[0].getScene().lookup("#txtSenha")).setText("admin123");
        });
        capturar(palco[0].getScene(), "tela-login.png");

        noFx(() -> {
            Sessao.iniciar(new AutenticacaoService().autenticar("admin", "admin123"));
            App.exibirPrincipal();
        });
        esperar(900);
        capturar(palco[0].getScene(), "painel.png");

        navegar(palco[0], "RESERVAS");
        selecionarLinha(palco[0], item -> item.toString().contains("Thor"));
        capturar(palco[0].getScene(), "reservas.png");

        navegar(palco[0], "AGENDA");
        capturar(palco[0].getScene(), "agenda.png");

        navegar(palco[0], "TUTORES");
        selecionarLinha(palco[0], item -> ((Tutor) item).getNome().startsWith("Ana"));
        capturar(palco[0].getScene(), "tutores.png");

        navegar(palco[0], "PETS");
        selecionarLinha(palco[0], item -> ((Pet) item).getNome().equals("Thor"));
        capturar(palco[0].getScene(), "pets.png");

        navegar(palco[0], "SERVICOS");
        capturar(palco[0].getScene(), "servicos.png");

        navegar(palco[0], "ACOMODACOES");
        capturar(palco[0].getScene(), "acomodacoes.png");

        capturarFormularioReserva(palco[0]);
        capturarAlertaValidacao();

        noFx(Platform::exit);
        Files.deleteIfExists(banco);
        System.exit(0);
    }

    private static void navegar(Stage palco, String tela) throws Exception {
        noFx(() -> palco.getScene().getRoot().lookupAll(".botao-menu").stream()
                .map(ToggleButton.class::cast)
                .filter(botao -> tela.equals(botao.getUserData()))
                .findFirst().orElseThrow().fire());
        esperar(700);
    }

    @SuppressWarnings("unchecked")
    private static void selecionarLinha(Stage palco, Predicate<Object> criterio) throws Exception {
        noFx(() -> {
            TableView<Object> tabela = (TableView<Object>) palco.getScene().lookup("#tabela");
            tabela.getItems().stream().filter(criterio).findFirst().ifPresent(item -> tabela.getSelectionModel().select(item));
        });
        esperar(400);
    }

    @SuppressWarnings("unchecked")
    private static void capturarFormularioReserva(Stage palco) throws Exception {
        Platform.runLater(() -> ReservaFormController.abrir(null, palco));
        esperar(900);
        Scene formulario = Window.getWindows().stream()
                .filter(janela -> janela != palco && janela.getScene() != null && janela.getScene().lookup("#cmbPet") != null)
                .findFirst().orElseThrow().getScene();
        noFx(() -> {
            ComboBox<Pet> pets = (ComboBox<Pet>) formulario.lookup("#cmbPet");
            pets.setValue(pets.getItems().stream().filter(p -> p.getNome().equals("Mel")).findFirst().orElseThrow());
            ((DatePicker) formulario.lookup("#dpEntrada")).setValue(LocalDate.now().plusDays(2));
            ((DatePicker) formulario.lookup("#dpSaida")).setValue(LocalDate.now().plusDays(6));
            ComboBox<Acomodacao> acomodacoes = (ComboBox<Acomodacao>) formulario.lookup("#cmbAcomodacao");
            acomodacoes.setValue(acomodacoes.getItems().get(0));
            ((javafx.scene.control.TextArea) formulario.lookup("#txtObservacoes"))
                    .setText("Ração própria 2x ao dia. Tem medo de trovão.");
            adicionarServico(formulario, "Banho", 1);
            adicionarServico(formulario, "Passeio", 3);
        });
        esperar(500);
        capturar(formulario, "reserva-formulario.png");
        noFx(() -> ((Stage) formulario.getWindow()).close());
        esperar(300);
    }

    @SuppressWarnings("unchecked")
    private static void adicionarServico(Scene cena, String nome, int quantidade) {
        ComboBox<Servico> servicos = (ComboBox<Servico>) cena.lookup("#cmbServico");
        servicos.setValue(servicos.getItems().stream().filter(s -> s.getNome().equals(nome)).findFirst().orElseThrow());
        ((Spinner<Integer>) cena.lookup("#spnQuantidade")).getValueFactory().setValue(quantidade);
        ((Button) cena.lookup("#btnAdicionarServico")).fire();
    }

    private static void capturarAlertaValidacao() throws Exception {
        String mensagem;
        try {
            new TutorService().salvar(new Tutor("Jo", "111.111.111-11", "(51) 1234", "email-invalido", null));
            mensagem = "";
        } catch (ValidacaoException e) {
            mensagem = e.getMessage();
        }
        String texto = mensagem;
        Alert[] alerta = new Alert[1];
        noFx(() -> {
            alerta[0] = Alertas.criar(Alert.AlertType.WARNING, "Atenção", "Verifique os dados informados", texto);
            alerta[0].show();
        });
        esperar(600);
        capturar(alerta[0].getDialogPane().getScene(), "validacao.png");
        noFx(() -> alerta[0].close());
    }

    private static void capturar(Scene cena, String arquivo) throws Exception {
        noFx(() -> {
            try {
                Node raiz = cena.getRoot();
                File destino = saida.resolve(arquivo).toFile();
                ImageIO.write(SwingFXUtils.fromFXImage(raiz.snapshot(null, null), null), "png", destino);
                System.out.println("Capturada: " + destino);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
    }

    private static void noFx(Runnable acao) throws Exception {
        CountDownLatch concluido = new CountDownLatch(1);
        Throwable[] erro = new Throwable[1];
        Platform.runLater(() -> {
            try {
                acao.run();
            } catch (Throwable t) {
                erro[0] = t;
            } finally {
                concluido.countDown();
            }
        });
        if (!concluido.await(20, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Tempo esgotado aguardando a interface");
        }
        if (erro[0] != null) {
            throw new IllegalStateException(erro[0]);
        }
    }

    private static void esperar(long milissegundos) throws InterruptedException {
        Thread.sleep(milissegundos);
    }
}
