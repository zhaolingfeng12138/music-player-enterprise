package com.leth.playmanageserver.service;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String uploadImage(MultipartFile file);
    String uploadAudio(MultipartFile file);
    String uploadLyric(MultipartFile file);
}
