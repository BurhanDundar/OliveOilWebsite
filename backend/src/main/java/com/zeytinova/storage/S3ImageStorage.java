package com.zeytinova.storage;

import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/** S3 uyumlu (AWS S3, Cloudflare R2, MinIO) depolama. Yüklenen nesneler değişmez anahtarla saklandığından uzun süre önbelleğe alınır. */
class S3ImageStorage implements ImageStorage, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(S3ImageStorage.class);
    private static final String IMMUTABLE_CACHE = "public, max-age=31536000, immutable";

    private final S3Client client;
    private final String bucket;
    private final String publicBaseUrl;

    S3ImageStorage(StorageProperties properties) {
        this.bucket = properties.bucket();
        this.publicBaseUrl = properties.publicBaseUrl().replaceAll("/+$", "");
        var builder = S3Client.builder()
                .httpClient(UrlConnectionHttpClient.create())
                .region(Region.of(properties.region()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(properties.accessKey(), properties.secretKey())))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(properties.pathStyleAccess()).build());
        if (properties.endpoint() != null && !properties.endpoint().isBlank()) {
            builder.endpointOverride(URI.create(properties.endpoint()));
        }
        this.client = builder.build();
        if (properties.createBucketIfMissing()) {
            prepareBucket();
        }
    }

    /** Depolama o an kapalıysa uygulama yine de açılır; yükleme istekleri 503 ile reddedilir. */
    private void prepareBucket() {
        try {
            createBucketIfMissing();
        } catch (SdkException e) {
            log.warn("Görsel bucket'ı hazırlanamadı, depolama erişilebilir olunca yeniden deneyin: {}", e.getMessage());
        }
    }

    @Override
    public String store(String key, byte[] content, String contentType) {
        try {
            client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(contentType)
                    .cacheControl(IMMUTABLE_CACHE).build(), RequestBody.fromBytes(content));
        } catch (SdkException e) {
            log.error("Görsel yüklenemedi: {}", key, e);
            throw new StorageUnavailableException("Görsel depolamaya yazılamadı.");
        }
        return publicBaseUrl + "/" + key;
    }

    @Override
    public void delete(String key) {
        try {
            client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (S3Exception e) {
            log.warn("Görsel silinemedi (yetim nesne kalmış olabilir): {}", key, e);
        }
    }

    @Override
    public void close() {
        client.close();
    }

    /** Yalnızca yerel MinIO için: bucket'ı oluşturur ve nesnelerin okunabilmesi için herkese okuma izni verir. */
    private void createBucketIfMissing() {
        try {
            client.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
        } catch (NoSuchBucketException e) {
            client.createBucket(b -> b.bucket(bucket));
            client.putBucketPolicy(b -> b.bucket(bucket).policy(publicReadPolicy()));
            log.info("Görsel bucket'ı oluşturuldu: {}", bucket);
        } catch (S3Exception e) {
            if (e.statusCode() != 404) {
                throw e;
            }
            client.createBucket(b -> b.bucket(bucket));
            client.putBucketPolicy(b -> b.bucket(bucket).policy(publicReadPolicy()));
            log.info("Görsel bucket'ı oluşturuldu: {}", bucket);
        }
    }

    private String publicReadPolicy() {
        return """
                {"Version":"2012-10-17","Statement":[{"Effect":"Allow","Principal":"*","Action":["s3:GetObject"],"Resource":["arn:aws:s3:::%s/*"]}]}"""
                .formatted(bucket);
    }
}
