package ru.drawing;

import java.util.List;

/** Проверенный набор параметров одного рисунка. */
public record Settings(List<Integer> counts, int left, int right, int bottom, int top,
                       int density, int step, boolean grid, long seed) {
    /** Фиксирует список и проверяет допустимость всей конфигурации. */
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
