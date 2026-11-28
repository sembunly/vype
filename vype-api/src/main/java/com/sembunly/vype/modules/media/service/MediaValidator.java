package com.sembunly.vype.modules.media.service;

import com.sembunly.vype.common.exception.ApiException;
import com.sembunly.vype.modules.media.config.R2Properties;
import com.sembunly.vype.modules.media.entity.MediaAsset;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

@Component
public class MediaValidator {
    private record TypeRule(MediaAsset.MediaType mediaType, String extension) { }

    public record ValidatedMedia(
            MediaAsset.MediaType mediaType,
            String mimeType,
            String extension,
            long size,
            Integer width,
            Integer height,
            String checksum) { }

    private static final Map<String, TypeRule> TYPES = Map.of(
            "image/jpeg", new TypeRule(MediaAsset.MediaType.IMAGE, "jpg"),
            "image/png", new TypeRule(MediaAsset.MediaType.IMAGE, "png"),
            "image/gif", new TypeRule(MediaAsset.MediaType.IMAGE, "gif"),
            "video/mp4", new TypeRule(MediaAsset.MediaType.VIDEO, "mp4"),
            "video/quicktime", new TypeRule(MediaAsset.MediaType.VIDEO, "mov"),
            "video/webm", new TypeRule(MediaAsset.MediaType.VIDEO, "webm"));

    private final R2Properties properties;

    public MediaValidator(R2Properties properties) { this.properties = properties; }

    public ValidatedMedia validate(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() <= 0)
            throw ApiException.badRequest("EMPTY_FILE", "A non-empty media file is required");
        String mimeType = normalizeMime(file.getContentType());
        TypeRule rule = TYPES.get(mimeType);
        if (rule == null)
            throw ApiException.badRequest("UNSUPPORTED_MEDIA_TYPE", "Only supported image and video files may be uploaded");

        long maxSize = rule.mediaType() == MediaAsset.MediaType.IMAGE
                ? properties.maxImageSize().toBytes() : properties.maxVideoSize().toBytes();
        if (file.getSize() > maxSize)
            throw ApiException.badRequest("FILE_TOO_LARGE", "Media file exceeds the allowed size");

        try {
            byte[] header;
            try (InputStream input = file.getInputStream()) {
                header = input.readNBytes(16);
            }
            if (!matchesSignature(mimeType, header))
                throw ApiException.badRequest("INVALID_FILE_SIGNATURE", "File content does not match its media type");

            Integer width = null;
            Integer height = null;
            if (rule.mediaType() == MediaAsset.MediaType.IMAGE) {
                int[] dimensions = imageDimensions(file);
                width = dimensions[0];
                height = dimensions[1];
                if ((long) width * height > properties.maxImagePixels())
                    throw ApiException.badRequest("IMAGE_TOO_LARGE", "Image dimensions exceed the allowed pixel count");
            }
            return new ValidatedMedia(rule.mediaType(), mimeType, rule.extension(), file.getSize(),
                    width, height, checksum(file));
        } catch (IOException ex) {
            throw ApiException.badRequest("INVALID_MEDIA", "Media file could not be read");
        }
    }

    private int[] imageDimensions(MultipartFile file) throws IOException {
        try (InputStream input = file.getInputStream();
             ImageInputStream imageInput = ImageIO.createImageInputStream(input)) {
            if (imageInput == null) throw ApiException.badRequest("INVALID_IMAGE", "Image metadata is invalid");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);
            if (!readers.hasNext()) throw ApiException.badRequest("INVALID_IMAGE", "Image format is invalid");
            ImageReader reader = readers.next();
            try {
                reader.setInput(imageInput, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0)
                    throw ApiException.badRequest("INVALID_IMAGE", "Image dimensions are invalid");
                return new int[]{width, height};
            } finally {
                reader.dispose();
            }
        }
    }

    private String checksum(MultipartFile file) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream input = file.getInputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }

    private boolean matchesSignature(String mimeType, byte[] header) {
        return switch (mimeType) {
            case "image/jpeg" -> startsWith(header, 0xFF, 0xD8, 0xFF);
            case "image/png" -> startsWith(header, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A);
            case "image/gif" -> startsWithText(header, "GIF87a") || startsWithText(header, "GIF89a");
            case "video/mp4", "video/quicktime" -> header.length >= 12
                    && header[4] == 'f' && header[5] == 't' && header[6] == 'y' && header[7] == 'p';
            case "video/webm" -> startsWith(header, 0x1A, 0x45, 0xDF, 0xA3);
            default -> false;
        };
    }

    private boolean startsWith(byte[] source, int... signature) {
        if (source.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++)
            if ((source[i] & 0xFF) != signature[i]) return false;
        return true;
    }

    private boolean startsWithText(byte[] source, String signature) {
        return startsWith(source, signature.getBytes(StandardCharsets.US_ASCII));
    }

    private boolean startsWith(byte[] source, byte[] signature) {
        if (source.length < signature.length) return false;
        for (int i = 0; i < signature.length; i++)
            if (source[i] != signature[i]) return false;
        return true;
    }

    private String normalizeMime(String value) {
        if (value == null) return "";
        int parameters = value.indexOf(';');
        return (parameters >= 0 ? value.substring(0, parameters) : value).trim().toLowerCase(Locale.ROOT);
    }
}
