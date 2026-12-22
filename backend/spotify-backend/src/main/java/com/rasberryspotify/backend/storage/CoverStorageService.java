package com.rasberryspotify.backend.storage;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CoverStorageService {
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${spring.cloud.aws.s3.covers-bucket}")
    private String bucket;

    @Value("${spring.cloud.aws.s3.public-endpoint}")
    private String publicEndpoint;

    @PostConstruct
    protected void init() {
        if (!this.bucketExists(bucket)) {
            s3Client.createBucket(CreateBucketRequest.builder()
                    .bucket(bucket)
                    .build());
        }
    }

    public URI put(String key, Duration ttl) throws URISyntaxException {
        var request = PutObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .putObjectRequest(b ->
                        b.bucket(bucket).key(key))
                .build();

        return s3Presigner.presignPutObject(request)
                .url().toURI();
    }

    public void delete(String key) {
        if (key != null) {
            s3Client.deleteObject(b ->
                    b.bucket(bucket).key(key));
        }
    }

    public URI getPublicURL(String key) {
        String endpoint = publicEndpoint.replaceAll("/+$", "");

        return URI.create("%s/%s/%s".formatted(
            endpoint, bucket, key
        ));
    }

    public String generateKey(String extension) {
        return "%s.%s".formatted(UUID.randomUUID(), extension);
    }

    protected boolean bucketExists(String name) {
        try {
            s3Client.headBucket(HeadBucketRequest.builder()
                    .bucket(name)
                    .build());

            return true;
        } catch (NoSuchBucketException e) {
            return false;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }

            throw e;
        }
    }
}
