package ru.drawing;

import javafx.application.Application;

/** Точка входа самостоятельного JAR-файла. */
public final class Launcher {
    /**
     * Проверяет параметры запуска и открывает окно JavaFX.
     * @param args необязательные аргументы --sample и путь к PNG
     */
    public static void main(String[] args) {
        if (args.length != 0 && (args.length != 2 || !args[0].equals("--sample"))) {
            System.err.println("Запуск: java -jar Drawing28-<platform>.jar [--sample файл.png]");
            System.exit(2);
        }
        Application.launch(DrawingApp.class, args);
    }

    /** Утилитный класс. */
    private Launcher() { }
}
