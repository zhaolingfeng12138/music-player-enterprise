package com.leth.playmanageserver.mapper;

import com.leth.playmanageserver.entity.SysAdmin;
import org.apache.ibatis.annotations.Param;

public interface SysAdminMapper {
    SysAdmin findByAccount(@Param("account") String account);
    int updateLastLogin(@Param("id") Long id);
}
