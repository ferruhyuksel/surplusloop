package com.surplusloop.file.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.file.StoredFileInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.UUID;

// file/application/FileStorageServiceStub.java  (sahibi Ferruh — gerçek gelince sil)
// Stub: dosyayı ./uploads/'a UUID ile yazar, stored_files'a INSERT eder; tip/boyut/içerik kontrolü YOK.
@Service
public class FileStorageServiceStub implements FileStorageService {
    private final JdbcTemplate jdbc;
    private final Path root;

    public FileStorageServiceStub(JdbcTemplate jdbc, @Value("${surplusloop.storage.path}") String storagePath) {
        this.jdbc = jdbc;
        this.root = Path.of(storagePath).toAbsolutePath().normalize();
    }

    public StoredFileInfo store(MultipartFile file, Long uploaderId) {
        if (file == null || file.isEmpty()) throw new ValidationException("File is empty");
        String original = file.getOriginalFilename() == null ? "file" : Path.of(file.getOriginalFilename()).getFileName().toString();
        String storedName = UUID.randomUUID().toString();
        try {
            Files.createDirectories(root);
            file.transferTo(root.resolve(storedName));
        } catch (IOException e) { throw new UncheckedIOException("Could not store file", e); }
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("""
                INSERT INTO stored_files(original_name, content_type, size_bytes, storage_path, uploaded_by)
                VALUES (?,?,?,?,?)""", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, original);
            ps.setString(2, contentType);
            ps.setLong(3, file.getSize());
            ps.setString(4, storedName);
            ps.setObject(5, uploaderId);
            return ps;
        }, keys);
        Long id = ((Number) keys.getKeys().get("id")).longValue();
        return new StoredFileInfo(id, original, contentType, file.getSize());
    }

    public Resource load(Long fileId) {
        String path = jdbc.queryForObject("SELECT storage_path FROM stored_files WHERE id=?", String.class, fileId);
        Path p = root.resolve(path).normalize();
        if (!Files.exists(p)) throw new NotFoundException("File " + fileId + " content not found");
        return new FileSystemResource(p);
    }

    public StoredFileInfo getInfo(Long fileId) {
        try {
            return jdbc.queryForObject("SELECT * FROM stored_files WHERE id=?", (rs, i) -> new StoredFileInfo(
                rs.getLong("id"), rs.getString("original_name"), rs.getString("content_type"), rs.getLong("size_bytes")), fileId);
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("File " + fileId + " not found"); }
    }

    public boolean exists(Long fileId) {
        Integer n = jdbc.queryForObject("SELECT count(*) FROM stored_files WHERE id=?", Integer.class, fileId);
        return n != null && n > 0;
    }
}
