package br.com.petstay.controller;

import br.com.petstay.App;
import br.com.petstay.model.Acomodacao;
import br.com.petstay.model.ItemReserva;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Reserva;
import br.com.petstay.model.Servico;
import br.com.petstay.service.PetService;
import br.com.petstay.service.ReservaService;
import br.com.petstay.service.ServicoService;
import br.com.petstay.util.Conversor;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Telas;
import br.com.petstay.util.TratadorErros;
import br.com.petstay.view.ItemServicoCelula;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.LongBinding;
import javafx.beans.binding.ObjectBinding;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * Janela modal de criação/edição de reservas (fluxo principal): escolhe o cão,
 * o período, uma acomodação disponível e os serviços adicionais, com o valor
 * total recalculado automaticamente por bindings.
 */
public class ReservaFormController {

    @FXML
    private Label lblTitulo;
    @FXML
    private ComboBox<Pet> cmbPet;
    @FXML
    private Label lblInfoPet;
    @FXML
    private DatePicker dpEntrada;
    @FXML
    private DatePicker dpSaida;
    @FXML
    private ComboBox<Acomodacao> cmbAcomodacao;
    @FXML
    private Label lblDisponibilidade;
    @FXML
    private TextArea txtObservacoes;
    @FXML
    private ComboBox<Servico> cmbServico;
    @FXML
    private Spinner<Integer> spnQuantidade;
    @FXML
    private Button btnAdicionarServico;
    @FXML
    private ListView<ItemReserva> listaItens;
    @FXML
    private Label lblDiarias;
    @FXML
    private Label lblValorHospedagem;
    @FXML
    private Label lblValorServicos;
    @FXML
    private Label lblValorTotal;
    @FXML
    private Button btnSalvar;

    private final ReservaService reservaService = new ReservaService();
    private final PetService petService = new PetService();
    private final ServicoService servicoService = new ServicoService();
    private final ObservableList<ItemReserva> itens = FXCollections.observableArrayList();

    private Reserva original;
    private Reserva resultado;

    /**
     * Abre o formulário como janela modal.
     *
     * @return a reserva gravada, ou vazio se o usuário cancelar
     */
    public static Optional<Reserva> abrir(Reserva reserva, Window dono) {
        Telas.Carregada<ReservaFormController> tela = Telas.carregar("ReservaForm.fxml");
        ReservaFormController controller = tela.controller();
        controller.carregar(reserva);

        Stage janela = new Stage();
        janela.initOwner(dono);
        janela.initModality(Modality.WINDOW_MODAL);
        janela.setTitle((reserva == null ? "Nova reserva" : "Editar reserva nº " + reserva.getId()) + " - " + App.TITULO);
        Scene cena = new Scene(tela.raiz());
        cena.getStylesheets().add(Telas.css());
        janela.setScene(cena);
        janela.showAndWait();
        return Optional.ofNullable(controller.resultado);
    }

