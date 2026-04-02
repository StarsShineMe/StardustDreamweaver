package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.common.exception.StardustException;
import com.stardust.core.util.SecurityUtils;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SysUserService extends ServiceImpl<SysUserMapper, SysUser> {

    private final PasswordEncoder passwordEncoder;

    /**
     * 登录
     */
    public Map<String, Object> login(String username, String password) {
        SysUser user = baseMapper.selectByUsername(username);
        if (user == null) {
            throw new StardustException("用户不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new StardustException("用户已被禁用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new StardustException("密码错误");
        }

        // 如果 roleCode 为空，从 user_role 关联表查询
        String roleCode = user.getRoleCode();
        if (roleCode == null || roleCode.isEmpty()) {
            roleCode = baseMapper.selectRoleCodeByUserId(user.getId());
        }
        if (roleCode == null || roleCode.isEmpty()) {
            roleCode = "student"; // 兜底默认
        }

        String token = com.stardust.core.util.JwtUtil.createToken(user.getId(), user.getUsername(), roleCode);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", sanitizeUser(user));
        return result;
    }

    /**
     * 获取当前登录用户对象
     */
    public SysUser getCurrentUser() {
        String userId = SecurityUtils.getCurrentUserId();
        if (userId == null) return null;
        return this.getById(userId);
    }

    /**
     * 获取当前登录用户信息 (简版)
     */
    public com.stardust.common.model.LoginUser getLoginUser() {
        SysUser user = getCurrentUser();
        if (user == null) return null;
        com.stardust.common.model.LoginUser loginUser = new com.stardust.common.model.LoginUser();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setRealname(user.getRealname());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setRoleCode(user.getRoleCode());
        return loginUser;
    }

    /**
     * 注册
     */
    public void register(SysUser user) {
        SysUser existing = baseMapper.selectByUsername(user.getUsername());
        if (existing != null) {
            throw new StardustException("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(0);
        if (user.getRoleCode() == null || user.getRoleCode().isEmpty()) {
            user.setRoleCode("student");
        }
        this.save(user);
    }

    /**
     * 分页查询用户
     */
    public IPage<SysUser> pageList(int pageNo, int pageSize, String keyword, String roleCode) {
        Page<SysUser> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealname, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (StringUtils.hasText(roleCode)) {
            wrapper.eq(SysUser::getRoleCode, roleCode);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        return this.page(page, wrapper);
    }

    /**
     * 修改密码
     */
    public void changePassword(String userId, String oldPassword, String newPassword) {
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new StardustException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new StardustException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    /**
     * 重置密码
     */
    public void resetPassword(String userId) {
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new StardustException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode("123456"));
        this.updateById(user);
    }

    private SysUser sanitizeUser(SysUser user) {
        user.setPassword(null);
        return user;
    }

    /**
     * 用户自助修改资料（非管理员）
     */
    public void updateOwnProfile(String userId, SysUser patch) {
        SysUser db = this.getById(userId);
        if (db == null) {
            throw new StardustException("用户不存在");
        }
        if (StringUtils.hasText(patch.getRealname())) {
            db.setRealname(patch.getRealname());
        }
        if (StringUtils.hasText(patch.getPhone())) {
            db.setPhone(patch.getPhone());
        }
        if (StringUtils.hasText(patch.getEmail())) {
            db.setEmail(patch.getEmail());
        }
        if (StringUtils.hasText(patch.getAvatar())) {
            db.setAvatar(patch.getAvatar());
        }
        this.updateById(db);
    }
}
