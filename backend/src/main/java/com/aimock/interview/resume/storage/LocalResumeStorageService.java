package com.aimock.interview.resume.storage;

import com.aimock.interview.common.exception.BadRequestException;
import com.aimock.interview.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Stores resume PDFs on the local filesystem under {@code <resumeDir>/<userId>/<uuid>.pdf}.
 * All paths are normalised and validated to stay within the base directory
 * (defence against path-traversal via the storage key).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalResumeStorageService implements ResumeStorageService {

    private final StorageProperties properties;

    @Override
    public String store(Long userId, byte[] content) {
        Path base = baseDir();
        String key = userId + "/" + UUID.randomUUID() + ".pdf";
        Path target = resolveWithinBase(base, key);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
            return key;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store resume file", e);
        }
    }

    @Override
    public byte[] read(String storageKey) {
        Path target = resolveWithinBase(baseDir(), storageKey);
        try {
            return Files.readAllBytes(target);
        } catch (IOException e) {
            throw new ResourceNotFoundException("Stored resume file not found: " + storageKey);
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            Files.deleteIfExists(resolveWithinBase(baseDir(), storageKey));
        } catch (IOException e) {
            log.warn("Failed to delete resume file {}: {}", storageKey, e.getMessage());
        }
    }

    private Path baseDir() {
        return Path.of(properties.getResumeDir()).toAbsolutePath().normalize();
    }

    private Path resolveWithinBase(Path base, String key) {
        Path resolved = base.resolve(key).normalize();
        if (!resolved.startsWith(base)) {
            throw new BadRequestException("Invalid storage path");
        }
        return resolved;
    }
}
