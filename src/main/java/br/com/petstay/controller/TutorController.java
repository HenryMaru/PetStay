package br.com.petstay.controller;

import br.com.petstay.model.Pet;
import br.com.petstay.model.Tutor;
import br.com.petstay.service.CrudService;
import br.com.petstay.service.PetService;
import br.com.petstay.service.TutorService;
import br.com.petstay.util.Conversor;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Mascaras;
import br.com.petstay.util.Tabelas;
import br.com.petstay.util.TratadorErros;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

public class TutorController extends CrudController<Tutor> {

    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtCpf;
    @FXML
    private TextField txtTelefone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtEndereco;
    @FXML
    private Label lblPetsTutor;
    @FXML
    private ListView<Pet> listaPets;
    @FXML
    private TableColumn<Tutor, String> colNome;
    @FXML
    private TableColumn<Tutor, String> colCpf;
    @FXML
    private TableColumn<Tutor, String> colTelefone;
    @FXML
    private TableColumn<Tutor, String> colEmail;
    @FXML
    private TableColumn<Tutor, LocalDate> colCadastro;

    private final TutorService tutorService = new TutorService();
    private final PetService petService = new PetService();

    @Override
    protected CrudService<Tutor> servico() {
        return tutorService;
    }

    @Override
    protected void configurarTabela() {
        Tabelas.texto(colNome, Tutor::getNome);
        Tabelas.texto(colCpf, Tutor::getCpf);
        Tabelas.texto(colTelefone, Tutor::getTelefone);
        Tabelas.texto(colEmail, Tutor::getEmail);
        Tabelas.formatada(colCadastro, Tutor::getDataCadastro, Formatador::data);
    }

    @Override
    protected void configurarFormulario() {
        Mascaras.cpf(txtCpf);
        Mascaras.telefone(txtTelefone);

        listaPets.setPlaceholder(new Label("Selecione um tutor para ver seus pets."));
        listaPets.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Pet pet, boolean vazio) {
                super.updateItem(pet, vazio);
                setText(vazio || pet == null ? null
                        : pet.getNome() + "  •  " + pet.getEspecie() + " " + (pet.getRaca() != null ? pet.getRaca() : "")
                        + "  •  " + pet.getIdadeDescricao());
            }
        });
        // Ao mudar o tutor em edição, atualiza a lista de pets dele
        emEdicao.addListener((obs, anterior, tutor) -> TratadorErros.executar(() ->
                listaPets.getItems().setAll(tutor == null ? List.of() : petService.listarPorTutor(tutor.getId()))));
        lblPetsTutor.textProperty().bind(Bindings.size(listaPets.getItems())
                .asString("Pets do tutor (%d)"));
    }

    @Override
    protected Stream<String> camposPesquisaveis(Tutor tutor) {
        return Stream.of(tutor.getNome(), tutor.getCpf(), tutor.getTelefone(), tutor.getEmail());
    }

    @Override
    protected BooleanBinding formularioIncompleto() {
        return algumVazio(txtNome, txtCpf, txtTelefone);
    }

    @Override
    protected void preencherFormulario(Tutor tutor) {
        txtNome.setText(tutor.getNome());
        txtCpf.setText(tutor.getCpf());
        txtTelefone.setText(tutor.getTelefone());
        txtEmail.setText(tutor.getEmail());
        txtEndereco.setText(tutor.getEndereco());
    }

    @Override
    protected void limparFormulario() {
        Stream.of(txtNome, txtCpf, txtTelefone, txtEmail, txtEndereco).forEach(TextField::clear);
        txtNome.requestFocus();
    }

    @Override
    protected Tutor montarEntidade(Tutor original) {
        Tutor tutor = new Tutor(txtNome.getText(), txtCpf.getText(), txtTelefone.getText(),
                Conversor.texto(txtEmail.getText()), Conversor.texto(txtEndereco.getText()));
        if (original != null) {
            tutor.setId(original.getId());
            tutor.setDataCadastro(original.getDataCadastro());
        }
        return tutor;
    }

    @Override
    protected String nomeArquivoExportacao() {
        return "tutores";
    }
}
