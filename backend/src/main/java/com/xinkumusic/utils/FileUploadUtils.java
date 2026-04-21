package com.xinkumusic.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.xinkumusic.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class FileUploadUtils {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Value("${file.access-url}")
    private String accessUrl;

    @Value("${file.music.path}")
    private String musicPath;

    @Value("${file.music.allowed-types}")
    private String musicAllowedTypes;

    @Value("${file.image.path}")
    private String imagePath;

    @Value("${file.image.allowed-types}")
    private String imageAllowedTypes;

    @Value("${file.avatar.path}")
    private String avatarPath;

    @Value("${file.avatar.allowed-types}")
    private String avatarAllowedTypes;

    private List<String> musicTypeList;
    private List<String> imageTypeList;
    private List<String> avatarTypeList;

    @PostConstruct
    public void init() {
        musicTypeList = Arrays.asList(musicAllowedTypes.split(","));
        imageTypeList = Arrays.asList(imageAllowedTypes.split(","));
        avatarTypeList = Arrays.asList(avatarAllowedTypes.split(","));
        
        createDirectory(uploadPath);
        createDirectory(uploadPath + musicPath);
        createDirectory(uploadPath + imagePath);
        createDirectory(uploadPath + avatarPath);
    }

    private void createDirectory(String path) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
            log.info("创建目录：{}", path);
        }
    }

    public String uploadMusic(MultipartFile file) {
        return uploadFile(file, musicPath, musicTypeList);
    }

    public String uploadImage(MultipartFile file) {
        return uploadFile(file, imagePath, imageTypeList);
    }

    public String uploadAvatar(MultipartFile file) {
        return uploadFile(file, avatarPath, avatarTypeList);
    }

    private String uploadFile(MultipartFile file, String subPath, List<String> allowedTypes) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = FileUtil.extName(originalFilename);
        
        if (StrUtil.isBlank(extension)) {
            throw new BusinessException("文件格式不合法");
        }
        
        extension = extension.toLowerCase();
        
        if (!allowedTypes.contains(extension)) {
            throw new BusinessException("不支持的文件格式，支持的格式：" + String.join(", ", allowedTypes));
        }

        String datePath = DateUtil.format(new Date(), "yyyy/MM/dd");
        String saveDir = uploadPath + subPath + datePath + "/";
        createDirectory(saveDir);

        String newFilename = IdUtil.simpleUUID() + "." + extension;
        String savePath = saveDir + newFilename;
        String relativePath = subPath + datePath + "/" + newFilename;

        try {
            file.transferTo(new File(savePath));
            log.info("文件上传成功：{}", savePath);
            return accessUrl + relativePath;
        } catch (IOException e) {
            log.error("文件上传失败：{}", e.getMessage(), e);
            throw new BusinessException("文件上传失败");
        }
    }

    public boolean deleteFile(String fileUrl) {
        if (StrUtil.isBlank(fileUrl)) {
            return false;
        }

        try {
            String relativePath = fileUrl.replace(accessUrl, "");
            String fullPath = uploadPath + relativePath;
            
            File file = new File(fullPath);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (deleted) {
                    log.info("文件删除成功：{}", fullPath);
                } else {
                    log.warn("文件删除失败：{}", fullPath);
                }
                return deleted;
            } else {
                log.warn("文件不存在：{}", fullPath);
                return true;
            }
        } catch (Exception e) {
            log.error("删除文件异常：{}", e.getMessage(), e);
            return false;
        }
    }

    public String getUploadPath() {
        return uploadPath;
    }

    public String getAccessUrl() {
        return accessUrl;
    }
}
