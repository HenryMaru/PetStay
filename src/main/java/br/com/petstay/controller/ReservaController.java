package br.com.petstay.controller;

import br.com.petstay.model.ItemReserva;
import br.com.petstay.model.Reserva;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.service.ReservaService;
import br.com.petstay.util.Alertas;
import br.com.petstay.util.ExportadorCsv;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Sessao;
import br.com.petstay.util.Tabelas;
import br.com.petstay.util.Texto;
import br.com.petstay.util.TratadorErros;
import br.com.petstay.view.BadgeCelula;
import br.com.petstay.view.ItemServicoCelula;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Listagem e acompanhamento das reservas do hotel (check-in, check-out e cancelamento).
 */
public class ReservaController {

    @FXML
    private TableView<Reserva> tabela;
    @FXML
    private TableColumn<Reserva, Long> colCodigo;
    @FXML
    private TableColumn<Reserva, String> colPet;
    @FXML
    private TableColumn<Reserva, String> colTutor;
    @FXML
    private TableColumn<Reserva, String> colAcomodacao;
    @FXML
    private TableColumn<Reserva, LocalDate> colEntrada;
    @FXML
    private TableColumn<Reserva, LocalDate> colSaida;
    @FXML
    private TableColumn<Reserva, BigDecimal> colTotal;
    @FXML
    private TableColumn<Reserva, StatusReserva> colStatus;
    @FXML
    private TextField campoPesquisa;
    @FXML
    private ComboBox<StatusReserva> cmbFiltroStatus;
    @FXML
    private DatePicker dpFiltroInicio;
    @FXML
    private DatePicker dpFiltroFim;
    @FXML
    private Label lblTotalRegistros;
    @FXML
    private Label lblValorTotal;
    @FXML
    private Label lblDetalheTitulo;
    @FXML
    private Label lblDetalheTutor;
    @FXML
    private Label lblDetalheTelefone;
    @FXML
    private Label lblDetalhePeriodo;
    @FXML
    private Label lblDetalheHospedagem;
    @FXML
    private Label lblDetalheCheckIn;
    @FXML
    private Label lblDetalheCheckOut;
    @FXML
    private Label lblDetalheTotal;
    @FXML
    private ListView<ItemReserva> listaServicos;
    @FXML
    private TextArea txtDetalheObservacoes;
    @FXML
    private Button btnCheckIn;
    @FXML
    private Button btnCheckOut;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnExcluir;

    private final ReservaService reservaService = new ReservaService();
    private final ObservableList<Reserva> reservas = FXCollections.observableArrayList();
    private final FilteredList<Reserva> reservasFiltradas = new FilteredList<>(reservas, reserva -> true);

    @FXML
    private void initialize() {
        configurarColunas();
        configurarFiltros();
        configurarDetalhes();
        configurarBotoes();
        carregar();
    }

