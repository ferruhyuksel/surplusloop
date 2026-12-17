package com.surplusloop.contracts.file;

public interface FileStorageService {
    StoredFileInfo store(org.springframework.web.multipart.MultipartFile file, Long uploaderId); // tip/boyut hatası => ValidationException
    org.springframework.core.io.Resource load(Long fileId);
    StoredFileInfo getInfo(Long fileId);
    boolean exists(Long fileId);
}
