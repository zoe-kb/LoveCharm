package com.lovecharm.frontend;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga de recursos (imágenes y fuentes) desde el classpath, con caché.
 * Nunca usa rutas relativas al sistema de archivos: todo pasa por
 * {@link ClassLoader#getResourceAsStream(String)}.
 */
public final class AssetLoader {
    private static final String IMAGES = "images/";
    private static final String FONT_PATH = "fonts/PressStart2P-Regular.ttf";

    private static final Map<String, BufferedImage> IMAGE_CACHE = new HashMap<>();
    private static final Map<Float, Font> FONT_CACHE = new HashMap<>();
    private static Font baseFont;

    private AssetLoader() {}

    /** Imagen del directorio resources/images (convertida a ARGB y cacheada). */
    public static synchronized BufferedImage image(String fileName) {
        return IMAGE_CACHE.computeIfAbsent(fileName, AssetLoader::readImage);
    }

    /** Retrato de un personaje; normaliza tildes: "Félix" → Felix.png. */
    public static BufferedImage portrait(String characterName) {
        String plain = Normalizer.normalize(characterName, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return image(plain + ".png");
    }

    /** Fuente pixel art al tamaño pedido; si el .ttf no está disponible usa una monoespaciada. */
    public static synchronized Font font(float size) {
        return FONT_CACHE.computeIfAbsent(size, s -> loadBaseFont().deriveFont(s));
    }

    private static Font loadBaseFont() {
        if (baseFont == null) {
            try (InputStream in = open(FONT_PATH)) {
                baseFont = in == null ? fallbackFont() : Font.createFont(Font.TRUETYPE_FONT, in);
            } catch (FontFormatException | IOException e) {
                baseFont = fallbackFont();
            }
        }
        return baseFont;
    }

    private static Font fallbackFont() {
        return new Font(Font.MONOSPACED, Font.BOLD, 12);
    }

    private static BufferedImage readImage(String fileName) {
        try (InputStream in = open(IMAGES + fileName)) {
            if (in == null) throw new IOException("Recurso no encontrado en el classpath: " + IMAGES + fileName);
            BufferedImage raw = ImageIO.read(in);
            BufferedImage argb = new BufferedImage(raw.getWidth(), raw.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = argb.createGraphics();
            g.drawImage(raw, 0, 0, null);
            g.dispose();
            return argb;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static InputStream open(String path) {
        return AssetLoader.class.getClassLoader().getResourceAsStream(path);
    }
}
