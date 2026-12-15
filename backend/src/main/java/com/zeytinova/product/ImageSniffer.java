package com.zeytinova.product;

import java.util.Arrays;
import java.util.Optional;

/**
 * Dosya türünü istemcinin bildirdiği Content-Type'a ya da dosya adına değil, dosyanın gerçek baytlarına (magic number)
 * bakarak belirler. SVG bilinçli olarak desteklenmez: içine script gömülebilir (XSS).
 */
final class ImageSniffer {

    record ImageType(String contentType, String extension) {
    }

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] RIFF = {'R', 'I', 'F', 'F'};
    private static final byte[] WEBP = {'W', 'E', 'B', 'P'};

    private ImageSniffer() {
    }

    static Optional<ImageType> detect(byte[] content) {
        if (startsWith(content, 0, JPEG)) {
            return Optional.of(new ImageType("image/jpeg", "jpg"));
        }
        if (startsWith(content, 0, PNG)) {
            return Optional.of(new ImageType("image/png", "png"));
        }
        if (startsWith(content, 0, RIFF) && startsWith(content, 8, WEBP)) {
            return Optional.of(new ImageType("image/webp", "webp"));
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] content, int offset, byte[] signature) {
        return content.length >= offset + signature.length
                && Arrays.equals(content, offset, offset + signature.length, signature, 0, signature.length);
    }
}
