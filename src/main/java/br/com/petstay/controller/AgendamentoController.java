package br.com.petstay.controller;

import br.com.petstay.model.Agendamento;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Servico;
import br.com.petstay.model.StatusAgendamento;
import br.com.petstay.service.AgendamentoService;
import br.com.petstay.service.CrudService;
import br.com.petstay.service.PetService;
import br.com.petstay.service.ServicoService;
import br.com.petstay.util.Alertas;
import br.com.petstay.util.Conversor;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Tabelas;
import br.com.petstay.util.TratadorErros;
import br.com.petstay.view.BadgeCelula;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class AgendamentoController extends CrudController<Agendamento> {

    @FXML
    private ComboBox<Pet> cmbPet;
    @FXML
    private ComboBox<Servico> cmbServico;
    @FXML
    private DatePicker dpData;
    @FXML
    private ComboBox<LocalTime> cmbHorario;
    @FXML
    private TextArea txtObservacoes;
    @FXML
    private Label lblValor;
    @FXML
    private DatePicker dpFiltroData;
    @FXML
    private ComboBox<StatusAgendamento> cmbFiltroStatus;
    @FXML
    private Label lblTotalValor;
    @FXML
    private Button btnConcluir;
    @FXML
    private Button btnCancelarAgendamento;
    @FXML
    private TableColumn<Agendamento, LocalDateTime> colDataHora;
    @FXML
    private TableColumn<Agendamento, String> colPet;
    @FXML
    private TableColumn<Agendamento, String> colTutor;
    @FXML
    private TableColumn<Agendamento, String> colServico;
    @FXML
    private TableColumn<Agendamento, BigDecimal> colValor;
    @FXML
    private TableColumn<Agendamento, StatusAgendamento> colStatus;

    private final AgendamentoService agendamentoService = new AgendamentoService();
    private final PetService petService = new PetService();
    private final ServicoService servicoService = new ServicoService();

    @Override
    protected CrudService<Agendamento> servico() {
        return agendamentoService;
    }

    @Override
    protected void configurarTabela() {
        Tabelas.formatada(colDataHora, Agendamento::getDataHora, Formatador::dataHora);
        Tabelas.texto(colPet, agendamento -> agendamento.getPet().getNome());
        Tabelas.texto(colTutor, agendamento -> agendamento.getPet().getTutor().getNome());
        Tabelas.texto(colServico, agendamento -> agendamento.getServico().getNome());
        Tabelas.formatada(colValor, Agendamento::getValor, Formatador::moeda);
        Tabelas.formatada(colStatus, Agendamento::getStatus, StatusAgendamento::toString);
        colStatus.setCellFactory(coluna -> BadgeCelula.paraEnum());
    }

    @Override
    protected void configurarFormulario() {
        TratadorErros.executar(() -> {
            cmbPet.getItems().setAll(petService.listarTodos().stream()
                    .sorted(Comparator.comparing(Pet::getNome))
                    .toList());
            cmbServico.getItems().setAll(servicoService.listarAtivos());
        });
        cmbHorario.getItems().setAll(AgendamentoService.horariosDisponiveis());
        dpData.setValue(LocalDate.now());

        // Valor exibido acompanha o serviço selecionado
        lblValor.textProperty().bind(Bindings.createStringBinding(
                () -> cmbServico.getValue() == null ? "-" : Formatador.moeda(cmbServico.getValue().getPreco()),
                cmbServico.valueProperty()));

        // Soma dos atendimentos listados (cancelados não entram no total)
        lblTotalValor.textProperty().bind(Bindings.createStringBinding(() -> "•  Total: " + Formatador.moeda(
                registrosFiltrados.stream()
                        .filter(agendamento -> agendamento.getStatus() != StatusAgendamento.CANCELADO)
                        .map(Agendamento::getValor)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)), registrosFiltrados));

        BooleanBinding semAgendamentoAberto = Bindings.createBooleanBinding(
                () -> emEdicao.get() == null || emEdicao.get().getStatus() != StatusAgendamento.AGENDADO, emEdicao);
        btnConcluir.disableProperty().bind(semAgendamentoAberto);
        btnCancelarAgendamento.disableProperty().bind(semAgendamentoAberto);
        btnSalvar.textProperty().bind(Bindings.when(emEdicao.isNull()).then("Agendar").otherwise("Salvar alterações"));

        cmbFiltroStatus.getItems().setAll(StatusAgendamento.values());
        dpFiltroData.valueProperty().addListener((obs, antiga, nova) -> aplicarFiltros());
        cmbFiltroStatus.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltros());
    }

    @Override
    protected boolean atendeFiltrosAdicionais(Agendamento agendamento) {
        return (dpFiltroData.getValue() == null || agendamento.getDataHora().toLocalDate().equals(dpFiltroData.getValue()))
                && (cmbFiltroStatus.getValue() == null || agendamento.getStatus() == cmbFiltroStatus.getValue());
    }

    @Override
    protected Stream<String> camposPesquisaveis(Agendamento agendamento) {
        return Stream.of(agendamento.getPet().getNome(), agendamento.getPet().getTutor().getNome(),
                agendamento.getServico().getNome());
    }

    @Override
    protected BooleanBinding formularioIncompleto() {
        return algumVazio(cmbPet, cmbServico, dpData, cmbHorario);
    }

    @Override
    protected void preencherFormulario(Agendamento agendamento) {
        cmbPet.setValue(agendamento.getPet());
        cmbServico.setValue(agendamento.getServico());
        dpData.setValue(agendamento.getDataHora().toLocalDate());
        cmbHorario.setValue(agendamento.getDataHora().toLocalTime());
        txtObservacoes.setText(agendamento.getObservacoes());
    }

    @Override
    protected void limparFormulario() {
        cmbPet.setValue(null);
        cmbServico.setValue(null);
        dpData.setValue(LocalDate.now());
        cmbHorario.setValue(null);
        txtObservacoes.clear();
    }

    @Override
    protected Agendamento montarEntidade(Agendamento original) {
        Agendamento agendamento = new Agendamento();
        agendamento.setPet(cmbPet.getValue());
        agendamento.setServico(cmbServico.getValue());
        if (dpData.getValue() != null && cmbHorario.getValue() != null) {
            agendamento.setDataHora(LocalDateTime.of(dpData.getValue(), cmbHorario.getValue()));
        }
        agendamento.setObservacoes(Conversor.texto(txtObservacoes.getText()));
        if (original != null) {
            agendamento.setId(original.getId());
            agendamento.setStatus(original.getStatus());
            // Mantém o preço combinado se o serviço não mudou
            if (Objects.equals(original.getServico(), agendamento.getServico())) {
                agendamento.setValor(original.getValor());
            }
        }
        return agendamento;
    }

    @FXML
    private void concluir() {
        alterarStatus("Concluir o atendimento", "concluído", agendamentoService::concluir);
    }

    @FXML
    private void cancelarAgendamento() {
        alterarStatus("Cancelar o atendimento", "cancelado", agendamentoService::cancelar);
    }

    private void alterarStatus(String pergunta, String resultado, Consumer<Agendamento> acao) {
        Agendamento agendamento = emEdicao.get();
        if (agendamento == null || !Alertas.confirmar(pergunta, pergunta + " de " + agendamento.getPet().getNome()
                + " (" + agendamento.getServico().getNome() + ")?")) {
            return;
        }
        if (TratadorErros.executar(() -> acao.accept(agendamento))) {
            substituirOuAdicionar(agendamento);
            novo();
            Alertas.sucesso("Atendimento " + resultado + " com sucesso.");
        }
    }

    @FXML
    private void limparFiltros() {
        dpFiltroData.setValue(null);
        cmbFiltroStatus.setValue(null);
        campoPesquisa.clear();
    }

    @Override
    protected String nomeArquivoExportacao() {
        return "agenda-petshop";
    }
}
