package com.example.utils;

import cn.hutool.core.lang.UUID;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.example.config.AliOssPropertis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 阿里云 OSS 工具类
 * 因为不属于controller层也不属于service层，所以通过component注解来存放在IOC容器中
 */
@Component
public class AliOSSUtils {

    private final AliOssPropertis aliOssPropertis;
    @Autowired
    AliOSSUtils(AliOssPropertis aliOssPropertis) {
        this.aliOssPropertis = aliOssPropertis;
    }

    /**
     * 实现上传文件到OSS
     */
    public String upload(MultipartFile file) throws IOException {
        String endpoint = aliOssPropertis.getEndpoint();
        String accessKeyId = aliOssPropertis.getAccessKeyId();
        String accessKeySecret = aliOssPropertis.getAccessKeySecret();
        String bucketName = aliOssPropertis.getBucketName();


        /**
         * 获取文件上传流
         */
        InputStream inputStream = file.getInputStream();

        /**
         * 避免文件覆盖，生成唯一uuid
         */
        String originalFilename = file.getOriginalFilename();
        String fileName = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));

        /**
         * 上传文件到OSS
         *  oss会根据endpoint找出对应的region，例如https://oss-cn-beijing.aliyuncs.com，region是cn-beijing
         */
        OSS ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
        ossClient.putObject(bucketName, fileName, inputStream);

        /**
         * 生产文件url
         */
        String url = endpoint.split("//")[0] + "//" + bucketName + endpoint.split("//")[1] +"//" + fileName;

        ossClient.shutdown();
        return url;
    }
}
