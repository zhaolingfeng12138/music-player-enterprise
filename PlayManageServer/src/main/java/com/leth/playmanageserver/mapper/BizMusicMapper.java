package com.leth.playmanageserver.mapper;

import com.leth.playmanageserver.entity.BizMusic;
import com.leth.playmanageserver.vo.MusicVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizMusicMapper {
    List<MusicVO> selectPage(@Param("keyword") String keyword, @Param("status") Integer status);
    List<MusicVO> selectHotTop(@Param("limit") int limit);
    MusicVO selectDetailById(@Param("id") Long id);
    int insertMusic(BizMusic music);
    int updateMusic(BizMusic music);
    int softDeleteById(@Param("id") Long id);
    int incrementPlayCount(@Param("id") Long id);
    int insertPlayHistory(@Param("userId") Long userId, @Param("musicId") Long musicId);
}
