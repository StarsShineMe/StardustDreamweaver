package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.system.entity.SysNotice;
import com.stardust.modules.system.mapper.SysNoticeMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SysNoticeService extends ServiceImpl<SysNoticeMapper, SysNotice> {

    public IPage<SysNotice> pageList(int pageNo, int pageSize, String keyword) {
        Page<SysNotice> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysNotice::getTitle, keyword);
        }
        wrapper.orderByDesc(SysNotice::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 按角色获取已发布公告
     */
    public IPage<SysNotice> getPublishedNotices(int pageNo, int pageSize, String roleCode) {
        Page<SysNotice> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysNotice::getStatus, 1);
        wrapper.and(w -> w.like(SysNotice::getTargetRoles, roleCode)
                .or().eq(SysNotice::getTargetRoles, "all"));
        wrapper.orderByDesc(SysNotice::getCreateTime);
        return this.page(page, wrapper);
    }
}
