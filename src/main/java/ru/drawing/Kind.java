package ru.drawing;

/** Шесть типов контуров в порядке полей формы. */
public enum Kind {
    LINE("Линии"), CIRCLE("Окружности"), RECT("Прямоугольники"),
    TRIANGLE("Треугольники"), PARABOLA("Параболы"), TRAPEZOID("Трапеции");

    final String label;

    /**
     * Сохраняет подпись поля количества фигур данного вида.
     *
     * @param label текст подписи в форме
     */
    Kind(String label) { this.label = label; }
}
