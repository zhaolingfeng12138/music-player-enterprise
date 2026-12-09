package com.leth.playmanageserver.controller;

import com.leth.playmanageserver.common.Result;
import com.leth.playmanageserver.common.ResultCode;
import com.leth.playmanageserver.dto.PlaylistRequest;
import com.leth.playmanageserver.entity.BizPlaylist;
import com.leth.playmanageserver.exception.BusinessException;
import com.leth.playmanageserver.mapper.BizPlaylistMapper;
import com.leth.playmanageserver.vo.MusicVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Tag(name = "C端歌单与收藏", description = "用户个人歌单、收藏歌曲与最近播放接口")
@RestController
@RequestMapping("/api/app")
@RequiredArgsConstructor
public class AppPlaylistController {

    private final BizPlaylistMapper playlistMapper;

    private Long currentUserId(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof Long)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return (Long) auth.getPrincipal();
    }

    @Operation(summary = "我的歌单列表")
    @GetMapping("/playlists")
    public Result<List<BizPlaylist>> myPlaylists(Authentication auth) {
        return Result.success(playlistMapper.selectByUserId(currentUserId(auth)));
    }

    @Operation(summary = "创建歌单")
    @PostMapping("/playlists")
    public Result<Long> createPlaylist(@Valid @RequestBody PlaylistRequest req, Authentication auth) {
        BizPlaylist playlist = new BizPlaylist();
        playlist.setUserId(currentUserId(auth));
        playlist.setTitle(req.getTitle());
        playlist.setDescription(req.getDescription());
        playlist.setCoverUrl(req.getCoverUrl());
        playlist.setIsPublic(req.getIsPublic());
        playlistMapper.insertPlaylist(playlist);
        return Result.success(playlist.getId());
    }

    @Operation(summary = "向歌单添加歌曲")
    @PostMapping("/playlists/{playlistId}/musics/{musicId}")
    public Result<Void> addMusic(@PathVariable Long playlistId, @PathVariable Long musicId, Authentication auth) {
        BizPlaylist playlist = playlistMapper.selectById(playlistId);
        if (playlist == null || !playlist.getUserId().equals(currentUserId(auth))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该歌单");
        }
        playlistMapper.addMusicToPlaylist(playlistId, musicId);
        return Result.success();
    }

    @Operation(summary = "从歌单移除歌曲")
    @DeleteMapping("/playlists/{playlistId}/musics/{musicId}")
    public Result<Void> removeMusic(@PathVariable Long playlistId, @PathVariable Long musicId, Authentication auth) {
        BizPlaylist playlist = playlistMapper.selectById(playlistId);
        if (playlist == null || !playlist.getUserId().equals(currentUserId(auth))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该歌单");
        }
        playlistMapper.removeMusicFromPlaylist(playlistId, musicId);
        return Result.success();
    }

    @Operation(summary = "查看歌单内歌曲")
    @GetMapping("/playlists/{playlistId}/musics")
    public Result<List<MusicVO>> playlistMusics(@PathVariable Long playlistId) {
        return Result.success(playlistMapper.selectPlaylistMusics(playlistId));
    }

    @Operation(summary = "收藏歌曲")
    @PostMapping("/favorites/{musicId}")
    public Result<Void> addFavorite(@PathVariable Long musicId, Authentication auth) {
        playlistMapper.addFavorite(currentUserId(auth), musicId);
        return Result.success();
    }

    @Operation(summary = "取消收藏")
    @DeleteMapping("/favorites/{musicId}")
    public Result<Void> removeFavorite(@PathVariable Long musicId, Authentication auth) {
        playlistMapper.removeFavorite(currentUserId(auth), musicId);
        return Result.success();
    }

    @Operation(summary = "我的收藏列表")
    @GetMapping("/favorites")
    public Result<List<MusicVO>> myFavorites(Authentication auth) {
        return Result.success(playlistMapper.selectFavorites(currentUserId(auth)));
    }

    @Operation(summary = "我的最近播放")
    @GetMapping("/history")
    public Result<List<MusicVO>> myHistory(@RequestParam(defaultValue = "30") int limit, Authentication auth) {
        return Result.success(playlistMapper.selectPlayHistory(currentUserId(auth), Math.min(limit, 100)));
    }
}
