package com.rafu.local_cloud_storage.service;

import com.rafu.local_cloud_storage.config.properties.MinIOProperties;
import com.rafu.local_cloud_storage.domain.File;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;
import io.minio.http.Method;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.TimeUnit;

@Service
@lombok.RequiredArgsConstructor
public class MinioService {
    private static final Logger logger = LoggerFactory.getLogger(MinioService.class);

    private final MinioClient minioClient;
    private final MinIOProperties minioProperties;


    public String uploadFile(String objectName, MultipartFile file) {
        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioProperties.getDefaultBucket())
                            .object(objectName)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            logger.info("Arquivo '{}' enviado com sucesso", objectName);

            return getObjectUrl(objectName);

        } catch (Exception e) {
            logger.error("Erro ao enviar arquivo '{}'", objectName, e);
            throw new RuntimeException("Falha ao enviar arquivo", e);
        }
    }

    public String getObjectUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioProperties.getDefaultBucket())
                            .object(objectName)
                            .expiry(1, TimeUnit.DAYS)
                            .build()
            );
        }catch (Exception e){
            logger.error("Error ao recuperar link: {}", e);
            return null;
        }
    }

    public InputStream downloadFile(String objectName) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(minioProperties.getDefaultBucket())
                            .object(objectName)
                            .build()
            );
        } catch (Exception e) {
            logger.error("Erro ao baixar arquivo '{}'", objectName, e);
            throw new RuntimeException("Falha ao baixar arquivo", e);
        }
    }

    public void deleteFile(String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioProperties.getDefaultBucket())
                            .object(objectName)
                            .build()
            );
            logger.info("Arquivo '{}' deletado com sucesso", objectName);
        } catch (Exception e) {
            logger.error("Erro ao deletar arquivo '{}'", objectName, e);
            throw new RuntimeException("Falha ao deletar arquivo", e);
        }
    }

    public boolean fileExists(String objectName) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(minioProperties.getDefaultBucket())
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
