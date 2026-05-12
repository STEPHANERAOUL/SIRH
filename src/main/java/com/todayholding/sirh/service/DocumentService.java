package com.todayholding.sirh.service;


import com.todayholding.sirh.dto.request.DocumentRequest;
import com.todayholding.sirh.dto.response.DocumentResponse;
import com.todayholding.sirh.model.Document;
import com.todayholding.sirh.model.Employee;
import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.DocumentRepository;
import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentService {
    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Path fileStorageLocation;

    @Autowired(required = false)
    private S3Client s3Client;

    @Autowired(required = false)
    private String fileStorageBucket;

    @Value("${file.storage.type:LOCAL}")
    private String storageType;

    @Value("${file.max-size:10485760}")
    private long maxFileSize;

    @Transactional
    public DocumentResponse uploadDocument(DocumentRequest documentRequest, MultipartFile file, String uploadedBy) throws IOException {
        if (file.isEmpty()) {
            throw new RuntimeException("Fichier vide");
        }

        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("La taille du fichier dépasse la limite autorisée (" + (maxFileSize / 1024 / 1024) + "MB)");
        }

        String fileType = file.getContentType();
        if (fileType == null) {
            fileType = "application/octet-stream";
        }

        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        String uniqueFileName = UUID.randomUUID() + "_" + fileName;

        String filePath;
        String fileUrl;

        if ("S3".equalsIgnoreCase(storageType) && s3Client != null) {
            filePath = "documents/" + uniqueFileName;
            fileUrl = "https://" + fileStorageBucket + ".s3.amazonaws.com/" + filePath;

            try (InputStream inputStream = file.getInputStream()) {
                s3Client.putObject(PutObjectRequest.builder()
                                .bucket(fileStorageBucket)
                                .key(filePath)
                                .build(),
                        RequestBody.fromInputStream(inputStream, file.getSize()));
            }
        } else {
            Path targetLocation = fileStorageLocation.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            filePath = targetLocation.toString();
            fileUrl = "/api/documents/download/" + uniqueFileName;
        }

        Document document = new Document();
        document.setName(fileName);
        document.setOriginalFileName(fileName);
        document.setType(fileType);
        document.setCategory(documentRequest.getCategory());
        document.setFileSize(file.getSize());
        document.setFilePath(filePath);
        document.setFileUrl(fileUrl);
        document.setStorageType(storageType);
        document.setUploadedAt(LocalDateTime.now());
        document.setUploadedBy(uploadedBy);
        document.setDescription(documentRequest.getDescription());
        document.setIsPublic(documentRequest.isPublic());
        document.setExpiryDate(documentRequest.getExpiryDate());

        if (documentRequest.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(documentRequest.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));
            document.setEmployee(employee);
        }

        if (documentRequest.getUserId() != null) {
            User user = userRepository.findById(documentRequest.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            document.setUser(user);
        }

        Document savedDocument = documentRepository.save(document);
        return mapToDocumentResponse(savedDocument);
    }

    public List<DocumentResponse> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    public List<DocumentResponse> getDocumentsByEmployeeId(Long employeeId) {
        return documentRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    public List<DocumentResponse> getDocumentsByUserId(Long userId) {
        return documentRepository.findByUserId(userId).stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    public List<DocumentResponse> getDocumentsByCategory(String category) {
        return documentRepository.findByCategory(category).stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    public Optional<DocumentResponse> getDocumentById(Long id) {
        return documentRepository.findById(id)
                .map(this::mapToDocumentResponse);
    }

    @Transactional
    public void deleteDocument(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if ("LOCAL".equalsIgnoreCase(document.getStorageType())) {
            try {
                Path filePath = Paths.get(document.getFilePath());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                throw new RuntimeException("Erreur lors de la suppression du fichier: " + e.getMessage());
            }
        } else if ("S3".equalsIgnoreCase(document.getStorageType()) && s3Client != null) {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(fileStorageBucket)
                    .key(document.getFilePath())
                    .build());
        }

        documentRepository.delete(document);
    }

    public byte[] downloadDocument(Long id) throws IOException {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        if ("LOCAL".equalsIgnoreCase(document.getStorageType())) {
            Path filePath = Paths.get(document.getFilePath());
            return Files.readAllBytes(filePath);
        } else if ("S3".equalsIgnoreCase(document.getStorageType()) && s3Client != null) {
            return s3Client.getObjectAsBytes(b -> b
                    .bucket(fileStorageBucket)
                    .key(document.getFilePath())
            ).asByteArray();
        } else {
            throw new RuntimeException("Type de stockage non supporté: " + document.getStorageType());
        }
    }

    public List<DocumentResponse> searchDocuments(Long employeeId, Long userId, String category, String name) {
        return documentRepository.searchDocuments(employeeId, userId, category, name).stream()
                .map(this::mapToDocumentResponse)
                .collect(Collectors.toList());
    }

    private DocumentResponse mapToDocumentResponse(Document document) {
        DocumentResponse response = modelMapper.map(document, DocumentResponse.class);
        if (document.getEmployee() != null) {
            response.setEmployeeId(document.getEmployee().getId());
            response.setEmployeeMatricule(document.getEmployee().getMatricule());
            response.setEmployeeName(document.getEmployee().getFirstName() + " " + document.getEmployee().getLastName());
        }
        if (document.getUser() != null) {
            response.setUserId(document.getUser().getId());
            response.setUsername(document.getUser().getUsername());
        }
        return response;
    }

    public String uploadSupportAttachment(MultipartFile file, Long id) {
        return uploadSupportAttachment(file,id);
    }

    public void deleteSupportAttachment(String filePath) {
    }

    public Document getFileUrl(String filePath) {
        return (Document) documentRepository.searchDocuments(filePath);
    }

    public void markDocumentAsSigned(String documentType, Long documentId, Long id) {
    }

    public void unmarkDocumentAsSigned(String documentType, Long documentId) {
    }

    public String saveReportFile(Long id, String fileName, byte[] reportData) {
        return null;
    }
}