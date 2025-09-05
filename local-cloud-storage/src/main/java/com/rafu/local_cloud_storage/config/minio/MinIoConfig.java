package com.rafu.local_cloud_storage.config.minio;

import com.rafu.local_cloud_storage.config.properties.MinIOProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class MinIoConfig {
    private final MinIOProperties properties;

    @Bean
    public MinioClient minioClient() {
        try {
            MinioClient minioClient = MinioClient.builder()
                    .endpoint(properties.getEndpoint())
                    .credentials(properties.getAccessKey(), properties.getSecretKey())
                    .build();

            log.info("MinIO Client configurado com sucesso para: {}", properties.getEndpoint());

            initializeMinio(minioClient);

            return minioClient;
        } catch (Exception e) {
            log.error("Erro ao configurar MinIO Client", e);
            throw new RuntimeException("Falha na configuração do MinIO", e);
        }
    }

    private void initializeMinio(MinioClient minioClient) {
        try {
            String bucketName = properties.getDefaultBucket();
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder()
                            .bucket(bucketName)
                            .build()
            );

            if (!bucketExists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder()
                                .bucket(bucketName)
                                .build()
                );
                log.info("Bucket '{}' criado com sucesso", bucketName);
            } else {
                log.info("Bucket '{}' já existe", bucketName);
            }

            log.info("MinIO inicializado com sucesso");
        } catch (Exception e) {
            log.warn("Não foi possível inicializar o bucket padrão: {}", e.getMessage());
        }
    }
}
