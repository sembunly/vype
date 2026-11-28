package com.sembunly.vype.modules.media.service;

import com.sembunly.vype.modules.media.config.R2Properties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.*;
import java.net.URI;
import java.util.Map;
import java.util.UUID;

@Service
public class R2StorageService {
    public static class StorageException extends RuntimeException {
        StorageException(String message, Throwable cause) { super(message, cause); }
    }

    private final S3Client client;
    private final S3Presigner presigner;
    private final R2Properties properties;

    public R2StorageService(S3Client client, S3Presigner presigner, R2Properties properties) {
        this.client = client;
        this.presigner = presigner;
        this.properties = properties;
    }

    public void upload(String objectKey, MultipartFile file, String mimeType, String checksum, UUID ownerId) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(properties.bucket())
                .key(objectKey)
                .contentType(mimeType)
                .contentLength(file.getSize())
                .cacheControl("private, no-store")
                .metadata(Map.of("sha256", checksum, "owner-id", ownerId.toString()))
                .build();
        try (InputStream input = file.getInputStream()) {
            client.putObject(request, RequestBody.fromInputStream(input, file.getSize()));
        } catch (IOException | S3Exception ex) {
            throw new StorageException("R2 upload failed", ex);
        }
    }

    public URI presignedGet(String objectKey, String mimeType) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(properties.bucket())
                .key(objectKey)
                .responseContentType(mimeType)
                .responseContentDisposition("inline")
                .build();
        try {
            return presigner.presignGetObject(GetObjectPresignRequest.builder()
                            .signatureDuration(properties.presignTtl())
                            .getObjectRequest(request)
                            .build())
                    .url().toURI();
        } catch (Exception ex) {
            throw new StorageException("R2 URL signing failed", ex);
        }
    }

    public void delete(String objectKey) {
        try {
            client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(properties.bucket()).key(objectKey).build());
        } catch (S3Exception ex) {
            throw new StorageException("R2 deletion failed", ex);
        }
    }

    public String bucket() { return properties.bucket(); }
}
