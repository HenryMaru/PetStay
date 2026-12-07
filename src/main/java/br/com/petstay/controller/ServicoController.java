package br.com.petstay.controller;

import br.com.petstay.model.Servico;
import br.com.petstay.service.CrudService;
import br.com.petstay.service.ServicoService;
import br.com.petstay.util.Conversor;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Mascaras;
import br.com.petstay.util.Tabelas;
import br.com.petstay.view.BadgeCelula;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.util.stream.Stream;

public class ServicoController extends CrudController<Servico> {

    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtPreco;
    @FXML
    private TextField txtDuracao;
    @FXML
    private TextArea txtDescricao;
    @FXML
    private CheckBox chkAtivo;
    @FXML
    private TableColumn<Servico, String> colNome;
    @FXML
    private TableColumn<Servico, BigDecimal> colPreco;
    @FXML
    private TableColumn<Servico, Integer> colDuracao;
    @FXML
    private TableColumn<Servico, String> colAtivo;
    @FXML
    private TableColumn<Servico, String> colDescricao;

    private final ServicoService servicoService = new ServicoService();

    @Override
    protected CrudService<Servico> servico() {
        return servicoService;
    }

    @Override
    protected void configurarTabela() {
        Tabelas.texto(colNome, Servico::getNome);
        Tabelas.formatada(colPreco, Servico::getPreco, Formatador::moeda);
        Tabelas.formatada(colDuracao, Servico::getDuracaoMinutos, minutos -> minutos + " min");
        Tabelas.texto(colAtivo, servico -> servico.isAtivo() ? "Ativo" : "Inativo");
        colAtivo.setCellFactory(coluna -> new BadgeCelula<>(texto -> "badge-" + texto.toLowerCase()));
        Tabelas.texto(colDescricao, Servico::getDescricao);
    }

    @Override
    protected void configurarFormulario() {
        Mascaras.decimal(txtPreco);
        Mascaras.inteiro(txtDuracao);
    }

    @Override
    protected Stream<String> camposPesquisaveis(Servico servico) {
        return Stream.of(servico.getNome(), servico.getDescricao());
    }

    @Override
    protected BooleanBinding formularioIncompleto() {
        return algumVazio(txtNome, txtPreco, txtDuracao);
    }

    @Override
    protected void preencherFormulario(Servico servico) {
        txtNome.setText(servico.getNome());
        txtPreco.setText(Formatador.decimal(servico.getPreco()));
        txtDuracao.setText(String.valueOf(servico.getDuracaoMinutos()));
        txtDescricao.setText(servico.getDescricao());
        chkAtivo.setSelected(servico.isAtivo());
    }

    @Override
    protected void limparFormulario() {
        Stream.of(txtNome, txtPreco, txtDuracao, txtDescricao).forEach(campo -> campo.clear());
        chkAtivo.setSelected(true);
        txtNome.requestFocus();
    }

    @Override
    protected Servico montarEntidade(Servico original) {
        Servico servico = new Servico(txtNome.getText(), txtDescricao.getText(),
                Conversor.decimal(txtPreco.getText(), "Preço"), Conversor.inteiro(txtDuracao.getText(), "Duração"));
        servico.setAtivo(chkAtivo.isSelected());
        if (original != null) {
            servico.setId(original.getId());
        }
        return servico;
    }

    @Override
    protected String nomeArquivoExportacao() {
        return "servicos";
    }
}
