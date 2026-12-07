package br.com.petstay.controller;

import br.com.petstay.model.Agendamento;
import br.com.petstay.model.StatusReserva;
import br.com.petstay.service.DashboardService;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Sessao;
import br.com.petstay.util.TratadorErros;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

/**
 * Painel com indicadores, gráficos e a movimentação do dia.
 */
public class DashboardController {

    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMM/yy", Formatador.BRASIL);

    @FXML
    private Label lblSaudacao;
    @FXML
    private Label lblHospedes;
    @FXML
    private ProgressBar barraOcupacao;
    @FXML
    private Label lblOcupacao;
    @FXML
    private Label lblFaturamento;
    @FXML
    private Label lblAgendaHoje;
    @FXML
    private Label lblTutores;
    @FXML
    private Label lblPets;
    @FXML
    private PieChart graficoStatus;
    @FXML
    private BarChart<String, Number> graficoFaturamento;
    @FXML
    private ListView<String> listaMovimentacao;
    @FXML
    private ListView<Agendamento> listaAgenda;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        lblSaudacao.setText("Olá, " + Sessao.getUsuario().getNome() + "! Confira o resumo do pet shop e do hotel.");
        graficoFaturamento.setAnimated(false);
        listaMovimentacao.setPlaceholder(new Label("Nenhum check-in ou check-out previsto para hoje."));
        listaAgenda.setPlaceholder(new Label("Nenhum atendimento agendado para hoje."));
        listaAgenda.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Agendamento agendamento, boolean vazio) {
                super.updateItem(agendamento, vazio);
                setText(vazio || agendamento == null ? null
                        : Formatador.hora(agendamento.getDataHora().toLocalTime()) + "   " + agendamento.getServico().getNome()
                        + " - " + agendamento.getPet().getNome() + "   [" + agendamento.getStatus() + "]");
            }
        });
        atualizar();
    }

    @FXML
    private void atualizar() {
        TratadorErros.executar(() -> exibir(dashboardService.calcular()));
    }

    private void exibir(DashboardService.Indicadores indicadores) {
        lblHospedes.setText(String.valueOf(indicadores.hospedesAtuais()));
        barraOcupacao.setProgress(indicadores.taxaOcupacao());
        lblOcupacao.setText(String.format("Ocupação de %.0f%% (%d de %d acomodações)", indicadores.taxaOcupacao() * 100,
                indicadores.hospedesAtuais(), indicadores.acomodacoesAtivas()));
        lblFaturamento.setText(Formatador.moeda(indicadores.faturamentoMes()));
        lblAgendaHoje.setText(String.valueOf(indicadores.agendaHoje().size()));
        lblTutores.setText(String.valueOf(indicadores.totalTutores()));
        lblPets.setText(String.valueOf(indicadores.totalPets()));

        // Todos os status são exibidos na mesma ordem para manter as cores do CSS
        graficoStatus.setData(FXCollections.observableArrayList(Arrays.stream(StatusReserva.values())
                .map(status -> {
                    long quantidade = indicadores.reservasPorStatus().getOrDefault(status, 0L);
                    return new PieChart.Data(status + " (" + quantidade + ")", quantidade);
                })
                .toList()));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        indicadores.faturamentoPorMes().forEach((mes, valor) -> serie.getData().add(criarBarra(MES.format(mes), valor)));
        graficoFaturamento.getData().setAll(serie);

        listaMovimentacao.getItems().setAll(indicadores.movimentacaoHoje());
        listaAgenda.getItems().setAll(indicadores.agendaHoje());
    }

    private XYChart.Data<String, Number> criarBarra(String mes, BigDecimal valor) {
        XYChart.Data<String, Number> barra = new XYChart.Data<>(mes, valor);
        barra.nodeProperty().addListener((obs, antigo, no) -> {
            if (no != null) {
                Tooltip.install(no, new Tooltip(mes + ": " + Formatador.moeda(valor)));
            }
        });
        return barra;
    }
}
