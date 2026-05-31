package com.aimock.interview.resume.storage;

/**
 * Binary storage for resume files. Abstracted so the local-disk implementation
 * can later be swapped for S3/GCS/Azure Blob without touching service code.
 */
public interface ResumeStorageService {

    /**
     * Persist file content and return an opaque storage key used to read/delete it later.
     */
    String store(Long userId, byte[] content);

    byte[] read(String storageKey);

    void delete(String storageKey);
}
