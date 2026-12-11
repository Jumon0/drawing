package ru.drawing;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class GeneratorTest {
    private static final List<Integer> COUNTS = List.of(1, 2, 3, 4, 5, 6);

    /** Создаёт стандартную тестовую область. */
    private Settings config(List<Integer> n, int density, long seed) {
        return new Settings(n, -100, 100, -60, 60, density, 20, true, seed);
    }

    /** Проверяет каждый тип отдельно и повторяемость последовательности. */
    @Test void exactCountsAndRepeat() {
        var s = config(COUNTS, 35, 28);
        var actual = Generator.generate(s);
        for (Kind k : Kind.values())
            assertEquals(COUNTS.get(k.ordinal()).longValue(),
                    actual.stream().filter(f -> f.kind() == k).count());
        assertEquals(actual, Generator.generate(s));
        assertNotEquals(actual, Generator.generate(config(COUNTS, 35, 29)));
    }

    /** Размеры положительны, окружности круглые, рамки внутри смещённой области. */
    @Test void geometryInsideOffsetDomain() {
        for (int seed = -100; seed < 100; seed++) {
            Settings s = new Settings(COUNTS, 500, 530, -17, -10, 4, 3, true, seed);
            for (Figure f : Generator.generate(s)) {
                assertTrue(f.a() > 0 && f.b() > 0);
                assertTrue(f.x()-f.a() >= s.left() && f.x()+f.a() <= s.right());
                assertTrue(f.y()-f.b() >= s.bottom() && f.y()+f.b() <= s.top());
                if (f.kind() == Kind.CIRCLE) assertEquals(f.a(), f.b());
            }
        }
    }

    /** Проверяет сжатие всех центров относительно середины области. */
    @Test void densityContractsCentersOnly() {
        var open = Generator.generate(config(COUNTS, 0, 28));
        for (int density : List.of(25, 50, 75, 100)) {
            var tight = Generator.generate(config(COUNTS, density, 28));
            for (int i = 0; i < open.size(); i++) {
                Figure f = open.get(i), t = tight.get(i);
                assertEquals(f.x()*(1-density/100.0), t.x(), 1e-12);
                assertEquals(f.y()*(1-density/100.0), t.y(), 1e-12);
                assertEquals(f.a(), t.a());
                assertEquals(f.b(), t.b());
                assertEquals(f.sign(), t.sign());
            }
        }
    }

    /** Изменение шага и видимости сетки сохраняет геометрию. */
    @Test void gridIndependent() {
        var other = new Settings(COUNTS,-100,100,-60,60,35,3,false,28);
        assertEquals(Generator.generate(config(COUNTS,35,28)), Generator.generate(other));
    }

    /** Принимаются оба края диапазона количества. */
    @Test void quantityLimits() {
        assertTrue(Generator.generate(config(Collections.nCopies(6,0),0,0)).isEmpty());
        assertEquals(600, Generator.generate(config(Collections.nCopies(6,100),100,1)).size());
    }

    /** Проверяет центр смещённой области и защиту списка от изменения. */
    @Test void translatedCenterAndImmutableCounts() {
        var input = new ArrayList<>(COUNTS);
        var s = new Settings(input, 3, 10, -8, -3, 100, 1, true, Long.MIN_VALUE);
        input.set(0, 0);
        assertEquals(1, s.counts().getFirst());
        for (var f : Generator.generate(s)) {
            assertEquals(6.5, f.x());
            assertEquals(-5.5, f.y());
        }
    }

    /** Проверяет точную границу разрешения сетки и выключенную сетку. */
    @Test void gridAtThreshold() {
        assertDoesNotThrow(() -> new Settings(COUNTS,0,120,0,1,0,1,true,0));
        assertDoesNotThrow(() -> new Settings(COUNTS,0,121,0,1,0,1,false,0));
    }

    /** Перенос области сохраняет размеры и сдвигает каждую рамку на тот же вектор. */
    @Test void translationPreservesGeometry() {
        var base = Generator.generate(config(COUNTS, 35, 28));
        var s = new Settings(COUNTS, 133, 333, -91, 29, 35, 20, true, 28);
        var moved = Generator.generate(s);
        for (int i = 0; i < base.size(); i++) {
            Figure before = base.get(i), after = moved.get(i);
            assertEquals(before.x() + 233, after.x(), 1e-12);
            assertEquals(before.y() - 31, after.y(), 1e-12);
            assertEquals(before.a(), after.a());
            assertEquals(before.b(), after.b());
        }
    }

    /** Проверяет крайние допустимые координаты при минимальной высоте области. */
    @Test void extremeAspectRatio() {
        var s = new Settings(COUNTS, -10000, 10000, 9999, 10000, 0, 20000, true, 0);
        for (var f : Generator.generate(s)) {
            assertTrue(f.y() - f.b() >= 9999 && f.y() + f.b() <= 10000);
            assertTrue(f.a() >= 0.025 && f.a() < 0.0700000001);
        }
    }

    /** Отбрасываются некорректные границы, проценты и шаги. */
    @ParameterizedTest
    @CsvSource({"0,0,0,1,1,1", "3,2,0,1,1,1", "0,1,0,0,1,1",
            "-10001,1,0,1,0,1000", "0,10001,0,1,0,1000",
            "0,1,-10001,1,0,1000", "0,1,0,10001,0,1000",
            "0,1,0,1,-1,1", "0,1,0,1,101,1", "0,1,0,1,0,0",
            "0,1,0,1,0,20001", "0,121,0,1,0,1"})
    void invalidSettings(int l, int r, int b, int t, int density, int step) {
        assertThrows(IllegalArgumentException.class,
                () -> new Settings(COUNTS,l,r,b,t,density,step,true,0));
    }

    /** Отбрасываются неверное число счётчиков, отрицательный элемент и сумма 601. */
    @Test void invalidCounts() {
        for (var n : List.of(List.of(1), List.of(-1,0,0,0,0,0), List.of(600,1,0,0,0,0)))
            assertThrows(IllegalArgumentException.class, () -> config(n,0,0));
    }
}
