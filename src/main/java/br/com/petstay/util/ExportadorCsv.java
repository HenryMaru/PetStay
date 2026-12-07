package br.com.petstay.util;

import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Exporta exatamente o que está sendo exibido em uma TableView (colunas visíveis
 * e registros filtrados) para um arquivo CSV compatível com o Excel.
 */
public final class ExportadorCsv {

    private static final String SEPARADOR = ";";
    private static final String BOM = "﻿";

    private ExportadorCsv() {
    }

    public static Optional<Path> exportarComDialogo(TableView<?> tabela, String nomeBase, Window janela) {
        FileChooser seletor = new FileChooser();
        seletor.setTitle("Exportar para CSV");
        seletor.setInitialFileName(nomeBase + "-" + LocalDate.now() + ".csv");
        seletor.getExtensionFilters().add(new FileChooser.ExtensionFilter("Planilha CSV", "*.csv"));
        File arquivo = seletor.showSaveDialog(janela);
        if (arquivo == null) {
            return Optional.empty();
        }
        try {
            exportar(tabela, arquivo.toPath());
            return Optional.of(arquivo.toPath());
        } catch (IOException e) {
            Alertas.erro("Falha na exportação", "Não foi possível gravar o arquivo:\n" + e.getMessage());
            return Optional.empty();
        }
    }

    public static <T> void exportar(TableView<T> tabela, Path destino) throws IOException {
        List<TableColumn<T, ?>> colunas = tabela.getVisibleLeafColumns().stream().toList();

        List<String> linhas = new ArrayList<>();
        linhas.add(colunas.stream().map(c -> escapar(c.getText())).collect(Collectors.joining(SEPARADOR)));
        tabela.getItems().stream()
                .map(item -> colunas.stream()
                        .map(coluna -> escapar(textoDaCelula(coluna, item)))
                        .collect(Collectors.joining(SEPARADOR)))
                .forEach(linhas::add);

        Files.writeString(destino, BOM + String.join("\r\n", linhas), StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    private static <T> String textoDaCelula(TableColumn<T, ?> coluna, T item) {
        Object valor = coluna.getCellData(item);
        if (valor == null) {
            return "";
        }
        if (coluna.getUserData() instanceof Function<?, ?> formato) {
            return ((Function<Object, String>) formato).apply(valor);
        }
        return valor.toString();
    }

    private static String escapar(String valor) {
        String texto = valor == null ? "" : valor.replace(" ", " ");
        if (texto.contains(SEPARADOR) || texto.contains("\"") || texto.contains("\n")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
