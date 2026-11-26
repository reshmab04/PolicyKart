package com.secureinsure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.*;

class FileUploadValidatorTest {

    private FileUploadValidator validator;

    @BeforeEach
    void setUp() {
        validator = new FileUploadValidator();
    }

    @Test
    @DisplayName("Valid PDF file passes validation")
    void validPdf() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "document.pdf", "application/pdf", new byte[1024]);
        assertThatCode(() -> validator.validate(file)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Valid JPEG image passes validation")
    void validJpeg() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", new byte[2048]);
        assertThatCode(() -> validator.validate(file)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Empty file throws exception")
    void emptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.pdf", "application/pdf", new byte[0]);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("empty");
    }

    @Test
    @DisplayName("Null file throws exception")
    void nullFile() {
        assertThatThrownBy(() -> validator.validate(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Oversized file throws exception")
    void oversizedFile() {
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11 MB
        MockMultipartFile file = new MockMultipartFile(
                "file", "large.pdf", "application/pdf", largeContent);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("10MB");
    }

    @ParameterizedTest(name = "Blocked content type: {0}")
    @ValueSource(strings = {"application/x-sh", "application/javascript", "text/html", "application/x-executable"})
    @DisplayName("Blocked content types are rejected")
    void blockedContentTypes(String contentType) {
        MockMultipartFile file = new MockMultipartFile(
                "file", "malicious.pdf", contentType, new byte[100]);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type not allowed");
    }

    @ParameterizedTest(name = "Blocked extension: {0}")
    @ValueSource(strings = {"script.sh", "malware.exe", "page.html", "code.js", "batch.bat"})
    @DisplayName("Blocked file extensions are rejected")
    void blockedExtensions(String filename) {
        MockMultipartFile file = new MockMultipartFile(
                "file", filename, "application/pdf", new byte[100]);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("extension not allowed");
    }

    @Test
    @DisplayName("Path traversal in filename is rejected")
    void pathTraversal() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "../../../etc/passwd", "application/pdf", new byte[100]);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("path traversal");
    }

    @Test
    @DisplayName("Backslash in filename is rejected")
    void backslashInFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "..\\..\\config.pdf", "application/pdf", new byte[100]);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("path traversal");
    }

    @Test
    @DisplayName("Blank filename is rejected")
    void blankFilename() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "   ", "application/pdf", new byte[100]);
        assertThatThrownBy(() -> validator.validate(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid filename");
    }
}
