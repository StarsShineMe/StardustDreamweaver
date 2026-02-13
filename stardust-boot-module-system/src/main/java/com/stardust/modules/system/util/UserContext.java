package com.stardust.modules.system.util;

import com.stardust.common.model.LoginUser;
import com.stardust.core.util.SpringContextUtils;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.service.SysUserService;

/**
 * 用户上下文工具类 (用于在 module-system 或以后依赖它的模块中静态获取用户)
 */
public class UserContext {

    /**
     * 获取当前登录用户对象 (实体)
     */
    public static SysUser getCurrentUser() {
        return SpringContextUtils.getBean(SysUserService.class).getCurrentUser();
    }

    /**
     * 获取当前登录用户信息 (简化版)
     */
    public static LoginUser getLoginUser() {
        return SpringContextUtils.getBean(SysUserService.class).getLoginUser();
    }
}
