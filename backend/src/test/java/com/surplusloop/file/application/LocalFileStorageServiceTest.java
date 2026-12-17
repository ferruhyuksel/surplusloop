package com.surplusloop.file.application;

import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.file.domain.StoredFile;
import com.surplusloop.file.infrastructure.StoredFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

/** TC-FILE-01..06 */
@ExtendWith(MockitoExtension.class)
class LocalFileStorageServiceTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    static final byte[] PDF = "%PDF-1.7\n...".getBytes();
    static final byte[] EXE = {'M', 'Z', (byte) 0x90, 0, 3, 0, 0, 0};

    @Mock StoredFileRepository repository;
    @TempDir Path dir;
    LocalFileStorageService service;

    @BeforeEach
    void setUp() {
        service = new LocalFileStorageService(repository, dir.toString(), Clock.systemUTC());
        lenient().when(repository.save(any(StoredFile.class))).thenAnswer(i -> {
            StoredFile f = i.getArgument(0);
            ReflectionTestUtils.setField(f, "id", 1L);
            return f;
        });
    }

    @Test
    void validPngIsStoredUnderRandomName() throws Exception {
        var info = service.store(new MockMultipartFile("file", "demir.png", "image/png", PNG), 5L);

        assertThat(info.contentType()).isEqualTo("image/png");
        assertThat(info.originalName()).isEqualTo("demir.png");
        try (var files = Files.list(dir)) {
            assertThat(files.toList()).singleElement()
                    .satisfies(p -> assertThat(p.getFileName().toString()).matches("[0-9a-f-]{36}\\.png"));
        }
    }

    @Test
    void executableIsRejectedEvenIfRenamed() {
        assertThatThrownBy(() -> service.store(new MockMultipartFile("file", "virus.exe", "application/octet-stream", EXE), 5L))
                .isInstanceOf(ValidationException.class).hasFieldOrPropertyWithValue("code", "UNSUPPORTED_FILE_TYPE");
        assertThatThrownBy(() -> service.store(new MockMultipartFile("file", "virus.png", "image/png", EXE), 5L))
                .hasFieldOrPropertyWithValue("code", "UNSUPPORTED_FILE_TYPE");
    }

    @Test
    void fileOverFiveMegabytesIsRejected() {
        byte[] big = Arrays.copyOf(PDF, 6 * 1024 * 1024);
        assertThatThrownBy(() -> service.store(new MockMultipartFile("file", "big.pdf", "application/pdf", big), 5L))
                .hasFieldOrPropertyWithValue("code", "FILE_TOO_LARGE");
    }

    @Test
    void extensionOrDeclaredTypeNotMatchingContentIsRejected() {
        assertThatThrownBy(() -> service.store(new MockMultipartFile("file", "sertifika.pdf", "application/pdf", PNG), 5L))
                .hasFieldOrPropertyWithValue("code", "FILE_TYPE_MISMATCH");
        assertThatThrownBy(() -> service.store(new MockMultipartFile("file", "foto.png", "image/jpeg", PNG), 5L))
                .hasFieldOrPropertyWithValue("code", "FILE_TYPE_MISMATCH");
    }

    @Test
    void emptyFileIsRejected() {
        assertThatThrownBy(() -> service.store(new MockMultipartFile("file", "a.png", "image/png", new byte[0]), 5L))
                .hasFieldOrPropertyWithValue("code", "EMPTY_FILE");
    }

    @Test
    void pathTraversalInNameIsNeutralized() {
        var info = service.store(new MockMultipartFile("file", "../../etc/irsaliye.pdf", "application/pdf", PDF), 5L);

        assertThat(info.originalName()).isEqualTo("irsaliye.pdf");
        assertThat(dir.getParent().resolve("etc")).doesNotExist();
    }
}
