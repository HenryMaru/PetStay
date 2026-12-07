package br.com.petstay.controller;

import br.com.petstay.model.Especie;
import br.com.petstay.model.Pet;
import br.com.petstay.model.Porte;
import br.com.petstay.model.Tutor;
import br.com.petstay.service.CrudService;
import br.com.petstay.service.PetService;
import br.com.petstay.service.TutorService;
import br.com.petstay.util.Conversor;
import br.com.petstay.util.Formatador;
import br.com.petstay.util.Mascaras;
import br.com.petstay.util.Tabelas;
import br.com.petstay.util.TratadorErros;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.stream.Stream;

public class PetController extends CrudController<Pet> {

    @FXML
    private TextField txtNome;
    @FXML
    private ComboBox<Tutor> cmbTutor;
    @FXML
    private ComboBox<Especie> cmbEspecie;
    @FXML
    private ComboBox<Porte> cmbPorte;
    @FXML
    private TextField txtRaca;
    @FXML
    private TextField txtPeso;
    @FXML
    private DatePicker dpNascimento;
    @FXML
    private TextArea txtObservacoes;
    @FXML
    private ComboBox<Especie> cmbFiltroEspecie;
    @FXML
    private TableColumn<Pet, String> colNome;
    @FXML
    private TableColumn<Pet, Especie> colEspecie;
    @FXML
    private TableColumn<Pet, String> colRaca;
    @FXML
    private TableColumn<Pet, Porte> colPorte;
    @FXML
    private TableColumn<Pet, String> colIdade;
    @FXML
    private TableColumn<Pet, Double> colPeso;
    @FXML
    private TableColumn<Pet, String> colTutor;

    private final PetService petService = new PetService();
    private final TutorService tutorService = new TutorService();

    @Override
    protected CrudService<Pet> servico() {
        return petService;
    }

    @Override
    protected void configurarTabela() {
        Tabelas.texto(colNome, Pet::getNome);
        Tabelas.formatada(colEspecie, Pet::getEspecie, Especie::toString);
        Tabelas.texto(colRaca, Pet::getRaca);
        Tabelas.formatada(colPorte, Pet::getPorte, Porte::toString);
        Tabelas.texto(colIdade, Pet::getIdadeDescricao);
        Tabelas.formatada(colPeso, Pet::getPeso, Formatador::decimal);
        Tabelas.texto(colTutor, pet -> pet.getTutor().getNome());
    }

    @Override
    protected void configurarFormulario() {
        TratadorErros.executar(() -> cmbTutor.getItems().setAll(tutorService.listarTodos()));
        cmbEspecie.getItems().setAll(Especie.values());
        cmbPorte.getItems().setAll(Porte.values());
        Mascaras.decimal(txtPeso);
        dpNascimento.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate data, boolean vazio) {
                super.updateItem(data, vazio);
                setDisable(vazio || data.isAfter(LocalDate.now()));
            }
        });

        // Filtro por espécie: "nenhuma seleção" significa todas
        cmbFiltroEspecie.getItems().setAll(Especie.values());
        cmbFiltroEspecie.valueProperty().addListener((obs, antiga, nova) -> aplicarFiltros());
    }

    @Override
    protected boolean atendeFiltrosAdicionais(Pet pet) {
        return cmbFiltroEspecie.getValue() == null || pet.getEspecie() == cmbFiltroEspecie.getValue();
    }

    @Override
    protected Stream<String> camposPesquisaveis(Pet pet) {
        return Stream.of(pet.getNome(), pet.getRaca(), pet.getTutor().getNome());
    }

    @Override
    protected BooleanBinding formularioIncompleto() {
        return algumVazio(txtNome, cmbTutor, cmbEspecie, cmbPorte);
    }

    @Override
    protected void preencherFormulario(Pet pet) {
        txtNome.setText(pet.getNome());
        cmbTutor.setValue(pet.getTutor());
        cmbEspecie.setValue(pet.getEspecie());
        cmbPorte.setValue(pet.getPorte());
        txtRaca.setText(pet.getRaca());
        txtPeso.setText(Formatador.decimal(pet.getPeso()));
        dpNascimento.setValue(pet.getDataNascimento());
        txtObservacoes.setText(pet.getObservacoes());
    }

    @Override
    protected void limparFormulario() {
        Stream.of(txtNome, txtRaca, txtPeso, txtObservacoes).forEach(campo -> campo.clear());
        cmbTutor.setValue(null);
        cmbEspecie.setValue(null);
        cmbPorte.setValue(null);
        dpNascimento.setValue(null);
        txtNome.requestFocus();
    }

    @Override
    protected Pet montarEntidade(Pet original) {
        Pet pet = new Pet(txtNome.getText(), cmbEspecie.getValue(), txtRaca.getText(), cmbPorte.getValue(),
                dpNascimento.getValue(), Conversor.decimalComoDouble(txtPeso.getText(), "Peso"), cmbTutor.getValue());
        pet.setObservacoes(txtObservacoes.getText());
        if (original != null) {
            pet.setId(original.getId());
        }
        return pet;
    }

    @FXML
    private void limparFiltroEspecie() {
        cmbFiltroEspecie.setValue(null);
    }

    @Override
    protected String nomeArquivoExportacao() {
        return "pets";
    }
}
