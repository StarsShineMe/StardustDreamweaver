package com.stardust.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stardust.modules.system.entity.SysGroupUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysGroupUserMapper extends BaseMapper<SysGroupUser> {

    @Select("SELECT gu.*, u.username, u.realname FROM sys_group_user gu " +
            "LEFT JOIN sys_user u ON gu.user_id = u.id " +
            "WHERE gu.group_id = #{groupId}")
    List<SysGroupUser> selectMembersWithUser(@Param("groupId") String groupId);
}
