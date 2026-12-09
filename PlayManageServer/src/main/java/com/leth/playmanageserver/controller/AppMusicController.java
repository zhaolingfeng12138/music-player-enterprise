package com.leth.playmanageserver.controller;

import com.leth.playmanageserver.common.PageResult;
import com.leth.playmanageserver.common.Result;
import com.leth.playmanageserver.service.MusicService;
import com.leth.playmanageserver.vo.MusicVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "C端播放器接口", description = "供PlayMangeH5(uni-app)对接的曲库、热榜与播放上报接口")
@RestController
@RequestMapping("/api/app")
@RequiredArgsConstructor
public class AppMusicController {

    private final MusicService musicService;

    @Operation(summary = "公开曲库分页/搜索")
    @GetMapping("/public/musics")
    public Result<PageResult<MusicVO>> listPublicMusics(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(musicService.pageMusics(pageNum, pageSize, keyword, 1));
    }

    @Operation(summary = "热门歌曲榜(带Redis缓存)")
    @GetMapping("/public/hot")
    public Result<List<MusicVO>> hotMusics(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(musicService.getHotMusics(Math.min(limit, 50)));
    }

    @Operation(summary = "歌曲详情与歌词")
    @GetMapping("/public/musics/{id}")
    public Result<MusicVO> detail(@PathVariable Long id) {
        return Result.success(musicService.getDetail(id));
    }

    @Operation(summary = "播放上报(累计播放量+写入播放历史)")
    @PostMapping("/musics/{id}/play")
    public Result<Void> recordPlay(@PathVariable Long id, Authentication authentication) {
        Long userId = (authentication != null && authentication.getPrincipal() instanceof Long)
                ? (Long) authentication.getPrincipal()
                : null;
        musicService.recordPlay(userId, id);
        return Result.success();
    }
}
