package ru.drawing;

/**
 * Геометрия контура до перевода на экран.
 * @param kind вид контура
 * @param x абсцисса центра рамки
 * @param y ордината центра рамки
 * @param a половина ширины рамки
 * @param b половина высоты рамки
 * @param sign ориентация по вертикали, −1 или +1
 */
public record Figure(Kind kind, double x, double y, double a, double b, int sign) { }
