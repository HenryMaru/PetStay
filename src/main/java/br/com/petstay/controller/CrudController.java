package br.com.petstay.controller;

import br.com.petstay.model.Identificavel;
import br.com.petstay.service.CrudService;
import br.com.petstay.util.Alertas;
import br.com.petstay.util.ExportadorCsv;
import br.com.petstay.util.Sessao;
import br.com.petstay.util.Texto;
import br.com.petstay.util.TratadorErros;
import javafx.beans.Observable;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Base dos cadastros (formulário + tabela). Concentra o comportamento comum:
 * listagem com ObservableList, pesquisa, contador de registros, habilitação de
 * botões por binding e as operações de salvar, excluir e exportar.
 */
public abstract class CrudController<T extends Identificavel> {

    @FXML
    protected TableView<T> tabela;
    @FXML
    protected TextField campoPesquisa;
    @FXML
    protected Label lblTotalRegistros;
    @FXML
    protected Label lblModoEdicao;
    @FXML
    protected Button btnSalvar;
    @FXML
    protected Button btnExcluir;

    protected final ObservableList<T> registros = FXCollections.observableArrayList();
    protected final FilteredList<T> registrosFiltrados = new FilteredList<>(registros, item -> true);
    /** Registro selecionado para edição (null = novo cadastro). */
    protected final ObjectProperty<T> emEdicao = new SimpleObjectProperty<>();

    @FXML
    protected void initialize() {
        configurarTabela();
        configurarFormulario();
        configurarListagem();
        configurarBindings();
        recarregar();
    }

    // ----- Pontos de extensão -------------------------------------------------

    protected abstract CrudService<T> servico();

    protected abstract void configurarTabela();

    protected void configurarFormulario() {
    }

    /** Campos de texto em que a pesquisa é aplicada. */
    protected abstract Stream<String> camposPesquisaveis(T item);

    /** Filtros extras (ComboBox, datas...) aplicados junto com a pesquisa. */
    protected boolean atendeFiltrosAdicionais(T item) {
        return true;
    }

    /** Condição que mantém o botão Salvar desabilitado. */
    protected abstract BooleanBinding formularioIncompleto();

    protected abstract void preencherFormulario(T item);

    protected abstract void limparFormulario();

    /** Cria a entidade a partir do formulário, sem alterar o registro original. */
    protected abstract T montarEntidade(T original);

    protected String nomeArquivoExportacao() {
        return getClass().getSimpleName().replace("Controller", "").toLowerCase();
    }

    // ----- Configuração comum ---------------------------------------------------

    private void configurarListagem() {
        SortedList<T> ordenados = new SortedList<>(registrosFiltrados);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);

        campoPesquisa.textProperty().addListener((obs, antigo, novo) -> aplicarFiltros());
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, anterior, selecionado) -> {
            if (selecionado != null) {
                emEdicao.set(selecionado);
                preencherFormulario(selecionado);
            }
        });
    }

    private void configurarBindings() {
        lblTotalRegistros.textProperty().bind(Bindings.createStringBinding(
                () -> registrosFiltrados.size() + " de " + registros.size() + " registro(s)",
                registrosFiltrados, registros));
        lblModoEdicao.textProperty().bind(Bindings.when(emEdicao.isNull())
                .then("Novo cadastro")
                .otherwise("Editando registro selecionado"));
        btnSalvar.disableProperty().bind(formularioIncompleto());
        // Excluir: requer registro selecionado e perfil administrador
        btnExcluir.disableProperty().bind(emEdicao.isNull().or(
                Bindings.createBooleanBinding(() -> !Sessao.isAdministrador())));
    }

    protected void aplicarFiltros() {
        String termo = Texto.normalizar(campoPesquisa.getText());
        registrosFiltrados.setPredicate(item -> atendeFiltrosAdicionais(item)
                && (termo.isEmpty() || camposPesquisaveis(item).anyMatch(campo -> Texto.contem(campo, termo))));
    }

    /** Verdadeiro quando algum dos campos obrigatórios (texto ou seleção) está vazio. */
    protected static BooleanBinding algumVazio(Object... campos) {
        Observable[] dependencias = Arrays.stream(campos)
                .map(campo -> campo instanceof TextInputControl texto ? texto.textProperty()
                        : ((ComboBoxBase<?>) campo).valueProperty())
                .toArray(Observable[]::new);
        return Bindings.createBooleanBinding(() -> Arrays.stream(campos).anyMatch(CrudController::vazio), dependencias);
    }

    private static boolean vazio(Object campo) {
        if (campo instanceof TextInputControl texto) {
            return texto.getText() == null || texto.getText().isBlank();
        }
        return ((ComboBoxBase<?>) campo).getValue() == null;
    }

    // ----- Ações ----------------------------------------------------------------

    protected void recarregar() {
        TratadorErros.executar(() -> registros.setAll(servico().listarTodos()));
    }

    @FXML
    protected void novo() {
        tabela.getSelectionModel().clearSelection();
        emEdicao.set(null);
        limparFormulario();
    }

    @FXML
    protected void salvar() {
        T original = emEdicao.get();
        boolean sucesso = TratadorErros.executar(() -> {
            T salvo = servico().salvar(montarEntidade(original));
            substituirOuAdicionar(salvo);
        });
        if (sucesso) {
            Alertas.sucesso(original == null ? "Cadastro realizado com sucesso!" : "Alterações salvas com sucesso!");
            novo();
        }
    }

    @FXML
    protected void excluir() {
        T item = emEdicao.get();
        if (item == null || !Alertas.confirmar("Confirmar exclusão",
                "Deseja realmente excluir \"" + item + "\"?\nEsta ação não pode ser desfeita.")) {
            return;
        }
        if (TratadorErros.executar(() -> servico().excluir(item))) {
            registros.remove(item);
            novo();
            Alertas.sucesso("Registro excluído com sucesso.");
        }
    }

    @FXML
    protected void exportarCsv() {
        ExportadorCsv.exportarComDialogo(tabela, nomeArquivoExportacao(), tabela.getScene().getWindow())
                .ifPresent(arquivo -> Alertas.sucesso(tabela.getItems().size()
                        + " registro(s) exportado(s) para:\n" + arquivo.toAbsolutePath()));
    }

    /** Atualiza o item na lista observável (ou o adiciona), refletindo na tabela imediatamente. */
    protected void substituirOuAdicionar(T salvo) {
        IntStream.range(0, registros.size())
                .filter(i -> Objects.equals(registros.get(i).getId(), salvo.getId()))
                .findFirst()
                .ifPresentOrElse(i -> registros.set(i, salvo), () -> registros.add(salvo));
    }
}
