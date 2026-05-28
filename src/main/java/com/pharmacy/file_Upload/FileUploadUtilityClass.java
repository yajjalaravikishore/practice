package com.pharmacy.file_Upload;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUploadUtilityClass {

    public String BASE_URL = "https://images.iott.co.in/pharmacy/";
    public String BASE_PATH = "C://ecomData//pharmacy";
    
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB in bytes
    private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif", "image/jpg"};
    private static final String[] ALLOWED_VIDEO_TYPES = {"video/mp4", "video/mpeg"};

   public String uploadImage(MultipartFile file) throws IOException {
    if (file.isEmpty()) {
        throw new IOException("Cannot upload an empty file.");
    }
    if (file.getSize() > MAX_FILE_SIZE) {
        throw new IOException("File size exceeds limit of 10MB: " + file.getOriginalFilename());
    }
    String contentType = file.getContentType();
    boolean isValidType = false;
    for (String allowedType : ALLOWED_IMAGE_TYPES) {
        if (allowedType.equalsIgnoreCase(contentType)) {
            isValidType = true;
            break;
        }
    }
    for (String allowedType : ALLOWED_VIDEO_TYPES) {
        if (allowedType.equalsIgnoreCase(contentType)) {
            isValidType = true;
            break;
        }
    }
    if (!isValidType) {
        throw new IOException("Unsupported file type: " + contentType);
    }
    Path uploadDirPath = Paths.get(BASE_PATH);
    if (!Files.exists(uploadDirPath)) {
        Files.createDirectories(uploadDirPath);
    }
    String originalFileName = file.getOriginalFilename();
    String extension = "";
    String baseName = "";
    int dotIndex = originalFileName.lastIndexOf(".");
    if (dotIndex >= 0) {
        extension = originalFileName.substring(dotIndex);
        baseName = originalFileName.substring(0, dotIndex);
    } else {
        baseName = originalFileName;
    }
    baseName = baseName.replaceAll("[^a-zA-Z0-9]", "_");
    String fileName = System.currentTimeMillis() + "_" + baseName + extension;
    Path destinationPath = Paths.get(BASE_PATH, fileName);
    try (InputStream inputStream = file.getInputStream()) { // Use try-with-resources
        Files.copy(inputStream, destinationPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
    return BASE_URL + fileName;
   }
    public void deleteImage(String imageUrl) {
        try {
            String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(BASE_PATH, fileName);
            Files.deleteIfExists(filePath);
        } catch (Exception e) {
            System.out.println("Error deleting image: " + e.getMessage());
        }
    }
}