    @FXML
    private void initialize() {
        TratadorErros.executar(() -> {
            cmbPet.getItems().setAll(petService.listarCaes());
            cmbServico.getItems().setAll(servicoService.listarAtivos());
        });
        cmbServico.setConverter(conversor(servico -> servico.getNome() + "  •  " + Formatador.moeda(servico.getPreco())));
        cmbAcomodacao.setConverter(conversor(acomodacao -> acomodacao.getIdentificacao() + "  •  "
                + acomodacao.getPorteMaximo() + "  •  " + Formatador.moeda(acomodacao.getValorDiaria()) + "/dia"));
        spnQuantidade.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, 1));

        listaItens.setItems(itens);
        listaItens.setCellFactory(lista -> new ItemServicoCelula(itens::remove));
        listaItens.setPlaceholder(new Label("Nenhum serviço adicional incluído."));

        configurarDatas();
        configurarListeners();
        configurarBindings();
    }

    private void configurarDatas() {
        dpEntrada.setDayCellFactory(picker -> celulaDesabilitada(data -> original == null && data.isBefore(LocalDate.now())));
        dpSaida.setDayCellFactory(picker -> celulaDesabilitada(data -> dpEntrada.getValue() != null && !data.isAfter(dpEntrada.getValue())));
    }

    private static DateCell celulaDesabilitada(Predicate<LocalDate> condicao) {
        return new DateCell() {
            @Override
            public void updateItem(LocalDate data, boolean vazio) {
                super.updateItem(data, vazio);
                setDisable(vazio || condicao.test(data));
            }
        };
    }

    private void configurarListeners() {
        // Ao trocar a data de entrada, garante que a saída continue posterior a ela
        dpEntrada.valueProperty().addListener((obs, antiga, entrada) -> {
            if (entrada != null && (dpSaida.getValue() == null || !dpSaida.getValue().isAfter(entrada))) {
                dpSaida.setValue(entrada.plusDays(1));
            }
        });
        // Pet ou período alterado: recalcula as acomodações disponíveis
        cmbPet.valueProperty().addListener((obs, antigo, pet) -> {
            exibirInformacoesPet(pet);
            atualizarAcomodacoesDisponiveis();
        });
        dpEntrada.valueProperty().addListener((obs, antiga, nova) -> atualizarAcomodacoesDisponiveis());
        dpSaida.valueProperty().addListener((obs, antiga, nova) -> atualizarAcomodacoesDisponiveis());
    }

    private void configurarBindings() {
        LongBinding diarias = Bindings.createLongBinding(
                () -> Reserva.calcularDiarias(dpEntrada.getValue(), dpSaida.getValue()),
                dpEntrada.valueProperty(), dpSaida.valueProperty());

        ObjectBinding<BigDecimal> valorHospedagem = Bindings.createObjectBinding(
                () -> valorDiaria(cmbAcomodacao.getValue()).multiply(BigDecimal.valueOf(diarias.get())),
                diarias, cmbAcomodacao.valueProperty());

        ObjectBinding<BigDecimal> valorServicos = Bindings.createObjectBinding(
                () -> itens.stream().map(ItemReserva::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add),
                itens);

        ObjectBinding<BigDecimal> total = Bindings.createObjectBinding(
                () -> valorHospedagem.get().add(valorServicos.get()), valorHospedagem, valorServicos);

        lblDiarias.textProperty().bind(Bindings.createStringBinding(() -> diarias.get() + " diária(s) de "
                + Formatador.moeda(valorDiaria(cmbAcomodacao.getValue())), diarias, cmbAcomodacao.valueProperty()));
        lblValorHospedagem.textProperty().bind(Bindings.createStringBinding(() -> Formatador.moeda(valorHospedagem.get()), valorHospedagem));
        lblValorServicos.textProperty().bind(Bindings.createStringBinding(() -> Formatador.moeda(valorServicos.get()), valorServicos));
        lblValorTotal.textProperty().bind(Bindings.createStringBinding(() -> Formatador.moeda(total.get()), total));

        btnAdicionarServico.disableProperty().bind(cmbServico.valueProperty().isNull());
        btnSalvar.disableProperty().bind(cmbPet.valueProperty().isNull()
                .or(cmbAcomodacao.valueProperty().isNull())
                .or(diarias.isEqualTo(0)));
    }

    /** Diária usada no cálculo: a da reserva original (se a acomodação não mudou) ou a atual. */
    private BigDecimal valorDiaria(Acomodacao acomodacao) {
        if (acomodacao == null) {
            return BigDecimal.ZERO;
        }
        if (original != null && acomodacao.equals(original.getAcomodacao())) {
            return original.getValorDiaria();
        }
        return acomodacao.getValorDiaria();
    }

    private void carregar(Reserva reserva) {
        original = reserva;
        if (reserva == null) {
            dpEntrada.setValue(LocalDate.now());
            dpSaida.setValue(LocalDate.now().plusDays(1));
            return;
        }
        lblTitulo.setText("Editar reserva nº " + reserva.getId());
        cmbPet.setValue(reserva.getPet());
        dpEntrada.setValue(reserva.getDataEntrada());
        dpSaida.setValue(reserva.getDataSaida());
        cmbAcomodacao.setValue(reserva.getAcomodacao());
        txtObservacoes.setText(reserva.getObservacoes());
        itens.setAll(reserva.getItens().stream().map(ItemReserva::copiar).toList());
    }

    private void exibirInformacoesPet(Pet pet) {
        lblInfoPet.setText(pet == null ? "" : "Porte " + pet.getPorte() + "  •  Tutor: " + pet.getTutor().getNome()
                + " " + pet.getTutor().getTelefone()
                + (pet.getObservacoes() != null ? "\nAtenção: " + pet.getObservacoes() : ""));
    }

    private void atualizarAcomodacoesDisponiveis() {
        Acomodacao selecionada = cmbAcomodacao.getValue();
        if (cmbPet.getValue() == null || Reserva.calcularDiarias(dpEntrada.getValue(), dpSaida.getValue()) == 0) {
            cmbAcomodacao.getItems().clear();
            lblDisponibilidade.setText("Selecione o cão e um período válido para ver as acomodações livres.");
            return;
        }
        TratadorErros.executar(() -> {
            List<Acomodacao> disponiveis = reservaService.listarAcomodacoesDisponiveis(cmbPet.getValue(),
                    dpEntrada.getValue(), dpSaida.getValue(), original == null ? null : original.getId());
            cmbAcomodacao.getItems().setAll(disponiveis);
            cmbAcomodacao.setValue(disponiveis.contains(selecionada) ? selecionada : null);
            lblDisponibilidade.setText(disponiveis.isEmpty()
                    ? "Nenhuma acomodação livre para esse porte no período. Tente outras datas."
                    : disponiveis.size() + " acomodação(ões) disponível(is) para o porte " + cmbPet.getValue().getPorte() + ".");
        });
    }

    @FXML
    private void adicionarServico() {
        Servico servico = cmbServico.getValue();
        int quantidade = spnQuantidade.getValue();
        // Se o serviço já está na lista, apenas soma a quantidade
        IntStream.range(0, itens.size())
                .filter(i -> itens.get(i).getServico().equals(servico))
                .findFirst()
                .ifPresentOrElse(i -> {
                    ItemReserva item = itens.get(i);
                    item.setQuantidade(item.getQuantidade() + quantidade);
                    itens.set(i, item);
                }, () -> itens.add(new ItemReserva(servico, quantidade)));
        cmbServico.setValue(null);
        spnQuantidade.getValueFactory().setValue(1);
    }

    @FXML
    private void salvar() {
        boolean sucesso = TratadorErros.executar(() -> resultado = reservaService.salvar(montarReserva(), original));
        if (sucesso) {
            fechar();
        }
    }

    private Reserva montarReserva() {
        Reserva reserva = new Reserva();
        if (original != null) {
            reserva.setId(original.getId());
            reserva.setStatus(original.getStatus());
            reserva.setDataCriacao(original.getDataCriacao());
            reserva.setDataCheckIn(original.getDataCheckIn());
            reserva.setValorDiaria(original.getValorDiaria());
        }
        reserva.setPet(cmbPet.getValue());
        reserva.setAcomodacao(cmbAcomodacao.getValue());
        reserva.setDataEntrada(dpEntrada.getValue());
        reserva.setDataSaida(dpSaida.getValue());
        reserva.setObservacoes(Conversor.texto(txtObservacoes.getText()));
        itens.stream().map(ItemReserva::copiar).forEach(reserva::adicionarItem);
        return reserva;
    }

    @FXML
    private void cancelar() {
        resultado = null;
        fechar();
    }

    private void fechar() {
        ((Stage) btnSalvar.getScene().getWindow()).close();
    }

    private static <T> StringConverter<T> conversor(Function<T, String> texto) {
        return new StringConverter<>() {
            @Override
            public String toString(T valor) {
                return valor == null ? "" : texto.apply(valor);
            }

            @Override
            public T fromString(String texto) {
                return null;
            }
        };
    }

}
