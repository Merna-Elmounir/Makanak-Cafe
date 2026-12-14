package com.makanak.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import javafx.scene.image.Image;

/**
 * Stores Employer-selected product photos outside the database.
 * Existing sample images still load from the classpath.
 */
public final class ProductImageStorage {

    private ProductImageStorage() {
    }

    public static Path directory() {
        Path dir = Path.of(System.getProperty("user.home"), ".makanak-mcms", "product-images");
        try {
            Files.createDirectories(dir);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create the product image folder.", exception);
        }
        return dir;
    }

    public static String save(File file) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("Please choose a valid image file.");
        }
        String name = System.currentTimeMillis() + "-" + file.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path target = directory().resolve(name);
        try {
            Files.copy(file.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save the product image.", exception);
        }
        return name;
    }

    public static Image load(String fileName, double width, double height) {
        if (fileName == null || fileName.isBlank()) {
            return null;
        }
        Path extra = directory().resolve(fileName);
        if (Files.exists(extra)) {
            return new Image(extra.toUri().toString(), width, height, true, true, true);
        }
        var resource = ProductImageStorage.class.getResource("/com/makanak/images/products/" + fileName);
        if (resource == null) {
            return null;
        }
        return new Image(resource.toExternalForm(), width, height, true, true, true);
    }
}
