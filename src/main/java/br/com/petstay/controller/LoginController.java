package br.com.petstay.controller;

import br.com.petstay.App;
import br.com.petstay.model.Usuario;
import br.com.petstay.service.AutenticacaoService;
import br.com.petstay.service.NegocioException;
import br.com.petstay.util.Sessao;
import br.com.petstay.util.TratadorErros;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class LoginController {

    @FXML
    private VBox cartao;
    @FXML
    private TextField txtLogin;
    @FXML
    private PasswordField txtSenha;
    @FXML
    private Label lblErro;
    @FXML
    private Button btnEntrar;

    private final AutenticacaoService autenticacaoService = new AutenticacaoService();

    @FXML
    private void initialize() {
        // O botão só fica habilitado quando usuário e senha foram informados
        btnEntrar.disableProperty().bind(txtLogin.textProperty().isEmpty().or(txtSenha.textProperty().isEmpty()));
        lblErro.visibleProperty().bind(lblErro.textProperty().isNotEmpty());
        lblErro.managedProperty().bind(lblErro.visibleProperty());
        txtLogin.textProperty().addListener((obs, antigo, novo) -> lblErro.setText(""));
        txtSenha.textProperty().addListener((obs, antigo, novo) -> lblErro.setText(""));

        FadeTransition entrada = new FadeTransition(Duration.millis(600), cartao);
        entrada.setFromValue(0);
        entrada.setToValue(1);
        entrada.play();
    }

    @FXML
    private void entrar() {
        try {
            Usuario usuario = autenticacaoService.autenticar(txtLogin.getText(), txtSenha.getText());
            Sessao.iniciar(usuario);
            App.exibirPrincipal();
        } catch (NegocioException e) {
            lblErro.setText(e.getMessage());
            txtSenha.clear();
            txtSenha.requestFocus();
            tremer();
        } catch (RuntimeException e) {
            TratadorErros.tratarInesperado(e);
        }
    }

    private void tremer() {
        TranslateTransition tremor = new TranslateTransition(Duration.millis(60), cartao);
        tremor.setFromX(0);
        tremor.setByX(10);
        tremor.setCycleCount(6);
        tremor.setAutoReverse(true);
        tremor.play();
    }
}
