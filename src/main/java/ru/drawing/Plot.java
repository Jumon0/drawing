package ru.drawing;

import java.util.List;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Отображение мировых координат и построение контуров на холсте. */
public final class Plot {
    private static final String[] INKS = {"#28547a", "#b14938", "#287358",
            "#714788", "#805b08", "#34465b"};
    private final GraphicsContext g;
    private final Settings s;
    private final double scale, ox, oy;

    /**
     * Вписывает область в холст с единым масштабом по обеим осям.
     *
     * @param canvas холст JavaFX для рисования
     * @param s параметры области и координатной сетки
     * @throws NullPointerException если холст или параметры равны {@code null}
     */
    public Plot(Canvas canvas, Settings s) {
        this.s = s;
        g = canvas.getGraphicsContext2D();
        scale = Math.min((canvas.getWidth() - 32) / (s.right() - s.left()),
                (canvas.getHeight() - 32) / (s.top() - s.bottom()));
        ox = canvas.getWidth() / 2 - (s.left() + s.right()) * scale / 2;
        oy = canvas.getHeight() / 2 + (s.bottom() + s.top()) * scale / 2;
    }

    /**
     * Переводит абсциссу в экранные координаты.
     *
     * @param x абсцисса в координатах рисунка
     * @return расстояние в пикселях от левого края холста по горизонтали
     */
    double px(double x) { return ox + x * scale; }

    /**
     * Переводит ординату в экранные координаты с учётом направления оси Y.
     *
     * @param y ордината в координатах рисунка
     * @return экранная координата в пикселях от верхнего края холста
     */
    double py(double y) { return oy - y * scale; }

    /**
     * Очищает холст, рисует область, при необходимости выводит сетку и обводит контуры по порядку.
     *
     * @param figures фигуры в порядке отрисовки
     * @throws NullPointerException если список или одна из фигур равны {@code null}
     */
    public void draw(List<Figure> figures) {
        g.setFill(Color.web("#eff1f3"));
        g.fillRect(0, 0, g.getCanvas().getWidth(), g.getCanvas().getHeight());
        double w = (s.right() - s.left()) * scale, h = (s.top() - s.bottom()) * scale;
        g.setFill(Color.WHITE);
        g.fillRect(px(s.left()), py(s.top()), w, h);
        if (s.grid()) grid();
        g.setStroke(Color.web("#83909a"));
        g.setLineWidth(1);
        g.strokeRect(px(s.left()), py(s.top()), w, h);
        g.save();
        g.beginPath();
        g.rect(px(s.left()), py(s.top()), w, h);
        g.clip();
        figures.forEach(this::outline);
        g.restore();
    }

    /** Рисует линии в кратных шагу мировых координатах, выделяет нулевые оси. */
    private void grid() {
        for (int x = Math.ceilDiv(s.left(), s.step()) * s.step(); x <= s.right(); x += s.step()) {
            gridPen(x);
            g.strokeLine(px(x), py(s.top()), px(x), py(s.bottom()));
        }
        for (int y = Math.ceilDiv(s.bottom(), s.step()) * s.step(); y <= s.top(); y += s.step()) {
            gridPen(y);
            g.strokeLine(px(s.left()), py(y), px(s.right()), py(y));
        }
    }

    /**
     * Задаёт цвет и толщину линии сетки. Координатные оси выделяет более тёмным цветом.
     *
     * @param coordinate координата линии сетки по соответствующей оси
     */
    private void gridPen(int coordinate) {
        g.setStroke(Color.web(coordinate == 0 ? "#88949e" : "#dce1e5"));
        g.setLineWidth(coordinate == 0 ? 1.2 : 0.7);
    }

    /**
     * Переводит размеры и положение фигуры в пиксели и рисует её контур.
     *
     * @param f фигура в координатах рисунка
     */
    private void outline(Figure f) {
        double x = px(f.x()), y = py(f.y()), a = f.a() * scale, b = f.b() * scale;
        double v = f.sign() * b;
        g.setStroke(Color.web(INKS[f.kind().ordinal()]));
        g.setLineWidth(1.7);
        switch (f.kind()) {
            case LINE -> g.strokeLine(x - a, y + v, x + a, y - v);
            case CIRCLE -> g.strokeOval(x - a, y - b, 2 * a, 2 * b);
            case RECT -> g.strokeRect(x - a, y - b, 2 * a, 2 * b);
            case TRIANGLE -> g.strokePolygon(new double[]{x-a, x+a, x},
                    new double[]{y+v, y+v, y-v}, 3);
            case TRAPEZOID -> g.strokePolygon(new double[]{x-a, x+a, x+a/2, x-a/2},
                    new double[]{y+v, y+v, y-v, y-v}, 4);
            case PARABOLA -> {
                g.beginPath();
                g.moveTo(x - a, y - v);
                g.quadraticCurveTo(x, y + 3*v, x + a, y - v);
                g.stroke();
            }
        }
    }
}
