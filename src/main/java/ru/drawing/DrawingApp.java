package ru.drawing;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Окно редактора параметров и предварительного просмотра. */
public final class DrawingApp extends Application {
    private static final Logger LOG = LogManager.getLogger(DrawingApp.class);
    private final Map<String, TextField> fields = new LinkedHashMap<>();
    private final CheckBox grid = new CheckBox("Показать координатную сетку");
    private final Canvas canvas = new Canvas(630, 448);
    private final Label status = new Label();

    /**
     * Открывает окно приложения. С аргументом {@code --sample} сохраняет первый рисунок в PNG и завершает работу.
     *
     * @param stage главное окно, созданное JavaFX
     */
    @Override public void start(Stage stage) {
        showWindow(stage);
        List<String> args = getParameters().getRaw();
        if (args.size() == 2 && args.get(0).equals("--sample")) {
            try {
                export(Path.of(args.get(1)));
            } catch (IOException | SecurityException | java.nio.file.InvalidPathException ex) {
                LOG.error("Ошибка записи: {}", ex.getMessage());
                Platform.exit();
                System.exit(1);
            } finally {
                Platform.exit();
            }
        }
    }

    /**
     * Создаёт форму, назначает обработчики кнопок и строит первый рисунок.
     *
     * @param stage окно для формы и предварительного просмотра
     */
    void showWindow(Stage stage) {
        canvas.setId("canvas");
        GridPane form = form();
        Button generate = new Button("Сгенерировать");
        generate.setId("generate");
        generate.setOnAction(e -> generate());
        generate.setDefaultButton(true);
        Button save = new Button("Сохранить PNG");
        save.setOnAction(e -> chooseFile(stage));
        generate.getStyleClass().add("primary");
        VBox controls = new VBox(9, sectionLabel("Параметры рисунка"), form, grid,
                new HBox(8, generate, save));
        Label heading = sectionLabel("Предварительный просмотр");
        status.setId("status");
        status.setWrapText(true);
        status.setMaxWidth(canvas.getWidth());
        status.setMinHeight(26);
        VBox preview = new VBox(10, heading, canvas, status);
        HBox root = new HBox(18, controls, preview);
        root.setPadding(new Insets(16));
        root.setAlignment(Pos.TOP_LEFT);
        stage.setTitle("Генератор рисунка · тема 28");
        Scene scene = new Scene(root);
        scene.getStylesheets().add(DrawingApp.class.getResource("/drawing.css").toExternalForm());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        generate();
        LOG.info("Окно готово");
    }

    /**
     * Создаёт заголовок раздела формы.
     *
     * @param text текст заголовка
     * @return метка со стилем {@code section-title}
     */
    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    /**
     * Заполняет форму начальными значениями и включает сетку.
     *
     * @return панель с подписями и полями ввода
     */
    private GridPane form() {
        GridPane pane = new GridPane();
        pane.setHgap(8);
        pane.setVgap(5);
        for (Kind kind : Kind.values()) add(pane, kind.name(), kind.label, "3");
        add(pane, "left", "X минимум", "-100");
        add(pane, "right", "X максимум", "100");
        add(pane, "bottom", "Y минимум", "-60");
        add(pane, "top", "Y максимум", "60");
        add(pane, "density", "Кучность, %", "20");
        add(pane, "step", "Шаг сетки", "20");
        add(pane, "seed", "Зерно (seed)", "28");
        fields.get("seed").setPromptText("Авто");
        grid.setId("grid");
        grid.setSelected(true);
        return pane;
    }

    /**
     * Добавляет строку в форму и регистрирует поле по ключу.
     *
     * @param pane панель для новой строки
     * @param key идентификатор поля в форме и в коллекции полей
     * @param title подпись поля
     * @param value начальное значение
     */
    private void add(GridPane pane, String key, String title, String value) {
        TextField field = new TextField(value);
        field.setId(key);
        field.setAccessibleText(title);
        field.setPrefColumnCount(9);
        Label label = new Label(title);
        label.setLabelFor(field);
        pane.addRow(fields.size(), label, field);
        fields.put(key, field);
    }

    /**
     * Считывает целое число, удаляя пробелы по краям строки.
     *
     * @param key идентификатор зарегистрированного поля
     * @return значение поля в виде целого числа
     * @throws IllegalArgumentException если строка пуста, содержит неверное число или значение выходит за диапазон {@code int}
     */
    private int number(String key) {
        try {
            return Integer.parseInt(fields.get(key).getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Введите целое число в поле «" +
                    fields.get(key).getAccessibleText() + "».");
        }
    }

    /**
     * Определяет зерно генератора для текущего рисунка.
     *
     * @return введённое зерно или случайное число, если поле пусто
     * @throws IllegalArgumentException если непустое значение нельзя преобразовать в {@code long}
     */
    private long seed() {
        String value = fields.get("seed").getText().strip();
        if (value.isEmpty()) return ThreadLocalRandom.current().nextLong();
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Зерно должно быть целым числом типа long.");
        }
    }

    /** Собирает поля, проверяет их и только затем обновляет рисунок. */
    private void generate() {
        try {
            Settings s = new Settings(Arrays.stream(Kind.values()).map(k -> number(k.name())).toList(),
                    number("left"), number("right"), number("bottom"), number("top"),
                    number("density"), number("step"), grid.isSelected(), seed());
            List<Figure> figures = Generator.generate(s);
            new Plot(canvas, s).draw(figures);
            String message = "Фигур: " + figures.size() + "   |   Зерно: " + s.seed() +
                    "   |   Кучность: " + s.density() + " %";
            status.getStyleClass().remove("error");
            status.setText(message);
            LOG.info(message);
        } catch (IllegalArgumentException ex) {
            showError("Ошибка: " + ex.getMessage());
            LOG.warn(ex.getMessage());
        }
    }

    /**
     * Выводит ошибку в строке состояния, сохраняя последний рисунок.
     *
     * @param message сообщение для пользователя
     */
    private void showError(String message) {
        if (!status.getStyleClass().contains("error")) status.getStyleClass().add("error");
        status.setText(message);
    }

    /**
     * Предлагает выбрать путь для сохранения PNG. При отмене оставляет файл и строку состояния без изменений.
     *
     * @param stage родительское окно диалога сохранения
     */
    private void chooseFile(Stage stage) {
        FileChooser dialog = new FileChooser();
        dialog.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG", "*.png"));
        dialog.setInitialFileName("drawing.png");
        File file = dialog.showSaveDialog(stage);
        if (file == null) return;
        try {
            export(file.toPath());
            status.getStyleClass().remove("error");
            status.setText("Рисунок сохранён: " + file.getName());
        } catch (IOException | SecurityException ex) {
            showError("Ошибка записи: " + ex.getMessage());
            LOG.error("Не удалось сохранить PNG", ex);
        }
    }

    /**
     * Сохраняет снимок холста и записывает путь в журнал.
     *
     * @param path путь к выходному PNG-файлу
     * @throws IOException если снимок не удалось записать
     * @throws SecurityException если доступ к файлу запрещён
     * @throws IllegalStateException если вызов выполнен вне потока JavaFX Application Thread
     */
    private void export(Path path) throws IOException {
        Png.save(canvas.snapshot(null, null), path);
        LOG.info("PNG: {}", path);
    }
}
