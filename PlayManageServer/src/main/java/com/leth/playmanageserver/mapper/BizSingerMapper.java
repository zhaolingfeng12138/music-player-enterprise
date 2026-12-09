package com.leth.playmanageserver.mapper;

import com.leth.playmanageserver.entity.BizSinger;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizSingerMapper {
    List<BizSinger> selectPage(@Param("keyword") String keyword);
    BizSinger selectById(@Param("id") Long id);
    int insertSinger(BizSinger singer);
    int updateSinger(BizSinger singer);
    int softDeleteById(@Param("id") Long id);
}
