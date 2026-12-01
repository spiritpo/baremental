package com.example.baremental.Controller;

import com.example.baremental.Entity.DiskTemplate;
import com.example.baremental.Entity.Image;
import com.example.baremental.Entity.dto.VolumeToMasterDto;
import com.example.baremental.Entity.dto.ImageUpdateDto;
import com.example.baremental.Entity.dto.ImageUploadDto;
import com.example.baremental.Service.ImageService;
import com.example.baremental.Service.OperationLogService;
import com.example.baremental.Utils.ResponseUtil;
import com.example.baremental.annotation.OperationLog;
import com.example.baremental.common.ApiResponse;
import com.example.baremental.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/image")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 上传镜像（上传完成后自动创建/导入母盘）
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("volumeName") String volumeName,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("capacity") Integer capacity,
            @RequestParam("storageClusterName") String storageClusterName,
            @RequestParam(value = "storageClusterId", required = false) Integer storageClusterId,
            @RequestParam("createNodeCount") Integer createNodeCount) {

        try {
            ImageUploadDto uploadDto = new ImageUploadDto();
            uploadDto.setName(name);
            uploadDto.setVolumeName(volumeName);
            uploadDto.setDescription(description != null ? description : "");
            uploadDto.setCapacity(capacity);
            uploadDto.setStorageClusterName(storageClusterName);
            uploadDto.setStorageClusterId(storageClusterId);
            uploadDto.setCreateNodeCount(createNodeCount);

            Image image = imageService.uploadImage(file, uploadDto);
            Map<String, Object> result = new HashMap<>();
            result.put("imageId", image.getImageId());
            result.put("name", image.getName());
            result.put("filePath", image.getFilePath());

            return ResponseUtil.success("上传成功", result);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest("上传失败: " + e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("上传失败: " + e.getMessage());
        }
    }


    /**
     * 更新镜像信息
     */
    @PutMapping("/update")
    public ResponseEntity<ApiResponse<Image>> updateImageInfo(@RequestBody ImageUpdateDto updateDto) {
        try {
            Image updatedImage = imageService.updateImageInfo(
                    updateDto.getImageId(),
                    updateDto.getName(),
                    updateDto.getDescription()
            );
            if (updatedImage != null) {
                return ResponseUtil.success("镜像信息更新成功", updatedImage);
            } else {
                return ResponseUtil.error("镜像不存在");
            }
        } catch (Exception e) {
            return ResponseUtil.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 下载镜像文件（支持大文件和断点续传）
     */
    @GetMapping("/download/{imageId}")
    public ResponseEntity<StreamingResponseBody> downloadImage(@PathVariable Integer imageId, HttpServletRequest request) {
        try {
            Image image = imageService.getImageById(imageId);
            if (image == null) {
                return ResponseEntity.notFound().build();
            }

            File file = new File(image.getFilePath());
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            String range = request.getHeader("Range");
            String contentType = request.getServletContext().getMimeType(file.getAbsolutePath());
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            String fileNameRaw = image.getFileName();
            if (fileNameRaw == null || !fileNameRaw.toLowerCase().endsWith(".img")) {
                return ResponseEntity.status(400).build();
            }
            String fileName = URLEncoder.encode(fileNameRaw, StandardCharsets.UTF_8);
            String fileNameRFC = URLEncoder.encode(fileNameRaw, StandardCharsets.UTF_8).replace("+", "%20");
            long length = file.length();
            if (range != null && range.startsWith("bytes=")) {
                String part = range.substring(6);
                String[] arr = part.split("-");
                long start = 0;
                long end = length - 1;
                try {
                    if (arr.length > 0 && !arr[0].isBlank()) {
                        start = Long.parseLong(arr[0]);
                    }
                    if (arr.length > 1 && !arr[1].isBlank()) {
                        end = Long.parseLong(arr[1]);
                    }
                } catch (NumberFormatException ignore) {}
                if (start < 0 || start >= length || end < start) {
                    return ResponseEntity.status(416).header("Accept-Ranges", "bytes").build();
                }
                long rangeLen = end - start + 1;
                final long rangeStart = start;
                final long rangeEnd = end;
                final long totalLen = length;
                final File rangeFile = file;
                StreamingResponseBody body = outputStream -> {
                    FileInputStream is = new FileInputStream(rangeFile);
                    try {
                        long toSkip = rangeStart;
                        while (toSkip > 0) {
                            long skipped = is.skip(toSkip);
                            if (skipped <= 0) break;
                            toSkip -= skipped;
                        }
                        byte[] buffer = new byte[8192];
                        long remaining = rangeLen;
                        while (remaining > 0) {
                            int read = is.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                            if (read == -1) break;
                            outputStream.write(buffer, 0, read);
                            remaining -= read;
                        }
                        outputStream.flush();
                    } catch (IOException ex) {
                        recordCancelLog(request, image, rangeStart, rangeEnd, totalLen, "客户端中断");
                        throw ex;
                    } finally {
                        try { is.close(); } catch (IOException ignore) {}
                    }
                };
                BodyBuilder builder = ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .contentType(MediaType.parseMediaType(contentType))
                        .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + fileNameRFC)
                        .header("Accept-Ranges", "bytes")
                        .header("Content-Range", "bytes " + start + "-" + end + "/" + length)
                        .header("X-Content-Type-Options", "nosniff")
                        .header("Cache-Control", "no-store")
                        .contentLength(rangeLen);
                return builder.body(body);
            } else {
                Path filePath = Paths.get(image.getFilePath());
                final File fullFile = filePath.toFile();
                if (!fullFile.isFile()) {
                    return ResponseEntity.notFound().build();
                }
                final long fullLen = length;
                StreamingResponseBody body = outputStream -> {
                    FileInputStream is = new FileInputStream(fullFile);
                    try {
                        byte[] buffer = new byte[8192];
                        long remaining = fullLen;
                        while (remaining > 0) {
                            int read = is.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                            if (read == -1) break;
                            outputStream.write(buffer, 0, read);
                            remaining -= read;
                        }
                        outputStream.flush();
                    } catch (IOException ex) {
                        recordCancelLog(request, image, 0, fullLen - 1, fullLen, "客户端中断");
                        throw ex;
                    } finally {
                        try { is.close(); } catch (IOException ignore) {}
                    }
                };
                BodyBuilder builder = ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + fileNameRFC)
                        .header("Accept-Ranges", "bytes")
                        .header("X-Content-Type-Options", "nosniff")
                        .header("Cache-Control", "no-store")
                        .contentLength(length);
                return builder.body(body);
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 删除镜像
     */
    @DeleteMapping("/delete/{imageId}")
    public ResponseEntity<ApiResponse<String>> deleteImage(@PathVariable Integer imageId) {
        try {
            boolean success = imageService.deleteImage(imageId);
            if (success) {
                return ResponseUtil.success("镜像删除成功");
            } else {
                return ResponseUtil.error("镜像不存在或删除失败");
            }
        } catch (Exception e) {
            return ResponseUtil.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 将卷提升为母盘
     */
    @PostMapping("/promote")
    public ResponseEntity<ApiResponse<DiskTemplate>> promoteVolume(@RequestBody VolumeToMasterDto dto) {
        try {
            DiskTemplate diskTemplate = imageService.promoteVolumeToMaster(dto);
            return ResponseUtil.success("母盘设置成功", diskTemplate);
        } catch (IllegalArgumentException e) {
            return ResponseUtil.badRequest(e.getMessage());
        } catch (Exception e) {
            return ResponseUtil.error("母盘设置失败: " + e.getMessage());
        }
    }

    /**
     * 取消卷的母盘状态
     */
    @PostMapping("/demote")
    public ResponseEntity<ApiResponse<String>> demoteVolume(@RequestParam("volumeName") String volumeName) {
        try {
            boolean success = imageService.demoteVolumeFromMaster(volumeName);
            if (success) {
                return ResponseUtil.success("取消母盘成功");
            } else {
                return ResponseUtil.error("取消母盘失败或该卷不是母盘");
            }
        } catch (Exception e) {
            return ResponseUtil.error("取消母盘失败: " + e.getMessage());
        }
    }

    /**
     * 获取母盘列表
     */
    @GetMapping("/master/list")
    public ResponseEntity<ApiResponse<DiskTemplate[]>> getMasterImages() {
        try {
            DiskTemplate[] templates = imageService.getImportedImageList();
            return ResponseUtil.success("获取成功", templates);
        } catch (Exception e) {
            return ResponseUtil.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 从母盘导出/创建镜像
     */
    @PostMapping("/export/{templateId}")
    public ResponseEntity<ApiResponse<String>> exportImage(@PathVariable Integer templateId,
                                                           @RequestParam(value = "fileName", required = false) String fileName) {
        try {
            boolean success = imageService.exportImage(templateId, fileName);
            if (success) {
                return ResponseUtil.success("镜像导出成功");
            } else {
                return ResponseUtil.error("镜像导出失败");
            }
        } catch (Exception e) {
            return ResponseUtil.error("镜像导出失败: " + e.getMessage());
        }
    }

    /**
     * 删除母盘
     */
    @DeleteMapping("/master/delete/{templateId}")
    @OperationLog(operationType = "DELETE", operationModule = "母盘管理", operationDesc = "删除母盘")
    public ResponseEntity<ApiResponse<String>> deleteMasterImage(@PathVariable Integer templateId) {
        try {
            boolean success = imageService.deleteMasterImage(templateId);
            if (success) {
                return ResponseUtil.success("母盘删除成功");
            } else {
                return ResponseUtil.error("母盘不存在或删除失败");
            }
        } catch (Exception e) {
            return ResponseUtil.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 仅删除母盘数据库记录
     */
    @DeleteMapping("/master/delete-db/{templateId}")
    @OperationLog(operationType = "DELETE", operationModule = "母盘管理", operationDesc = "删除母盘数据库记录")
    public ResponseEntity<ApiResponse<String>> deleteMasterRecord(@PathVariable Integer templateId) {
        try {
            boolean success = imageService.deleteMasterRecord(templateId);
            if (success) {
                return ResponseUtil.success("母盘数据库记录删除成功");
            } else {
                return ResponseUtil.error("母盘不存在或删除失败");
            }
        } catch (Exception e) {
            return ResponseUtil.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有镜像列表
     */
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<Image[]>> getAllImages() {
        try {
            Image[] images = imageService.getAllImages();
            return ResponseUtil.success("获取成功", images);
        } catch (Exception e) {
            return ResponseUtil.error("获取失败: " + e.getMessage());
        }
    }

    /**
     * 获取单个镜像信息
     */
    @GetMapping("/{imageId}")
    public ResponseEntity<ApiResponse<Image>> getImage(@PathVariable Integer imageId) {
        try {
            Image image = imageService.getImageById(imageId);
            if (image == null) {
                return ResponseUtil.error("镜像不存在");
            }
            return ResponseUtil.success("获取成功", image);
        } catch (Exception e) {
            return ResponseUtil.error("获取失败: " + e.getMessage());
        }
    }

    private void recordCancelLog(HttpServletRequest request, Image image, long start, long end, long total, String result) {
        try {
            String bearerToken = request.getHeader("Authorization");
            String token = null;
            if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
                token = bearerToken.substring(7);
            }
            String username = "anonymous";
            Integer userId = null;
            if (token != null && jwtUtil.isValidToken(token)) {
                username = jwtUtil.getUsernameFromToken(token);
                userId = jwtUtil.getUserIdFromToken(token);
            }
            com.example.baremental.Entity.OperationLog log = new com.example.baremental.Entity.OperationLog();
            log.setLogId(UUID.randomUUID().toString().replace("-", ""));
            log.setUserId(userId);
            log.setUsername(username);
            log.setOperationType("DOWNLOAD");
            log.setOperationModule("镜像管理");
            log.setOperationDesc("下载取消");
            String params = String.format("{\"imageId\": %d, \"fileName\": \"%s\", \"range\": \"%d-%d\", \"size\": %d}",
                    image.getImageId(), image.getFileName(), start, end, total);
            log.setOperationParams(params);
            log.setOperationResult(result);
            log.setIpAddress(request.getRemoteAddr());
            log.setOperationTime(LocalDateTime.now());
            log.setStatus(0);
            operationLogService.saveLog(log);
        } catch (Exception ignore) {
        }
    }
}
