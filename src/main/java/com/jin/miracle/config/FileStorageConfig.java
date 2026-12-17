package com.jin.miracle.config;

import com.jin.miracle.util.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileStorageConfig {

    public FileStorageConfig(
            @Value("${supabase.url}") String url,
            @Value("${supabase.secret-key}") String secretKey,
            @Value("${supabase.bucket}") String bucket
    ) {
        FileUtils.init(url, secretKey, bucket);
    }
}