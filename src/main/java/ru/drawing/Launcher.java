package ru.drawing;

import javafx.application.Application;

/** Точка входа самостоятельного JAR-файла. */
public final class Launcher {
    /**
     * Запускает графический интерфейс или сохраняет пример рисунка. При неверном формате аргументов завершает программу с кодом 2.
     *
     * @param args пустой массив для обычного запуска или два аргумента, {@code --sample} и путь к PNG
     * @throws IllegalStateException если JavaFX уже запускали в этой JVM или метод вызван из потока JavaFX Application Thread
     * @throws RuntimeException если при запуске или выполнении приложения возникла необработанная ошибка
     */
    public static void main(String[] args) {
        if (args.length != 0 && (args.length != 2 || !args[0].equals("--sample"))) {
            System.err.println("Запуск: java -jar Drawing-<platform>.jar [--sample файл.png]");
            System.exit(2);
        }
        Application.launch(DrawingApp.class, args);
    }

    /** Утилитный класс. */
    private Launcher() { }
}
