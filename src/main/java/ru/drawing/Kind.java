package ru.drawing;

/** Шесть типов контуров в порядке полей формы. */
public enum Kind {
    LINE("Линии"), CIRCLE("Окружности"), RECT("Прямоугольники"),
    TRIANGLE("Треугольники"), PARABOLA("Параболы"), TRAPEZOID("Трапеции");

    final String label;

    /** Сохраняет подпись счётчика. */
    Kind(String label) { this.label = label; }
}