    private void configurarColunas() {
        Tabelas.formatada(colCodigo, Reserva::getId, String::valueOf);
        Tabelas.texto(colPet, reserva -> reserva.getPet().getNome());
        Tabelas.texto(colTutor, reserva -> reserva.getPet().getTutor().getNome());
        Tabelas.texto(colAcomodacao, reserva -> reserva.getAcomodacao().getIdentificacao());
        Tabelas.formatada(colEntrada, Reserva::getDataEntrada, Formatador::data);
        Tabelas.formatada(colSaida, Reserva::getDataSaida, Formatador::data);
        Tabelas.formatada(colTotal, Reserva::getValorTotal, Formatador::moeda);
        Tabelas.formatada(colStatus, Reserva::getStatus, StatusReserva::toString);
        colStatus.setCellFactory(coluna -> BadgeCelula.paraEnum());

        SortedList<Reserva> ordenadas = new SortedList<>(reservasFiltradas);
        ordenadas.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenadas);
    }

    private void configurarFiltros() {
        cmbFiltroStatus.getItems().setAll(StatusReserva.values());
        campoPesquisa.textProperty().addListener((obs, antigo, novo) -> aplicarFiltros());
        cmbFiltroStatus.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltros());
        dpFiltroInicio.valueProperty().addListener((obs, antiga, nova) -> aplicarFiltros());
        dpFiltroFim.valueProperty().addListener((obs, antiga, nova) -> aplicarFiltros());

        lblTotalRegistros.textProperty().bind(Bindings.createStringBinding(
                () -> reservasFiltradas.size() + " de " + reservas.size() + " reserva(s)", reservasFiltradas, reservas));
        // Total calculado das reservas visíveis, desconsiderando as canceladas
        lblValorTotal.textProperty().bind(Bindings.createStringBinding(() -> Formatador.moeda(
                ReservaService.somarTotal(reservasFiltradas.stream()
                        .filter(reserva -> reserva.getStatus() != StatusReserva.CANCELADA)
                        .toList())), reservasFiltradas));
    }

    private void aplicarFiltros() {
        String termo = Texto.normalizar(campoPesquisa.getText());
        StatusReserva status = cmbFiltroStatus.getValue();
        LocalDate inicio = dpFiltroInicio.getValue();
        LocalDate fim = dpFiltroFim.getValue();

        Predicate<Reserva> pesquisa = reserva -> termo.isEmpty() || Stream.of(
                        reserva.getPet().getNome(), reserva.getPet().getTutor().getNome(),
                        reserva.getAcomodacao().getIdentificacao(), String.valueOf(reserva.getId()))
                .anyMatch(campo -> Texto.contem(campo, termo));
        Predicate<Reserva> porStatus = reserva -> status == null || reserva.getStatus() == status;
        // Reservas cujo período tem algum dia dentro do intervalo filtrado
        Predicate<Reserva> porPeriodo = reserva -> (inicio == null || !reserva.getDataSaida().isBefore(inicio))
                && (fim == null || !reserva.getDataEntrada().isAfter(fim));

        reservasFiltradas.setPredicate(pesquisa.and(porStatus).and(porPeriodo));
    }

    private void configurarDetalhes() {
        listaServicos.setCellFactory(lista -> ItemServicoCelula.somenteLeitura());
        listaServicos.setPlaceholder(new Label("Nenhum serviço adicional."));
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, anterior, reserva) -> exibirDetalhes(reserva));
        exibirDetalhes(null);
    }

    private void exibirDetalhes(Reserva reserva) {
        if (reserva == null) {
            lblDetalheTitulo.setText("Selecione uma reserva");
            Stream.of(lblDetalheTutor, lblDetalheTelefone, lblDetalhePeriodo, lblDetalheHospedagem,
                    lblDetalheCheckIn, lblDetalheCheckOut, lblDetalheTotal).forEach(label -> label.setText("-"));
            listaServicos.getItems().clear();
            txtDetalheObservacoes.clear();
            return;
        }
        lblDetalheTitulo.setText("Reserva nº " + reserva.getId() + " - " + reserva.getPet().getNome());
        lblDetalheTutor.setText(reserva.getPet().getTutor().getNome());
        lblDetalheTelefone.setText(reserva.getPet().getTutor().getTelefone());
        lblDetalhePeriodo.setText(Formatador.data(reserva.getDataEntrada()) + " a " + Formatador.data(reserva.getDataSaida())
                + " (" + reserva.getQuantidadeDiarias() + " diárias)");
        lblDetalheHospedagem.setText(reserva.getAcomodacao().getIdentificacao() + " • "
                + Formatador.moeda(reserva.getValorDiaria()) + "/dia = " + Formatador.moeda(reserva.getValorHospedagem()));
        lblDetalheCheckIn.setText(textoOuTraco(Formatador.dataHora(reserva.getDataCheckIn())));
        lblDetalheCheckOut.setText(textoOuTraco(Formatador.dataHora(reserva.getDataCheckOut())));
        lblDetalheTotal.setText(Formatador.moeda(reserva.getValorTotal()));
        listaServicos.getItems().setAll(reserva.getItens());
        txtDetalheObservacoes.setText(reserva.getObservacoes());
    }

    private static String textoOuTraco(String texto) {
        return texto == null || texto.isBlank() ? "-" : texto;
    }

    private void configurarBotoes() {
        ReadOnlyObjectProperty<Reserva> selecionada = tabela.getSelectionModel().selectedItemProperty();
        btnCheckIn.disableProperty().bind(desabilitarQuando(selecionada, reserva -> reserva.getStatus() != StatusReserva.RESERVADA));
        btnCancelar.disableProperty().bind(desabilitarQuando(selecionada, reserva -> reserva.getStatus() != StatusReserva.RESERVADA));
        btnCheckOut.disableProperty().bind(desabilitarQuando(selecionada, reserva -> reserva.getStatus() != StatusReserva.EM_ANDAMENTO));
        btnEditar.disableProperty().bind(desabilitarQuando(selecionada, reserva -> !reserva.getStatus().ocupaAcomodacao()));
        btnExcluir.disableProperty().bind(desabilitarQuando(selecionada,
                reserva -> !Sessao.isAdministrador() || reserva.getStatus() == StatusReserva.EM_ANDAMENTO));
    }

    /** Desabilita quando não há seleção ou quando a reserva selecionada atende à condição. */
    private static BooleanBinding desabilitarQuando(ReadOnlyObjectProperty<Reserva> selecionada, Predicate<Reserva> condicao) {
        return Bindings.createBooleanBinding(() -> selecionada.get() == null || condicao.test(selecionada.get()), selecionada);
    }

    private void carregar() {
        TratadorErros.executar(() -> reservas.setAll(reservaService.listarTodas()));
    }

    private Reserva selecionada() {
        return tabela.getSelectionModel().getSelectedItem();
    }

    @FXML
    private void novaReserva() {
        abrirFormulario(null);
    }

    @FXML
    private void editarReserva() {
        abrirFormulario(selecionada());
    }

    private void abrirFormulario(Reserva reserva) {
        ReservaFormController.abrir(reserva, tabela.getScene().getWindow()).ifPresent(salva -> {
            atualizarNaLista(salva);
            Alertas.sucesso(reserva == null
                    ? "Reserva nº " + salva.getId() + " criada para " + salva.getPet().getNome() + ".\nTotal: " + Formatador.moeda(salva.getValorTotal())
                    : "Reserva nº " + salva.getId() + " atualizada com sucesso.");
        });
    }

    @FXML
    private void checkIn() {
        executarAcao("Confirmar check-in", reserva -> "Registrar a entrada de " + reserva.getPet().getNome()
                + " na " + reserva.getAcomodacao().getIdentificacao() + "?", reservaService::realizarCheckIn, "Check-in realizado.");
    }

    @FXML
    private void checkOut() {
        executarAcao("Confirmar check-out", reserva -> "Registrar a saída de " + reserva.getPet().getNome()
                        + "?\n\nValor total a cobrar: " + Formatador.moeda(reserva.getValorTotal()),
                reservaService::realizarCheckOut, "Check-out realizado. Hospedagem finalizada.");
    }

    @FXML
    private void cancelarReserva() {
        executarAcao("Cancelar reserva", reserva -> "Cancelar a reserva nº " + reserva.getId() + " de "
                + reserva.getPet().getNome() + "?", reservaService::cancelar, "Reserva cancelada.");
    }

    @FXML
    private void excluirReserva() {
        Reserva reserva = selecionada();
        if (reserva == null || !Alertas.confirmar("Excluir reserva", "Excluir definitivamente a reserva nº "
                + reserva.getId() + " e seus serviços?\nEsta ação não pode ser desfeita.")) {
            return;
        }
        if (TratadorErros.executar(() -> reservaService.excluir(reserva))) {
            reservas.remove(reserva);
            Alertas.sucesso("Reserva excluída.");
        }
    }

    private void executarAcao(String titulo, Function<Reserva, String> pergunta,
                              Consumer<Reserva> acao, String mensagemSucesso) {
        Reserva reserva = selecionada();
        if (reserva == null || !Alertas.confirmar(titulo, pergunta.apply(reserva))) {
            return;
        }
        boolean sucesso = TratadorErros.executar(() -> {
            acao.accept(reserva);
            atualizarNaLista(reservaService.recarregar(reserva));
        });
        if (sucesso) {
            Alertas.sucesso(mensagemSucesso);
        }
    }

    /** Substitui a reserva na lista observável e a mantém selecionada. */
    private void atualizarNaLista(Reserva atualizada) {
        IntStream.range(0, reservas.size())
                .filter(i -> Objects.equals(reservas.get(i).getId(), atualizada.getId()))
                .findFirst()
                .ifPresentOrElse(i -> reservas.set(i, atualizada), () -> reservas.add(0, atualizada));
        tabela.getSelectionModel().select(atualizada);
        tabela.scrollTo(atualizada);
    }

    @FXML
    private void limparFiltros() {
        campoPesquisa.clear();
        cmbFiltroStatus.setValue(null);
        dpFiltroInicio.setValue(null);
        dpFiltroFim.setValue(null);
    }

    @FXML
    private void exportarCsv() {
        ExportadorCsv.exportarComDialogo(tabela, "reservas", tabela.getScene().getWindow())
                .ifPresent(arquivo -> Alertas.sucesso(tabela.getItems().size()
                        + " reserva(s) exportada(s) para:\n" + arquivo.toAbsolutePath()));
    }

}
