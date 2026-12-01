// Controller/FileDownloadController.java
package com.example.baremental.Controller;

import com.example.baremental.Entity.Image;
import com.example.baremental.Service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/file")
public class FileDownloadController {

    @Autowired
    private ImageService imageService;

    /**
     * 流式下载文件
     */
    @GetMapping("/download/stream/{imageId}")
    public ResponseEntity<Object> streamDownload(@PathVariable Integer imageId) throws IOException {
        Image image = imageService.getImageById(imageId);
        if (image == null) {
            throw new IllegalArgumentException("镜像不存在或未导出");
        }

        File file = new File(image.getFilePath());
        if (!file.exists()) {
            throw new IOException("文件不存在");
        }

        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDisposition(ContentDisposition.parse("attachment; filename=\"" +
                URLEncoder.encode(image.getFileName(), StandardCharsets.UTF_8) + "\""));
        headers.setContentLength(file.length());

        // 创建流式响应
        FileInputStream fis = new FileInputStream(file);

        return ResponseEntity.ok()
                .headers(headers)
                .body(fis);
    }
}
