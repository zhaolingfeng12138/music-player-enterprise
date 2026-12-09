package com.leth.playmanageserver.mapper;

import com.leth.playmanageserver.entity.SysUser;
import org.apache.ibatis.annotations.Param;

public interface SysUserMapper {
    SysUser findByAccount(@Param("account") String account);
    int insertUser(SysUser user);
}
