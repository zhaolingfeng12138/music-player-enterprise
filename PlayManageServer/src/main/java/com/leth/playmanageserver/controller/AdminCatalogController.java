package com.leth.playmanageserver.controller;

import com.github.pagehelper.PageHelper;
import com.leth.playmanageserver.common.PageResult;
import com.leth.playmanageserver.common.Result;
import com.leth.playmanageserver.common.ResultCode;
import com.leth.playmanageserver.dto.AlbumRequest;
import com.leth.playmanageserver.dto.SingerRequest;
import com.leth.playmanageserver.entity.BizAlbum;
import com.leth.playmanageserver.entity.BizSinger;
import com.leth.playmanageserver.exception.BusinessException;
import com.leth.playmanageserver.mapper.BizAlbumMapper;
import com.leth.playmanageserver.mapper.BizSingerMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "后台歌手与专辑管理", description = "仅限管理员访问的歌手与专辑CRUD接口")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final BizSingerMapper singerMapper;
    private final BizAlbumMapper albumMapper;

    @Operation(summary = "分页查询歌手")
    @GetMapping("/singers")
    public Result<PageResult<BizSinger>> pageSingers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(PageResult.of(singerMapper.selectPage(keyword)));
    }

    @Operation(summary = "新增歌手")
    @PostMapping("/singers")
    public Result<Long> createSinger(@Valid @RequestBody SingerRequest req) {
        BizSinger singer = new BizSinger();
        singer.setName(req.getName());
        singer.setIntroduce(req.getIntroduce());
        singer.setAvatarUrl(req.getAvatarUrl());
        singer.setRegion(req.getRegion());
        singerMapper.insertSinger(singer);
        return Result.success(singer.getId());
    }

    @Operation(summary = "更新歌手")
    @PutMapping("/singers/{id}")
    public Result<Void> updateSinger(@PathVariable Long id, @Valid @RequestBody SingerRequest req) {
        if (singerMapper.selectById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌手不存在");
        }
        BizSinger singer = new BizSinger();
        singer.setId(id);
        singer.setName(req.getName());
        singer.setIntroduce(req.getIntroduce());
        singer.setAvatarUrl(req.getAvatarUrl());
        singer.setRegion(req.getRegion());
        singerMapper.updateSinger(singer);
        return Result.success();
    }

    @Operation(summary = "删除歌手")
    @DeleteMapping("/singers/{id}")
    public Result<Void> deleteSinger(@PathVariable Long id) {
        if (singerMapper.softDeleteById(id) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌手不存在");
        }
        return Result.success();
    }

    @Operation(summary = "分页查询专辑")
    @GetMapping("/albums")
    public Result<PageResult<BizAlbum>> pageAlbums(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long singerId) {
        PageHelper.startPage(pageNum, pageSize);
        return Result.success(PageResult.of(albumMapper.selectPage(keyword, singerId)));
    }

    @Operation(summary = "新增专辑")
    @PostMapping("/albums")
    public Result<Long> createAlbum(@Valid @RequestBody AlbumRequest req) {
        BizAlbum album = new BizAlbum();
        album.setName(req.getName());
        album.setSingerId(req.getSingerId());
        album.setIntroduce(req.getIntroduce());
        album.setCoverUrl(req.getCoverUrl());
        album.setReleaseDate(req.getReleaseDate());
        albumMapper.insertAlbum(album);
        return Result.success(album.getId());
    }

    @Operation(summary = "更新专辑")
    @PutMapping("/albums/{id}")
    public Result<Void> updateAlbum(@PathVariable Long id, @Valid @RequestBody AlbumRequest req) {
        if (albumMapper.selectById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专辑不存在");
        }
        BizAlbum album = new BizAlbum();
        album.setId(id);
        album.setName(req.getName());
        album.setSingerId(req.getSingerId());
        album.setIntroduce(req.getIntroduce());
        album.setCoverUrl(req.getCoverUrl());
        album.setReleaseDate(req.getReleaseDate());
        albumMapper.updateAlbum(album);
        return Result.success();
    }

    @Operation(summary = "删除专辑")
    @DeleteMapping("/albums/{id}")
    public Result<Void> deleteAlbum(@PathVariable Long id) {
        if (albumMapper.softDeleteById(id) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "专辑不存在");
        }
        return Result.success();
    }
}
