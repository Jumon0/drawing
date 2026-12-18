package ru.drawing;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Независимый от графической библиотеки генератор геометрии. */
public final class Generator {
    /**
     * Строит фигуры в порядке перечисления {@link Kind}. При одинаковых параметрах и зерне результат повторяется.
     *
     * @param s проверенные параметры рисунка
     * @return неизменяемый список фигур в заданном количестве для каждого вида
     * @throws NullPointerException если {@code s} равен {@code null}
     */
    public static List<Figure> generate(Settings s) {
        Random random = new Random(s.seed());
        List<Figure> result = new ArrayList<>();
        for (Kind kind : Kind.values())
            for (int i = 0; i < s.counts().get(kind.ordinal()); i++)
                result.add(next(s, kind, random));
        return List.copyOf(result);
    }

    /**
     * Выбирает размеры, положение и ориентацию фигуры. Для окружности обе полуоси равны.
     *
     * @param s параметры области и кучности
     * @param kind вид создаваемой фигуры
     * @param random общий генератор случайных чисел для рисунка
     * @return фигура в координатах заданной области
     */
    private static Figure next(Settings s, Kind kind, Random random) {
        double side = Math.min(s.right() - s.left(), s.top() - s.bottom());
        double a = side * (0.025 + 0.045 * random.nextDouble());
        double h = side * (0.025 + 0.045 * random.nextDouble());
        double b = kind == Kind.CIRCLE ? a : h;
        double spread = 1 - s.density() / 100.0;
        double x = coordinate(s.left(), s.right(), a, spread, random);
        double y = coordinate(s.bottom(), s.top(), b, spread, random);
        return new Figure(kind, x, y, a, b, random.nextBoolean() ? 1 : -1);
    }

    /**
     * Выбирает координату центра так, чтобы фигура помещалась между границами области.
     *
     * @param min нижняя граница по выбранной оси
     * @param max верхняя граница по выбранной оси
     * @param radius половина размера фигуры вдоль этой оси
     * @param spread доля допустимого разброса от 0 до 1. При нуле центр совпадает с серединой интервала
     * @param random генератор случайных чисел
     * @return координата центра фигуры по выбранной оси
     */
    private static double coordinate(int min, int max, double radius,
                                     double spread, Random random) {
        double middle = (min + max) / 2.0;
        return middle + (2 * random.nextDouble() - 1) * spread * ((max - min) / 2.0 - radius);
    }

    /** Утилитный класс. */
    private Generator() { }
}
