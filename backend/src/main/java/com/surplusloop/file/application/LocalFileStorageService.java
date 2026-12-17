package com.surplusloop.file.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.file.StoredFileInfo;
import com.surplusloop.file.domain.FileType;
import com.surplusloop.file.domain.StoredFile;
import com.surplusloop.file.infrastructure.StoredFileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.util.UUID;

/**
 * Dosyaları yerel diske kaydeder (FR-FILE-01). Güvenlik:
 * - en fazla 5 MB; sadece JPEG/PNG/PDF
 * - gerçek tür magic bytes ile bulunur; beyan edilen Content-Type ve uzantı bununla uyuşmalı
 * - diskte UUID adı (kullanıcının dosya adı yol olarak hiç kullanılmaz → path traversal yok)
 */
@Slf4j
@Service
public class LocalFileStorageService implements FileStorageService {

    public static final long MAX_SIZE_BYTES = DataSize.ofMegabytes(5).toBytes();
    private static final int MAX_NAME_LENGTH = 255;

    private final StoredFileRepository repository;
    private final Path root;
    private final Clock clock;

    public LocalFileStorageService(StoredFileRepository repository,
                                   @Value("${surplusloop.storage.path}") String storagePath,
                                   Clock clock) {
        this.repository = repository;
        this.root = Path.of(storagePath).toAbsolutePath().normalize();
        this.clock = clock;
    }

    @Override
    @Transactional
    public StoredFileInfo store(MultipartFile file, Long uploaderId) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("EMPTY_FILE", "File is empty");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new ValidationException("FILE_TOO_LARGE", "File must be at most 5 MB");
        }
        String originalName = sanitizeName(file.getOriginalFilename());
        FileType type = detectType(file);
        if (file.getContentType() != null && !type.contentType().equalsIgnoreCase(file.getContentType())) {
            throw new ValidationException("FILE_TYPE_MISMATCH", "File content does not match its declared type");
        }
        if (!type.acceptsExtension(extensionOf(originalName))) {
            throw new ValidationException("FILE_TYPE_MISMATCH", "File extension does not match its content");
        }

        String storedName = UUID.randomUUID() + "." + type.primaryExtension();
        Path target = root.resolve(storedName);
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(root);
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store file", e);
        }
        deleteOnRollback(target);

        StoredFile saved = repository.save(new StoredFile(originalName, type.contentType(), file.getSize(),
                storedName, uploaderId, clock.instant()));
        return toInfo(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource load(Long fileId) {
        StoredFile f = find(fileId);
        Path path = root.resolve(f.getStoragePath()).normalize();
        if (!path.startsWith(root) || !Files.isReadable(path)) {
            throw new NotFoundException("File " + fileId + " content not found");
        }
        return new FileSystemResource(path);
    }

    @Override
    @Transactional(readOnly = true)
    public StoredFileInfo getInfo(Long fileId) {
        return toInfo(find(fileId));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(Long fileId) {
        return fileId != null && repository.existsById(fileId);
    }

    @Transactional(readOnly = true)
    public boolean isDocument(Long fileId) {
        return find(fileId).isDocument();
    }

    private StoredFile find(Long fileId) {
        return repository.findById(fileId).orElseThrow(() -> new NotFoundException("File " + fileId + " not found"));
    }

    private static FileType detectType(MultipartFile file) {
        byte[] head = new byte[FileType.MAX_SIGNATURE_LENGTH];
        try (InputStream in = file.getInputStream()) {
            int read = in.readNBytes(head, 0, head.length);
            byte[] actual = read == head.length ? head : java.util.Arrays.copyOf(head, read);
            return FileType.detect(actual).orElseThrow(() ->
                    new ValidationException("UNSUPPORTED_FILE_TYPE", "Only JPEG, PNG and PDF files are allowed"));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read file", e);
        }
    }

    private static String sanitizeName(String name) {
        String base = (name == null || name.isBlank()) ? "file" : Path.of(name.replace('\\', '/')).getFileName().toString();
        base = base.replaceAll("[\\p{Cntrl}\"]", "_");
        return base.length() > MAX_NAME_LENGTH ? base.substring(base.length() - MAX_NAME_LENGTH) : base;
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? null : name.substring(dot + 1);
    }

    /** DB kaydı geri alınırsa diske yazılan dosya da silinsin (yetim dosya kalmasın). */
    private static void deleteOnRollback(Path target) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    try {
                        Files.deleteIfExists(target);
                    } catch (IOException e) {
                        log.warn("Could not delete orphan file {}", target, e);
                    }
                }
            }
        });
    }

    private static StoredFileInfo toInfo(StoredFile f) {
        return new StoredFileInfo(f.getId(), f.getOriginalName(), f.getContentType(), f.getSizeBytes());
    }
}
