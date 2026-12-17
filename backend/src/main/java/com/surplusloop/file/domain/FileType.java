package com.surplusloop.file.domain;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * İzin verilen dosya türleri ve imzaları (magic bytes). Yeni tür = yeni enum sabiti (Open/Closed).
 */
public enum FileType {
    JPEG("image/jpeg", Set.of("jpg", "jpeg"), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}),
    PNG("image/png", Set.of("png"), new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A}),
    PDF("application/pdf", Set.of("pdf"), new byte[]{'%', 'P', 'D', 'F', '-'});

    public static final int MAX_SIGNATURE_LENGTH = 8;

    private final String contentType;
    private final Set<String> extensions;
    private final byte[] signature;

    FileType(String contentType, Set<String> extensions, byte[] signature) {
        this.contentType = contentType;
        this.extensions = extensions;
        this.signature = signature;
    }

    public String contentType() {
        return contentType;
    }

    public String primaryExtension() {
        return this == JPEG ? "jpg" : extensions.iterator().next();
    }

    public boolean acceptsExtension(String ext) {
        return ext != null && extensions.contains(ext.toLowerCase(Locale.ROOT));
    }

    /** Dosyanın ilk byte'larından gerçek türü bulur (uzantıya/Content-Type'a güvenmez). */
    public static Optional<FileType> detect(byte[] head) {
        return Arrays.stream(values()).filter(t -> t.matches(head)).findFirst();
    }

    private boolean matches(byte[] head) {
        if (head == null || head.length < signature.length) {
            return false;
        }
        for (int i = 0; i < signature.length; i++) {
            if (head[i] != signature[i]) {
                return false;
            }
        }
        return true;
    }
}
