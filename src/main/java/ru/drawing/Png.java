package ru.drawing;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

/** Запись снимка в PNG с подготовкой временного файла в целевом каталоге. */
public final class Png {
    /**
     * Записывает снимок во временный файл в целевом каталоге и переносит его по указанному пути.
     *
     * @param image снимок холста с данными о прозрачности пикселей
     * @param target путь к PNG-файлу в существующем каталоге
     * @throws IOException если указан каталог, недоступен кодировщик PNG или возникла ошибка файловой операции
     * @throws SecurityException если доступ к файлу запрещён
     * @throws NullPointerException если снимок или путь равны {@code null}
     */
    public static void save(WritableImage image, Path target) throws IOException {
        Path absolute = target.toAbsolutePath().normalize();
        if (absolute.getParent() == null || Files.isDirectory(absolute))
            throw new IOException("Ожидается имя файла PNG, получен каталог.");
        int w = (int) image.getWidth(), h = (int) image.getHeight();
        int[] pixels = new int[w * h];
        image.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(),
                pixels, 0, w);
        BufferedImage bitmap = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        bitmap.setRGB(0, 0, w, h, pixels, 0, w);
        Path temp = Files.createTempFile(absolute.getParent(), "drawing-", ".tmp");
        try {
            if (!ImageIO.write(bitmap, "png", temp.toFile()))
                throw new IOException("Кодировщик PNG недоступен.");
            try {
                Files.move(temp, absolute, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** Утилитный класс. */
    private Png() { }
}
