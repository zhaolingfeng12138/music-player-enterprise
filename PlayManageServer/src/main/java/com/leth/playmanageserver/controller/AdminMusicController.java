package com.leth.playmanageserver.controller;

import com.leth.playmanageserver.common.PageResult;
import com.leth.playmanageserver.common.Result;
import com.leth.playmanageserver.dto.MusicCreateRequest;
import com.leth.playmanageserver.service.MusicService;
import com.leth.playmanageserver.service.StorageService;
import com.leth.playmanageserver.vo.MusicVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

@Tag(name = "后台曲库管理", description = "仅限管理员角色访问的RESTful曲库与媒体上传接口")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminMusicController {

    private final MusicService musicService;
    private final StorageService storageService;

    @Operation(summary = "分页查询曲库")
    @GetMapping("/musics")
    public Result<PageResult<MusicVO>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(musicService.pageMusics(pageNum, pageSize, keyword, status));
    }

    @Operation(summary = "新增歌曲")
    @PostMapping("/musics")
    public Result<Long> create(@Valid @RequestBody MusicCreateRequest request) {
        return Result.success(musicService.createMusic(request));
    }

    @Operation(summary = "更新歌曲")
    @PutMapping("/musics/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody MusicCreateRequest request) {
        musicService.updateMusic(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除歌曲")
    @DeleteMapping("/musics/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        musicService.deleteMusic(id);
        return Result.success();
    }

    @Operation(summary = "上传封面图片")
    @PostMapping("/upload/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success(storageService.uploadImage(file));
    }

    @Operation(summary = "上传音频文件")
    @PostMapping("/upload/audio")
    public Result<String> uploadAudio(@RequestParam("file") MultipartFile file) {
        return Result.success(storageService.uploadAudio(file));
    }

    @Operation(summary = "上传歌词文件")
    @PostMapping("/upload/lyric")
    public Result<String> uploadLyric(@RequestParam("file") MultipartFile file) {
        return Result.success(storageService.uploadLyric(file));
    }
}
