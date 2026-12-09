package com.leth.playmanageserver.service;

import com.leth.playmanageserver.common.PageResult;
import com.leth.playmanageserver.dto.MusicCreateRequest;
import com.leth.playmanageserver.vo.MusicVO;

import java.util.List;

public interface MusicService {
    PageResult<MusicVO> pageMusics(int pageNum, int pageSize, String keyword, Integer status);
    List<MusicVO> getHotMusics(int limit);
    MusicVO getDetail(Long id);
    Long createMusic(MusicCreateRequest request);
    void updateMusic(Long id, MusicCreateRequest request);
    void deleteMusic(Long id);
    void recordPlay(Long userId, Long musicId);
}
