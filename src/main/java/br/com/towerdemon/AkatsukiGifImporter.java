package br.com.towerdemon;

import net.fabricmc.loader.api.FabricLoader;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;

/** Converts a user GIF into a Java 1.21.11 animated shield resource pack. */
public final class AkatsukiGifImporter {
    public static final int FRAME_SIZE = 256;
    public static final int MAX_FRAMES = 40;
    private static final long MAX_FILE_BYTES = 20L * 1024L * 1024L;
    private static final Path PACK = FabricLoader.getInstance().getGameDir()
        .resolve("resourcepacks").resolve("AKATSUKI-Shield-GIF");

    private AkatsukiGifImporter() {}

    public static String importGif(Path source) throws IOException {
        if (source == null || !Files.isRegularFile(source)) throw new IOException("Arquivo GIF não encontrado.");
        if (Files.size(source) > MAX_FILE_BYTES) throw new IOException("GIF muito grande. Limite: 20 MB.");

        int count;
        BufferedImage[] frames;
        try (ImageInputStream input = ImageIO.createImageInputStream(source.toFile())) {
            if (input == null) throw new IOException("Não foi possível abrir o GIF.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("O arquivo não parece ser um GIF válido.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, false, false);
                count = reader.getNumImages(true);
                if (count < 2) throw new IOException("O GIF precisa ter pelo menos 2 quadros.");
                if (count > MAX_FRAMES) throw new IOException("Limite de 40 quadros por GIF.");
                frames = new BufferedImage[count];
                for (int i = 0; i < count; i++) frames[i] = reader.read(i);
            } finally {
                reader.dispose();
            }
        }

        BufferedImage sheet = new BufferedImage(FRAME_SIZE, FRAME_SIZE * count, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = sheet.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            for (int i = 0; i < count; i++) {
                BufferedImage frame = frames[i];
                graphics.drawImage(frame, 0, i * FRAME_SIZE, FRAME_SIZE, FRAME_SIZE, null);
                frame.flush();
            }
        } finally {
            graphics.dispose();
        }

        Path textureDir = PACK.resolve("assets/minecraft/textures/entity");
        Files.createDirectories(textureDir);
        writeTexture(sheet, textureDir.resolve("shield_base.png"));
        writeTexture(sheet, textureDir.resolve("shield_base_nopattern.png"));
        // Keep the newer folder layout ready for clients that use the 26.x atlas path.
        Path newer = PACK.resolve("assets/minecraft/textures/entity/shield");
        Files.createDirectories(newer);
        writeTexture(sheet, newer.resolve("shield_base.png"));
        writeTexture(sheet, newer.resolve("shield_base_nopattern.png"));

        String metadata = "{\n  \"animation\": {\n    \"width\": " + FRAME_SIZE
            + ",\n    \"height\": " + FRAME_SIZE + ",\n    \"frametime\": 2\n  }\n}\n";
        Files.writeString(textureDir.resolve("shield_base.png.mcmeta"), metadata);
        Files.writeString(textureDir.resolve("shield_base_nopattern.png.mcmeta"), metadata);
        Files.writeString(newer.resolve("shield_base.png.mcmeta"), metadata);
        Files.writeString(newer.resolve("shield_base_nopattern.png.mcmeta"), metadata);

        String packMeta = "{\n  \"pack\": {\n    \"pack_format\": 75,\n    \"description\": \"AKATSUKI CLIENT - Escudo GIF\"\n  }\n}\n";
        Files.writeString(PACK.resolve("pack.mcmeta"), packMeta);
        sheet.flush();
        return "Importado: " + count + " quadros. Ative AKATSUKI-Shield-GIF em Opções > Pacotes de recursos e pressione F3+T.";
    }

    private static void writeTexture(BufferedImage sheet, Path destination) throws IOException {
        if (!ImageIO.write(sheet, "PNG", destination.toFile())) throw new IOException("Não foi possível salvar a textura PNG.");
    }

    public static Path getPackPath() { return PACK; }
}