package com.surplusloop.file.api;

import com.surplusloop.common.exception.UnauthorizedException;
import com.surplusloop.contracts.file.StoredFileInfo;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.file.application.LocalFileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final LocalFileStorageService storage;
    private final CurrentUserProvider currentUser;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("isAuthenticated()")
    public StoredFileInfo upload(@RequestParam("file") MultipartFile file) {
        return storage.store(file, currentUser.currentUserId());
    }

    /** Görseller herkese açık; belgeler (PDF: sertifika, irsaliye, sahiplik) için giriş gerekir (Bölüm 8.2). */
    @GetMapping("/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        StoredFileInfo info = storage.getInfo(id);
        if (storage.isDocument(id) && !currentUser.isAuthenticated()) {
            throw new UnauthorizedException("Login required to view documents");
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(info.contentType()))
                .contentLength(info.sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                        .filename(info.originalName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(storage.load(id));
    }
}
