package com.careercompass.service;

public interface FileStorageService {
    
    void store(String storageKey, byte[] content);

    byte[] load(String storageKey);

    void delete(String storageKey);
}