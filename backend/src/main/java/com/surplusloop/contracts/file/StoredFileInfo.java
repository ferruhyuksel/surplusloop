package com.surplusloop.contracts.file;

public record StoredFileInfo(Long id, String originalName, String contentType, long sizeBytes) {}
