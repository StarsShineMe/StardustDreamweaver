package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.system.entity.SysGroupUser;
import com.stardust.modules.system.mapper.SysGroupUserMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

@Service
public class SysGroupUserService extends ServiceImpl<SysGroupUserMapper, SysGroupUser> {
}
