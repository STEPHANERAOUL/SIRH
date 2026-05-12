package com.todayholding.sirh.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuration du stockage de fichiers (local ou cloud).
 */
@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${file.max-size:10485760}") // 10MB par défaut
    private long maxFileSize;

    /**
     * Initialisation du répertoire de stockage des fichiers.
     */
    @Bean
    public Path fileStorageLocation() throws IOException {
        Path path = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(path);
        return path;
    }

    /**
     * Configuration des sous-répertoires pour différents types de fichiers.
     */
    @Bean
    public FileStorageProperties fileStorageProperties() {
        return new FileStorageProperties(
                Paths.get(uploadDir, "documents").toAbsolutePath().normalize(),
                Paths.get(uploadDir, "signatures").toAbsolutePath().normalize(),
                Paths.get(uploadDir, "profiles").toAbsolutePath().normalize(),
                Paths.get(uploadDir, "reports").toAbsolutePath().normalize(),
                maxFileSize
        );
    }

    /**
     * Classe pour stocker les propriétés de stockage de fichiers.
     */
    public static class FileStorageProperties {
        private final Path documentsDir;
        private final Path signaturesDir;
        private final Path profilesDir;
        private final Path reportsDir;
        private final long maxFileSize;

        public FileStorageProperties(Path documentsDir, Path signaturesDir, Path profilesDir, Path reportsDir, long maxFileSize) {
            this.documentsDir = documentsDir;
            this.signaturesDir = signaturesDir;
            this.profilesDir = profilesDir;
            this.reportsDir = reportsDir;
            this.maxFileSize = maxFileSize;

            // Créer les répertoires s'ils n'existent pas
            try {
                Files.createDirectories(documentsDir);
                Files.createDirectories(signaturesDir);
                Files.createDirectories(profilesDir);
                Files.createDirectories(reportsDir);
            } catch (IOException e) {
                throw new RuntimeException("Impossible de créer les répertoires de stockage: " + e.getMessage(), e);
            }
        }

        public Path getDocumentsDir() {
            return documentsDir;
        }

        public Path getSignaturesDir() {
            return signaturesDir;
        }

        public Path getProfilesDir() {
            return profilesDir;
        }

        public Path getReportsDir() {
            return reportsDir;
        }

        public long getMaxFileSize() {
            return maxFileSize;
        }
    }
}
