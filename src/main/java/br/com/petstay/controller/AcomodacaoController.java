package br.com.petstay.controller;

import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.Porte;
import br.com.petstay.service.AcomodacaoService;
import br.com.petstay.service.CrudService;
import br.com.petstay.util.Conversor;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Mascaras;
import br.com.petstay.util.Tabelas;
import br.com.petstay.view.BadgeCelula;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.stream.Stream;

public class AcomodacaoController extends CrudController<Acomodacao> {

    @FXML
    private TextField txtIdentificacao;
    @FXML
    private ComboBox<Porte> cmbPorte;
    @FXML
    private TextField txtValorDiaria;
    @FXML
    private TextArea txtDescricao;
    @FXML
    private CheckBox chkAtiva;
    @FXML
    private TableColumn<Acomodacao, String> colIdentificacao;
    @FXML
    private TableColumn<Acomodacao, Porte> colPorte;
    @FXML
    private TableColumn<Acomodacao, BigDecimal> colDiaria;
    @FXML
    private TableColumn<Acomodacao, String> colAtiva;
    @FXML
    private TableColumn<Acomodacao, String> colDescricao;

    private final AcomodacaoService acomodacaoService = new AcomodacaoService();

    @Override
    protected CrudService<Acomodacao> servico() {
        return acomodacaoService;
    }

    @Override
    protected void configurarTabela() {
        Tabelas.texto(colIdentificacao, Acomodacao::getIdentificacao);
        Tabelas.formatada(colPorte, Acomodacao::getPorteMaximo, Porte::toString);
        Tabelas.formatada(colDiaria, Acomodacao::getValorDiaria, Formatador::moeda);
        Tabelas.texto(colAtiva, acomodacao -> acomodacao.isAtiva() ? "Ativo" : "Inativo");
        colAtiva.setCellFactory(coluna -> new BadgeCelula<>(texto -> "badge-" + texto.toLowerCase()));
        Tabelas.texto(colDescricao, Acomodacao::getDescricao);
    }

    @Override
    protected void configurarFormulario() {
        cmbPorte.getItems().setAll(Porte.values());
        Mascaras.decimal(txtValorDiaria);
    }

    @Override
    protected Stream<String> camposPesquisaveis(Acomodacao acomodacao) {
        return Stream.of(acomodacao.getIdentificacao(), acomodacao.getDescricao(), acomodacao.getPorteMaximo().toString());
    }

    @Override
    protected BooleanBinding formularioIncompleto() {
        return algumVazio(txtIdentificacao, cmbPorte, txtValorDiaria);
    }

    @Override
    protected void preencherFormulario(Acomodacao acomodacao) {
        txtIdentificacao.setText(acomodacao.getIdentificacao());
        cmbPorte.setValue(acomodacao.getPorteMaximo());
        txtValorDiaria.setText(Formatador.decimal(acomodacao.getValorDiaria()));
        txtDescricao.setText(acomodacao.getDescricao());
        chkAtiva.setSelected(acomodacao.isAtiva());
    }

    @Override
    protected void limparFormulario() {
        Stream.of(txtIdentificacao, txtValorDiaria, txtDescricao).forEach(campo -> campo.clear());
        cmbPorte.setValue(null);
        chkAtiva.setSelected(true);
        txtIdentificacao.requestFocus();
    }

    @Override
    protected Acomodacao montarEntidade(Acomodacao original) {
        Acomodacao acomodacao = new Acomodacao(txtIdentificacao.getText(), cmbPorte.getValue(),
                Conversor.decimal(txtValorDiaria.getText(), "Valor da diária"), txtDescricao.getText());
        acomodacao.setAtiva(chkAtiva.isSelected());
        if (original != null) {
            acomodacao.setId(original.getId());
        }
        return acomodacao;
    }

    @Override
    protected String nomeArquivoExportacao() {
        return "acomodacoes";
    }
}
