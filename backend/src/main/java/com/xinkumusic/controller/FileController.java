package com.xinkumusic.controller;

import com.xinkumusic.common.Result;
import com.xinkumusic.utils.FileUploadUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "文件模块")
@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private FileUploadUtils fileUploadUtils;

    @ApiOperation("上传音乐文件")
    @PostMapping("/upload/music")
    public Result<Map<String, String>> uploadMusic(@RequestParam("file") MultipartFile file) {
        String url = fileUploadUtils.uploadMusic(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("filename", file.getOriginalFilename());
        return Result.success("上传成功", result);
    }

    @ApiOperation("上传图片文件")
    @PostMapping("/upload/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileUploadUtils.uploadImage(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("filename", file.getOriginalFilename());
        return Result.success("上传成功", result);
    }

    @ApiOperation("上传头像文件")
    @PostMapping("/upload/avatar")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileUploadUtils.uploadAvatar(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("filename", file.getOriginalFilename());
        return Result.success("上传成功", result);
    }

    @ApiOperation("删除文件")
    @DeleteMapping("/delete")
    public Result<Boolean> deleteFile(@RequestParam String url) {
        boolean result = fileUploadUtils.deleteFile(url);
        return Result.success(result ? "删除成功" : "删除失败", result);
    }

    @ApiOperation("批量上传音乐文件")
    @PostMapping("/upload/music/batch")
    public Result<Map<String, Object>> uploadMusicBatch(@RequestParam("files") MultipartFile[] files) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (MultipartFile file : files) {
            try {
                String url = fileUploadUtils.uploadMusic(file);
                successCount++;
            } catch (Exception e) {
                failCount++;
            }
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("total", files.length);

        return Result.success("批量上传完成", result);
    }
}
