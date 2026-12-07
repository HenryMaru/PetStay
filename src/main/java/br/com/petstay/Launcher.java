package br.com.petstay;

/**
 * Classe principal do JAR executável. Necessária porque a JVM exige que a classe
 * principal não estenda Application quando o JavaFX está no classpath.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
