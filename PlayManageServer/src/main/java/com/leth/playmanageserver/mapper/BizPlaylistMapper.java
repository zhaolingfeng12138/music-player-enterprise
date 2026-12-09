package com.leth.playmanageserver.mapper;

import com.leth.playmanageserver.entity.BizPlaylist;
import com.leth.playmanageserver.vo.MusicVO;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizPlaylistMapper {
    List<BizPlaylist> selectByUserId(@Param("userId") Long userId);
    BizPlaylist selectById(@Param("id") Long id);
    int insertPlaylist(BizPlaylist playlist);
    int addMusicToPlaylist(@Param("playlistId") Long playlistId, @Param("musicId") Long musicId);
    int removeMusicFromPlaylist(@Param("playlistId") Long playlistId, @Param("musicId") Long musicId);
    List<MusicVO> selectPlaylistMusics(@Param("playlistId") Long playlistId);
    int addFavorite(@Param("userId") Long userId, @Param("musicId") Long musicId);
    int removeFavorite(@Param("userId") Long userId, @Param("musicId") Long musicId);
    List<MusicVO> selectFavorites(@Param("userId") Long userId);
    List<MusicVO> selectPlayHistory(@Param("userId") Long userId, @Param("limit") int limit);
}
