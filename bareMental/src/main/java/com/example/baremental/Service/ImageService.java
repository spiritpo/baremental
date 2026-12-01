// Service/ImageService.java
package com.example.baremental.Service;

import com.example.baremental.Entity.Image;
import com.example.baremental.Entity.DiskTemplate;
import com.example.baremental.Entity.dto.VolumeToMasterDto;
import com.example.baremental.Entity.dto.ImageUploadDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ImageService {

    /**
     * 将卷提升为母盘
     */
    DiskTemplate promoteVolumeToMaster(VolumeToMasterDto dto);

    /**
     * 取消卷的母盘状态
     */
    boolean demoteVolumeFromMaster(String volumeName);


    /**
     * 上传镜像文件
     */
    Image uploadImage(MultipartFile file, ImageUploadDto uploadDto) throws IOException;

    /**
     * 更新镜像信息
     */
    Image updateImageInfo(Integer imageId, String name, String description);

    /**
     * 删除镜像
     */
    boolean deleteImage(Integer imageId);

    /**
     * 获取母盘列表
     */
    DiskTemplate[] getImportedImageList();

    /**
     * 从母盘导出镜像
     */
    boolean exportImage(Integer templateId, String fileName);

    /**
     * 删除母盘
     */
    boolean deleteMasterImage(Integer templateId);
    
    /**
     * 仅删除母盘数据库记录
     */
    boolean deleteMasterRecord(Integer templateId);

    /**
     * 获取所有镜像列表
     */
    Image[] getAllImages();

    /**
     * 获取单个镜像信息
     */
    Image getImageById(Integer imageId);

    /**
     * 获取单个母盘信息
     */
    DiskTemplate getDiskTemplateById(Integer templateId);
}
