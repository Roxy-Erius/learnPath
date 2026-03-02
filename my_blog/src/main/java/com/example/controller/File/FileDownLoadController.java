package com.example.controller.File;


import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@Slf4j
@RequestMapping("/file/download")
public class FileDownLoadController {

    @GetMapping
    public ResponseEntity<Resource> downloadFile(){

        String resourcePath = "D:/exe/";
        String relativePath = "GETexe5" + "/" + "dist";

        Path basePath = Paths.get(resourcePath).normalize().toAbsolutePath();
        Path resolvedPath = basePath.resolve(relativePath).normalize();

        if(!resolvedPath.startsWith(basePath)){
            log.info("非法路径");
            return ResponseEntity.badRequest().build();
        }

        Path filePath = resolvedPath.resolve("main.exe").normalize();


        if(!filePath.toFile().exists()){
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(filePath);

        String fileName = "test.exe";
        HttpHeaders headers = new HttpHeaders();
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+","%20");
        headers.add(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);
        headers.add("Content-Type","application/octet-stream");

        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(filePath.toFile().length())
                .body(resource);
    }
}
