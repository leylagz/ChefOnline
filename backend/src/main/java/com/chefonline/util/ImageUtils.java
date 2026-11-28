package com.chefonline.util;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

public final class ImageUtils {

    private ImageUtils() {
    }

    public static String validateImage(byte[] bytes) {

        try (var input = new MemoryCacheImageInputStream(
                new ByteArrayInputStream(bytes))) {

            var readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw invalidImage();
            }

            var reader = readers.next();

            try {

                reader.setInput(input, true, true);

                String format = reader.getFormatName()
                        .toLowerCase(Locale.ROOT);

                String mimeType = switch (format) {
                    case "jpeg", "jpg" -> "image/jpeg";
                    case "png" -> "image/png";
                    default -> throw invalidImage();
                };

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0
                        || width > 4000 || height > 4000
                        || (long) width * height > 12_000_000) {

                    throw invalidImage();
                }

                if (reader.read(0) == null) {
                    throw invalidImage();
                }

                return mimeType;

            } finally {
                reader.dispose();
            }

        } catch (IOException | RuntimeException e) {
            throw invalidImage();
        }
    }

    public static byte[] readFile(MultipartFile file) {

        if (file == null || file.isEmpty()
                || file.getSize() > 5 * 1024 * 1024) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Image must be between 1 byte and 5 MB");
        }

        try {
            return file.getBytes();

        } catch (IOException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot read image");
        }
    }

    public static String calculateHash(byte[] bytes) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            return HexFormat.of()
                    .formatHex(digest.digest(bytes));

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 unavailable", e);
        }
    }

    private static ResponseStatusException invalidImage() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or unsupported image");
    }
}
