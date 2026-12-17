package com.jin.miracle.util;

import com.jin.miracle.file.FileType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.apache.commons.io.FilenameUtils.getExtension;

@Slf4j
public class FileUtils {

    private static String SUPABASE_URL;
    private static String SECRET_KEY;
    private static String BUCKET_NAME;

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    public static void init(String url, String secretKey, String bucket) {
        SUPABASE_URL = url;
        SECRET_KEY = secretKey;
        BUCKET_NAME = bucket;
    }

    public static String save(FileType type, MultipartFile file, String name) {
        String ext = getExtension(file.getOriginalFilename());
        String fullName = ext.isEmpty() ? name : name + "." + ext;
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        try {
            uploadToSupabase(type.getName(), fullName, file.getBytes(), contentType);
            return fullName;
        } catch (IOException e) {
            throw new RuntimeException("파일 읽기 중 오류가 발생했습니다.", e);
        }
    }

    public static String saveImgByUrl(String imageUrl, String name) {
        try {
            String extension = getExtension(imageUrl);
            if (extension.isEmpty() || extension.length() > 5) {
                extension = "jpg";
            }
            String fileName = name + "." + extension;

            URL url = new URL(imageUrl);
            URLConnection connection = url.openConnection();
            String contentType = connection.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                contentType = "image/jpeg";
            }

            try (InputStream in = connection.getInputStream()) {
                byte[] imageBytes = in.readAllBytes();
                uploadToSupabase(FileType.USER_DIR.getName(), fileName, imageBytes, contentType);
            }

            return fileName;
        } catch (Exception e) {
            log.error("외부 이미지 저장 중 오류 발생: {}", e.getMessage());
            return null;
        }
    }

    private static void uploadToSupabase(String subDir, String fileName, byte[] fileBytes, String contentType) {
        // 업로드 API: POST {SUPABASE_URL}/storage/v1/object/{bucket}/{subDir}/{fileName}
        String uploadUrl = String.format("%s/storage/v1/object/%s/%s/%s",
                SUPABASE_URL, BUCKET_NAME, subDir, fileName);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .header("apikey", SECRET_KEY)
                    .header("Authorization", "Bearer " + SECRET_KEY)
                    .header("Content-Type", contentType)
                    .header("x-upsert", "true")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(fileBytes))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Supabase 업로드 실패 [{}]: {}", response.statusCode(), response.body());
                throw new RuntimeException("스토리지 파일 업로드에 실패했습니다.");
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("스토리지 통신 중 오류가 발생했습니다.", e);
        }
    }

    public static String getPath(FileType type, String name) {
        if (name == null || name.isEmpty()) return "";
        return String.format("%s/storage/v1/object/public/%s/%s/%s",
                SUPABASE_URL, BUCKET_NAME, type.getName(), name);
    }
}