package ru.drawing;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Независимый от графической библиотеки генератор геометрии. */
public final class Generator {
    /** Строит ровно заказанное количество контуров. */
    public static List<Figure> generate(Settings s) {
        Random random = new Random(s.seed());
        List<Figure> result = new ArrayList<>();
        for (Kind kind : Kind.values())
            for (int i = 0; i < s.counts().get(kind.ordinal()); i++)
                result.add(next(s, kind, random));
        return List.copyOf(result);
    }

    /** Выбирает размеры, позицию и ориентацию очередной фигуры. */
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

    /** Равномерно выбирает центр в симметрично сжатом допустимом интервале. */
    private static double coordinate(int min, int max, double radius,
                                     double spread, Random random) {
        double middle = (min + max) / 2.0;
        return middle + (2 * random.nextDouble() - 1) * spread * ((max - min) / 2.0 - radius);
    }

    /** Утилитный класс. */
    private Generator() { }
}
