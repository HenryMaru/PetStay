package br.com.petstay.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.net.URL;

/**
 * Carregamento centralizado dos arquivos FXML e da folha de estilos.
 */
public final class Telas {

    private static final String PASTA_VIEW = "/br/com/petstay/view/";
    private static final String CSS = "/br/com/petstay/css/estilo.css";

    public record Carregada<C>(Parent raiz, C controller) {
    }

    private Telas() {
    }

    public static <C> Carregada<C> carregar(String arquivoFxml) {
        URL recurso = Telas.class.getResource(PASTA_VIEW + arquivoFxml);
        if (recurso == null) {
            throw new IllegalStateException("Tela não encontrada: " + arquivoFxml);
        }
        FXMLLoader loader = new FXMLLoader(recurso);
        try {
            Parent raiz = loader.load();
            return new Carregada<>(raiz, loader.getController());
        } catch (IOException e) {
            Throwable causa = e;
            while (causa.getCause() != null) {
                causa = causa.getCause();
            }
            throw new IllegalStateException("Não foi possível abrir a tela " + arquivoFxml + ": " + causa.getMessage(), e);
        }
    }

    public static String css() {
        return Telas.class.getResource(CSS).toExternalForm();
    }
}
