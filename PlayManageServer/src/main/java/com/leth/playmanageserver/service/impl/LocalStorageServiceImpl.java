package com.leth.playmanageserver.service.impl;

import com.leth.playmanageserver.common.ResultCode;
import com.leth.playmanageserver.exception.BusinessException;
import com.leth.playmanageserver.service.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class LocalStorageServiceImpl implements StorageService {

    private static final Set<String> IMAGE_EXTS = Set.of(".jpg", ".jpeg", ".png", ".webp");
    private static final Set<String> AUDIO_EXTS = Set.of(".mp3", ".flac", ".wav", ".aac", ".m4a");
    private static final Set<String> LYRIC_EXTS = Set.of(".lrc", ".txt");

    @Value("${app.storage.local-path:./uploads}")
    private String localPath;

    @Value("${app.storage.access-prefix:/media/}")
    private String accessPrefix;

    @Override
    public String uploadImage(MultipartFile file) {
        return saveFile(file, "covers", IMAGE_EXTS);
    }

    @Override
    public String uploadAudio(MultipartFile file) {
        return saveFile(file, "audio", AUDIO_EXTS);
    }

    @Override
    public String uploadLyric(MultipartFile file) {
        return saveFile(file, "lyrics", LYRIC_EXTS);
    }

    private String saveFile(MultipartFile file, String subDir, Set<String> allowedExts) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "上传文件不能为空");
        }
        String original = file.getOriginalFilename();
        if (!StringUtils.hasText(original) || !original.contains(".")) {
            throw new BusinessException(ResultCode.UNSUPPORTED_MEDIA_TYPE, "文件名缺少有效扩展名");
        }
        String ext = original.substring(original.lastIndexOf('.')).toLowerCase();
        if (!allowedExts.contains(ext)) {
            throw new BusinessException(ResultCode.UNSUPPORTED_MEDIA_TYPE, "不支持的文件格式: " + ext);
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        Path dirPath = Paths.get(localPath, subDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dirPath);
            Path target = dirPath.resolve(fileName).normalize();
            if (!target.startsWith(dirPath)) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "非法文件路径");
            }
            file.transferTo(target.toFile());
            return accessPrefix + subDir + "/" + fileName;
        } catch (IOException ex) {
            log.error("File upload failed: {}", fileName, ex);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "文件保存失败");
        }
    }
}
