package ru.drawing;

import java.util.List;

/**
 * Хранит параметры одного рисунка. Границы области задаются целыми числами от −10 000 до 10 000.
 *
 * @param counts количество фигур каждого вида в порядке {@link Kind}, суммарно до 600
 * @param left левая граница области
 * @param right правая граница, строго больше левой
 * @param bottom нижняя граница области
 * @param top верхняя граница, строго больше нижней
 * @param density кучность расположения центров от 0 до 100 процентов
 * @param step шаг сетки от 1 до 20 000 единиц
 * @param grid признак отображения сетки
 * @param seed зерно для повторного построения рисунка
 */
public record Settings(List<Integer> counts, int left, int right, int bottom, int top,
                       int density, int step, boolean grid, long seed) {
    /**
     * Проверяет параметры и сохраняет неизменяемую копию списка количеств.
     *
     * @param counts количество фигур каждого вида в порядке {@link Kind}, суммарно до 600
     * @param left левая граница области
     * @param right правая граница, строго больше левой
     * @param bottom нижняя граница области
     * @param top верхняя граница, строго больше нижней
     * @param density кучность расположения центров от 0 до 100 процентов
     * @param step шаг сетки от 1 до 20 000 единиц
     * @param grid признак отображения сетки
     * @param seed зерно для повторного построения рисунка
     * @throws IllegalArgumentException если количество фигур, границы, кучность или шаг недопустимы либо видимая сетка содержит больше 120 шагов по любой оси
     * @throws NullPointerException если список количеств или один из его элементов равны {@code null}
     */
    public Settings {
        counts = List.copyOf(counts);
        if (counts.size() != Kind.values().length ||
                counts.stream().anyMatch(n -> n < 0 || n > 600) ||
                counts.stream().mapToInt(Integer::intValue).sum() > 600)
            throw new IllegalArgumentException("Число фигур: от 0 до 600 в сумме.");
        if (left < -10000 || right > 10000 || bottom < -10000 || top > 10000 ||
                left >= right || bottom >= top)
            throw new IllegalArgumentException("Границы: от −10000 до 10000, минимум меньше максимума.");
        if (density < 0 || density > 100)
            throw new IllegalArgumentException("Кучность: от 0 до 100 %.");
        if (step < 1 || step > 20000)
            throw new IllegalArgumentException("Шаг сетки: целое число от 1 до 20000.");
        if (grid && Math.max(right - left, top - bottom) > 120L * step)
            throw new IllegalArgumentException("Сетка слишком частая. Увеличьте шаг.");
    }
}
