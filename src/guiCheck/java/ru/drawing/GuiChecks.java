package ru.drawing;

import java.nio.file.*;
import java.util.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javax.imageio.ImageIO;

/** Интеграционный прогон настоящей формы. Записывает состояния сцены и измерения. */
public class GuiChecks extends Application {
    private Scene view;
    private Path dir;
    /** Проверяет видимые результаты и записывает снимки после нажатия кнопок. */
    @Override public void start(Stage stage) throws Exception {
        dir = Path.of(getParameters().getRaw().getFirst());
        Files.createDirectories(dir);
        new DrawingApp().showWindow(stage);
        view = stage.getScene();
        snap("01-default", "Фигур: 18");
        set("density","75"); click(); snap("02-tight","Кучность: 75");
        Png.save(canvas().snapshot(null,null),dir.resolve("canvas-before.png"));
        set("CIRCLE","-1"); click(); snap("03-count","Число фигур");
        set("CIRCLE","3"); set("step","1"); click(); snap("04-grid","слишком частая");
        Png.save(canvas().snapshot(null,null),dir.resolve("canvas-after.png"));
        if (Files.mismatch(dir.resolve("canvas-before.png"),dir.resolve("canvas-after.png")) != -1)
            throw new AssertionError("Холст изменился при ошибке");
        set("step","20"); set("LINE","abc"); click(); require("Линии");
        set("LINE","3"); set("seed","9.4"); click(); require("типа long");
        set("seed",""); click(); require("Фигур: 18");
        set("seed","28"); set("density","20"); click();
        var bitmap = ImageIO.read(dir.resolve("canvas-before.png").toFile());
        if (bitmap.getWidth()!=630 || bitmap.getHeight()!=448) throw new AssertionError("Размер PNG");
        Settings s = new Settings(List.of(3,3,3,3,3,3),-100,100,-60,60,20,20,true,28);
        Plot p = new Plot(canvas(),s);
        if (Math.abs(p.px(0)-315)>1e-9 || Math.abs(p.py(0)-224)>1e-9 ||
                Math.abs((p.px(10)-p.px(0))-(p.py(0)-p.py(10)))>1e-9)
            throw new AssertionError("Масштаб");
        checkParabola();
        boolean refused = false;
        try {
            Png.save(canvas().snapshot(null,null),dir.resolve("missing-parent/file.png"));
        } catch (java.io.IOException expected) { refused = true; }
        if (!refused) throw new AssertionError("Ошибка каталога не обнаружена");
        checkAutomaticReplay();
        measure();
        System.out.println("GUI CHECKS PASSED");
        Platform.exit();
    }
    /** Возвращает холст приложения. */
    private Canvas canvas() { return (Canvas)view.lookup("#canvas"); }
    /** Вводит значение в поле действующего окна. */
    private void set(String key,String value) { ((TextField)view.lookup("#"+key)).setText(value); }
    /** Инициирует штатное событие кнопки. */
    private void click() { ((Button)view.lookup("#generate")).fire(); }
    /** Проверяет сообщение после действия. */
    private void require(String expected) {
        String actual=((Label)view.lookup("#status")).getText();
        if (!actual.contains(expected)) throw new AssertionError(actual);
    }
    /** Сохраняет фактический вид сцены. */
    private void snap(String name,String expected) throws Exception {
        require(expected);
        Png.save(view.snapshot(null),dir.resolve(name+".png"));
    }
    /** Проверяет присутствие штриха в концах и вершине отдельно нарисованной параболы. */
    private void checkParabola() {
        var testCanvas = new Canvas(630,448);
        var s = new Settings(List.of(0,0,0,0,1,0),-100,100,-60,60,0,20,false,28);
        var plot = new Plot(testCanvas,s);
        plot.draw(List.of(new Figure(Kind.PARABOLA,0,0,20,10,1)));
        var reader = testCanvas.snapshot(null,null).getPixelReader();
        for (double[] point : new double[][]{{-20,10},{0,-10},{20,10}}) {
            int u = (int)Math.round(plot.px(point[0]));
            int v = (int)Math.round(plot.py(point[1]));
            boolean ink = false;
            for (int dy=-2; dy<=2; dy++)
                for (int dx=-2; dx<=2; dx++)
                    ink |= reader.getColor(u+dx,v+dy).getBlue()<0.65;
            if (!ink) throw new AssertionError("Контрольная точка параболы");
        }
    }

    /** Повторяет автоматически выбранное зерно и сравнивает два PNG холста. */
    private void checkAutomaticReplay() throws Exception {
        set("seed", "");
        click();
        String status = ((Label)view.lookup("#status")).getText();
        String selected = status.split("Зерно: ")[1].split(" ")[0];
        Path original = dir.resolve("auto.png");
        Path replay = dir.resolve("replay.png");
        Png.save(canvas().snapshot(null,null), original);
        set("seed", selected);
        click();
        Png.save(canvas().snapshot(null,null), replay);
        if (Files.mismatch(original, replay) != -1) throw new AssertionError("Повтор зерна");
        set("seed", "28");
        click();
    }

    /** Вычисляет радиус рассеяния для одной воспроизводимой серии. */
    private void measure() throws Exception {
        var lines = new ArrayList<String>();
        lines.add("density,n,seed,rms,max");
        for (int d : List.of(0,25,50,75,100)) {
            var s = new Settings(Collections.nCopies(6,20),-100,100,-60,60,d,20,true,28);
            var fs=Generator.generate(s);
            double rms=Math.sqrt(fs.stream().mapToDouble(f -> f.x()*f.x()+f.y()*f.y()).average().orElseThrow());
            double max=fs.stream().mapToDouble(f -> Math.hypot(f.x(),f.y())).max().orElseThrow();
            lines.add(String.format(Locale.ROOT,"%d,%d,28,%.9f,%.9f",d,fs.size(),rms,max));
        }
        Files.write(dir.resolve("measurements.csv"),lines);
    }
}
