package com.nevermiss.service.impl;

import com.nevermiss.config.MinioConfig;
import com.nevermiss.service.MinioStorageService;
import com.nevermiss.service.model.ObjectStorageResult;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MinIO 私有化对象存储引擎 (超级大水库)
 * 职责：
 * 负责接收来自飞书抽水机的 InputStream，并将其持久化到磁盘。
 * 自动管理 Bucket 初始化。
 * 隔离内网直传与公网分发，生成对外可访问的 URL。
 */
@Service
public class MinioStorageServiceImpl implements MinioStorageService {

    //架构亮点：利用原子类实现无锁状态标记，极大地提升了高并发下的检查效率
    private final AtomicBoolean bucketInitialized = new AtomicBoolean(false);

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket}")
    private String bucket;

    @Value("${minio.public-url:}")
    private String publicUrl;

    @Autowired
    private MinioClient minioClient;


    @Override
    public ObjectStorageResult upload(String objectName, InputStream inputStream, long objectSize, String contentType) {
        try {
            // 确保桶存在
            ensureBucketExists();
            // 构建上传参数
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName) //
                    // 兜底 MediaType，防止浏览器直接解析二进制乱码
                    .contentType(contentType == null || contentType.isBlank() ? "application/octet-stream" : contentType);

            //TODO: 重要知识点！
            //架构亮点：分片流式上传 (Multipart Upload)
            if (objectSize >= 0) {
                // 如果能从飞书拿到明确的 Content-Length，直接精准分配
                builder.stream(inputStream, objectSize, -1);
            } else {
                //兜底策略：如果飞书没给长度，按 10MB 一个分片进行盲传，完美防止大文件爆内存
                builder.stream(inputStream, -1, 10 * 1024 * 1024);
            }
            // 执行真正的网络 I/O 写入
            minioClient.putObject(builder.build());

            // 组装存储结果 (相对路径 + 绝对访问地址)
            String storagePath = bucket + "/" + objectName;
            return new ObjectStorageResult(storagePath, buildAccessUrl(objectName));

        } catch (Exception e) {
            throw new IllegalStateException("Failed to upload object to MinIO: " + objectName, e);
        }
    }

    /**
     * 性能与安全双保险：双重检查锁 (DCL) 保证 Bucket 只被初始化一次
     */
    private void ensureBucketExists() throws Exception {
        // 第一重检查：不用加锁，挡住 99.99% 的无效调用
        if (bucketInitialized.get()) {
            return;
        }

        synchronized (bucketInitialized) {
            // 第二重检查：防止多个线程同时通过了第一重检查，进入锁内部
            if (bucketInitialized.get()) {
                return;
            }

            // 真正的网络请求去查 MinIO
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            // 标记为已初始化，永久放行后续请求
            bucketInitialized.set(true);
        }
    }

    /**
     * 网络隔离：构建公网访问链接
     * 生产环境下，内网 endpoint 和外网 publicUrl 是分离的
     */
    private String buildAccessUrl(String objectName) {
        String base = publicUrl == null || publicUrl.isBlank()
                ? endpoint + "/" + bucket
                : publicUrl;
        return trimTrailingSlash(base) + "/" + objectName;
    }

    // 字符串去除尾部斜杠
    private String trimTrailingSlash(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}