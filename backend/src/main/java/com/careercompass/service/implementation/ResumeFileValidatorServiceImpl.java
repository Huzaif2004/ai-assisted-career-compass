package com.careercompass.service.implementation;

import java.io.IOException;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.careercompass.dto.response.ValidatedFileResponse;
import com.careercompass.exceptions.InvalidFileException;
import com.careercompass.service.ResumeFileValidatorService;

@Service
public class ResumeFileValidatorServiceImpl implements ResumeFileValidatorService {

    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    @Override
    public ValidatedFileResponse validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("No file uploaded");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFileException("File is larger than 5 MB");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new InvalidFileException("Could not read the uploaded file");
        }

        String originalName = file.getOriginalFilename();
        return new ValidatedFileResponse(bytes, detectExtension(bytes, originalName), sanitize(originalName));
    }

    
    private String detectExtension(byte[] b, String originalName) {
        if (startsWith(b, '%', 'P', 'D', 'F', '-')) {
            return "pdf";
        }
        String name = originalName == null ? "" : originalName.toLowerCase(Locale.ROOT);
        if (startsWith(b, 'P', 'K', 3, 4) && name.endsWith(".docx")) {
            return "docx";
        }
        throw new InvalidFileException("Only PDF and DOCX files are supported");
    }

    private boolean startsWith(byte[] b, int... prefix) {
        if (b.length < prefix.length)
            return false;
        for (int i = 0; i < prefix.length; i++) {
            if ((b[i] & 0xFF) != prefix[i])
                return false;
        }
        return true;
    }

    
    private String sanitize(String name) {
        String n = (name == null || name.isBlank()) ? "resume" : name;
        n = n.replaceAll("[\\r\\n\\\\/]", "_");
        return n.length() > 255 ? n.substring(0, 255) : n;
    }

}
