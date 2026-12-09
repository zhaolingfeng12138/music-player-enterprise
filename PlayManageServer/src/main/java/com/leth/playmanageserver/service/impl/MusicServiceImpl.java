package com.leth.playmanageserver.service.impl;

import com.github.pagehelper.PageHelper;
import com.leth.playmanageserver.common.PageResult;
import com.leth.playmanageserver.common.ResultCode;
import com.leth.playmanageserver.dto.MusicCreateRequest;
import com.leth.playmanageserver.entity.BizMusic;
import com.leth.playmanageserver.exception.BusinessException;
import com.leth.playmanageserver.mapper.BizMusicMapper;
import com.leth.playmanageserver.service.MusicService;
import com.leth.playmanageserver.vo.MusicVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MusicServiceImpl implements MusicService {

    private static final String HOT_CACHE_KEY = "music:hot:top:";
    private final BizMusicMapper musicMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public PageResult<MusicVO> pageMusics(int pageNum, int pageSize, String keyword, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<MusicVO> list = musicMapper.selectPage(keyword, status);
        return PageResult.of(list);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<MusicVO> getHotMusics(int limit) {
        String key = HOT_CACHE_KEY + limit;
        try {
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached instanceof List<?>) {
                return (List<MusicVO>) cached;
            }
        } catch (Exception ex) {
            log.warn("Redis read failed, fallback to DB: {}", ex.getMessage());
        }

        List<MusicVO> hotList = musicMapper.selectHotTop(limit);
        try {
            redisTemplate.opsForValue().set(key, hotList, Duration.ofMinutes(5));
        } catch (Exception ex) {
            log.warn("Redis write failed: {}", ex.getMessage());
        }
        return hotList;
    }

    @Override
    public MusicVO getDetail(Long id) {
        MusicVO detail = musicMapper.selectDetailById(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在或已下架");
        }
        return detail;
    }

    @Override
    public Long createMusic(MusicCreateRequest request) {
        BizMusic music = new BizMusic();
        music.setName(request.getName());
        music.setSingerId(request.getSingerId());
        music.setAlbumId(request.getAlbumId());
        music.setCoverUrl(request.getCoverUrl() == null ? "" : request.getCoverUrl());
        music.setAudioUrl(request.getAudioUrl());
        music.setLyricText(request.getLyricText());
        music.setDurationSec(request.getDurationSec());
        musicMapper.insertMusic(music);
        evictHotCache();
        return music.getId();
    }

    @Override
    public void updateMusic(Long id, MusicCreateRequest request) {
        getDetail(id);
        BizMusic music = new BizMusic();
        music.setId(id);
        music.setName(request.getName());
        music.setSingerId(request.getSingerId());
        music.setAlbumId(request.getAlbumId());
        music.setCoverUrl(request.getCoverUrl());
        music.setAudioUrl(request.getAudioUrl());
        music.setLyricText(request.getLyricText());
        music.setDurationSec(request.getDurationSec());
        musicMapper.updateMusic(music);
        evictHotCache();
    }

    @Override
    public void deleteMusic(Long id) {
        int rows = musicMapper.softDeleteById(id);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "歌曲不存在");
        }
        evictHotCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordPlay(Long userId, Long musicId) {
        getDetail(musicId);
        musicMapper.incrementPlayCount(musicId);
        musicMapper.insertPlayHistory(userId, musicId);
    }

    private void evictHotCache() {
        try {
            redisTemplate.delete(HOT_CACHE_KEY + 10);
            redisTemplate.delete(HOT_CACHE_KEY + 20);
        } catch (Exception ex) {
            log.warn("Redis cache evict failed: {}", ex.getMessage());
        }
    }
}
