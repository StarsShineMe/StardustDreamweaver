package com.stardust.modules.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stardust.modules.system.entity.SysMenu;
import com.stardust.modules.system.entity.SysRoleMenu;
import com.stardust.modules.system.mapper.SysMenuMapper;
import com.stardust.modules.system.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单服务 - 动态路由核心
 */
@Service
@RequiredArgsConstructor
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu> {

    private final SysRoleMenuMapper roleMenuMapper;

    /**
     * 获取所有菜单（树形结构）
     */
    public List<SysMenu> getAllMenuTree() {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysMenu::getSortNo);
        List<SysMenu> allMenus = this.list(wrapper);
        return buildTree(allMenus, "0");
    }

    /**
     * 根据角色编码获取菜单树（动态路由用）
     */
    public List<SysMenu> getUserMenuTree(String roleCode) {
        List<SysMenu> menus = baseMapper.selectMenusByRoleCode(roleCode);
        return buildTree(menus, "0");
    }

    /**
     * 保存角色权限
     */
    @Transactional
    public void saveRoleMenus(String roleId, List<String> menuIds) {
        // 先删除旧权限
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleMenu::getRoleId, roleId);
        roleMenuMapper.delete(wrapper);

        // 添加新权限
        if (menuIds != null && !menuIds.isEmpty()) {
            for (String menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
    }

    /**
     * 获取角色拥有的菜单ID列表
     */
    public List<String> getRoleMenuIds(String roleId) {
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRoleMenu::getRoleId, roleId);
        return roleMenuMapper.selectList(wrapper)
                .stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());
    }

    /**
     * 构建菜单树
     */
    private List<SysMenu> buildTree(List<SysMenu> menus, String parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(buildTree(menus, menu.getId()));
                tree.add(menu);
            }
        }
        return tree;
    }
}
