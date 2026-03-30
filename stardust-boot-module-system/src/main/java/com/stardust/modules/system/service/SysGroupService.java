package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.model.LoginUser;
import com.stardust.core.util.SecurityUtils;
import com.stardust.modules.system.entity.SysGroup;
import com.stardust.modules.system.entity.SysGroupUser;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.mapper.SysGroupMapper;
import com.stardust.modules.system.mapper.SysGroupUserMapper;
import com.stardust.modules.system.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysGroupService extends ServiceImpl<SysGroupMapper, SysGroup> {

    private final SysGroupUserMapper groupUserMapper;
    @Autowired
    private SysGroupUserService groupUserService;
    /**
     * 分页查询组
     */
    public IPage<SysGroup> pageList(int pageNo, int pageSize, String keyword) {
        SysUser user = UserContext.getCurrentUser();
        QueryWrapper<SysGroupUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        List<SysGroupUser> sysGroupUsers = groupUserService.list(queryWrapper);
        List<String> groupIds = sysGroupUsers.stream().map(SysGroupUser::getGroupId).toList();
        Page<SysGroup> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysGroup> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysGroup::getGroupName, keyword);
        }
        if(!groupIds.isEmpty() &&!groupIds.contains(user.getId())){
            wrapper.in(SysGroup::getId, groupIds);
        }

        wrapper.orderByDesc(SysGroup::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 获取组详情（含成员）
     */
    public SysGroup getGroupDetail(String groupId) {
        SysGroup group = this.getById(groupId);
        if (group != null) {
            group.setMembers(groupUserMapper.selectMembersWithUser(groupId));
        }
        return group;
    }

    /**
     * 更新组成员（全量同步）
     */
    @Transactional
    public void updateMembers(String groupId, List<SysGroupUser> members) {
        // 先删除旧成员
        LambdaQueryWrapper<SysGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysGroupUser::getGroupId, groupId);
        groupUserMapper.delete(wrapper);

        // 再添加新成员
        if (members != null && !members.isEmpty()) {
            for (SysGroupUser member : members) {
                member.setGroupId(groupId);
                groupUserMapper.insert(member);
            }
        }
    }

    /**
     * 添加组成员
     */
    @Transactional
    public void addMembers(String groupId, List<SysGroupUser> members) {
        for (SysGroupUser member : members) {
            member.setGroupId(groupId);
            groupUserMapper.insert(member);
        }
    }

    /**
     * 移除组成员
     */
    public void removeMember(String groupId, String userId) {
        LambdaQueryWrapper<SysGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysGroupUser::getGroupId, groupId)
                .eq(SysGroupUser::getUserId, userId);
        groupUserMapper.delete(wrapper);
    }

    /**
     * 获取用户所在的组列表
     */
    public List<SysGroup> getGroupsByUserId(String userId) {
        // 1. 作为成员所在的组
        LambdaQueryWrapper<SysGroupUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysGroupUser::getUserId, userId);
        List<SysGroupUser> groupUsers = groupUserMapper.selectList(wrapper);
        List<String> groupIds = groupUsers.stream().map(SysGroupUser::getGroupId).collect(java.util.stream.Collectors.toList());

        // 2. 作为创建者的组
        String username = SecurityUtils.getCurrentUsername();
        LambdaQueryWrapper<SysGroup> createdWrapper = new LambdaQueryWrapper<>();
        createdWrapper.eq(SysGroup::getCreateBy, username);
        List<SysGroup> createdGroups = this.list(createdWrapper);
        List<String> createdGroupIds = createdGroups.stream().map(SysGroup::getId).toList();
        
        // 合并去重
        java.util.Set<String> allIds = new java.util.HashSet<>(groupIds);
        allIds.addAll(createdGroupIds);
        
        if (allIds.isEmpty()) {
            return List.of();
        }
        return this.listByIds(allIds);
    }
}
