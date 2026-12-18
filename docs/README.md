# Javadoc · Генератор рисунка

[Файлы Javadoc](javadoc/) · [Скачать архив Javadoc](https://github.com/Jumon0/drawing/raw/refs/heads/main/docs/Drawing-javadoc.zip) · [Сборка через Gradle](../README.md#сборка-javadoc)

Для просмотра с поиском и навигацией откройте в браузере `docs/javadoc/index.html` из локальной копии проекта. Если скачали только архив документации, распакуйте его и откройте `javadoc/index.html`.

## Пакет `ru.drawing`

Ссылки в таблице ведут к исходному коду с комментариями Javadoc. В [каталоге HTML](javadoc/ru/drawing/) каждому типу соответствует отдельная страница.

| Тип | Назначение |
|---|---|
| [Launcher](../src/main/java/ru/drawing/Launcher.java) | Запускает приложение и проверяет аргументы командной строки. |
| [DrawingApp](../src/main/java/ru/drawing/DrawingApp.java) | Создаёт окно JavaFX, читает поля формы и обрабатывает действия пользователя. |
| [Settings](../src/main/java/ru/drawing/Settings.java) | Проверяет количество фигур, границы области, кучность и шаг сетки. Хранит зерно генератора. |
| [Kind](../src/main/java/ru/drawing/Kind.java) | Задаёт шесть видов фигур в порядке полей формы. |
| [Generator](../src/main/java/ru/drawing/Generator.java) | Вычисляет размеры, положение и ориентацию фигур. |
| [Figure](../src/main/java/ru/drawing/Figure.java) | Хранит вид фигуры, центр, половину ширины и высоты, ориентацию. |
| [Plot](../src/main/java/ru/drawing/Plot.java) | Переводит координаты в пиксели и рисует сетку и контуры на холсте. |
| [Png](../src/main/java/ru/drawing/Png.java) | Сохраняет снимок холста в PNG через временный файл. |

## Пример работы генератора

Метод `Generator.generate(Settings s)` возвращает неизменяемый список `List<Figure>`. Если задать количества `1, 2, 0, 0, 0, 0`, список будет содержать одну линию и две окружности.

Для каждой фигуры `next` выбирает размеры и ориентацию. Метод `coordinate` вычисляет положение центра по каждой оси с учётом размеров фигуры. При кучности 100 % центры всех фигур совпадают с серединой области.

Метод `Plot.draw(List<Figure> figures)` рисует фигуры в порядке списка. Для сохранения изображения приложение вызывает `Png.save(WritableImage image, Path target)`.
