package com.careercompass.dto.response;

public record ValidatedFileResponse(byte[] bytes, String extension, String originalFilename) {}