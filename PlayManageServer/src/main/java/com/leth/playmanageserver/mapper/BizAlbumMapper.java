package com.leth.playmanageserver.mapper;

import com.leth.playmanageserver.entity.BizAlbum;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizAlbumMapper {
    List<BizAlbum> selectPage(@Param("keyword") String keyword, @Param("singerId") Long singerId);
    BizAlbum selectById(@Param("id") Long id);
    int insertAlbum(BizAlbum album);
    int updateAlbum(BizAlbum album);
    int softDeleteById(@Param("id") Long id);
}
