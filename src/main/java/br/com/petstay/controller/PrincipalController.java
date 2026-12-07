package br.com.petstay.controller;

import br.com.petstay.App;
import br.com.petstay.persistencia.JPAUtil;
import br.com.petstay.util.Alertas;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Sessao;
import br.com.petstay.util.Telas;
import br.com.petstay.util.TratadorErros;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Janela principal: menu lateral e área de conteúdo onde as telas são carregadas.
 */
public class PrincipalController {

    /** Telas acessíveis pelo menu. As marcadas como restritas exigem perfil administrador. */
    public enum Tela {
        PAINEL("Dashboard.fxml", "Painel", false),
        RESERVAS("Reservas.fxml", "Hotel - Reservas", false),
        AGENDA("Agenda.fxml", "Agenda do Pet Shop", false),
        TUTORES("Tutores.fxml", "Tutores", false),
        PETS("Pets.fxml", "Pets", false),
        SERVICOS("Servicos.fxml", "Serviços", true),
        ACOMODACOES("Acomodacoes.fxml", "Acomodações", true);

        private final String arquivo;
        private final String titulo;
        private final boolean restrita;

        Tela(String arquivo, String titulo, boolean restrita) {
            this.arquivo = arquivo;
            this.titulo = titulo;
            this.restrita = restrita;
        }
    }

    @FXML
    private ToggleGroup grupoMenu;
    @FXML
    private ToggleButton btnPainel;
    @FXML
    private ToggleButton btnServicos;
    @FXML
    private ToggleButton btnAcomodacoes;
    @FXML
    private StackPane conteudo;
    @FXML
    private Label lblUsuario;
    @FXML
    private Label lblPerfil;
    @FXML
    private Label lblTelaAtual;
    @FXML
    private Label lblBanco;
    @FXML
    private Label lblData;

    @FXML
    private void initialize() {
        lblUsuario.setText(Sessao.getUsuario().getNome());
        lblPerfil.setText(Sessao.getUsuario().getPerfil().toString());
        lblBanco.setText("Banco de dados: " + JPAUtil.caminhoBanco());
        lblData.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", Formatador.BRASIL)));

        // Controle de permissões: atendentes não gerenciam preços de serviços e acomodações
        boolean administrador = Sessao.isAdministrador();
        for (ToggleButton botao : new ToggleButton[]{btnServicos, btnAcomodacoes}) {
            botao.setVisible(administrador);
            botao.setManaged(administrador);
        }

        // Mantém sempre um item do menu selecionado (evita "desmarcar" ao clicar novamente)
        grupoMenu.selectedToggleProperty().addListener((obs, anterior, atual) -> {
            if (atual == null && anterior != null) {
                anterior.setSelected(true);
            }
        });

        btnPainel.setSelected(true);
        abrir(Tela.PAINEL);
    }

    @FXML
    private void navegar(ActionEvent evento) {
        Toggle origem = (Toggle) evento.getSource();
        abrir(Tela.valueOf((String) origem.getUserData()));
    }

    public void abrir(Tela tela) {
        if (tela.restrita && !Sessao.isAdministrador()) {
            Alertas.aviso("Acesso restrito", "Somente administradores podem acessar " + tela.titulo + ".");
            return;
        }
        TratadorErros.executar(() -> {
            Parent raiz = Telas.carregar(tela.arquivo).raiz();
            conteudo.getChildren().setAll(raiz);
            lblTelaAtual.setText("PetStay  ›  " + tela.titulo);
            animarEntrada(raiz);
        });
    }

    private void animarEntrada(Node no) {
        FadeTransition transicao = new FadeTransition(Duration.millis(250), no);
        transicao.setFromValue(0.2);
        transicao.setToValue(1);
        transicao.play();
    }

    @FXML
    private void sair() {
        if (Alertas.confirmar("Sair do sistema", "Deseja encerrar a sessão de " + Sessao.getUsuario().getNome() + "?")) {
            App.exibirLogin();
        }
    }
}
