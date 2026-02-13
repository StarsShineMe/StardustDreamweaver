package com.stardust.common.model;

import lombok.Data;
import java.io.Serializable;

/**
 * 登录用户信息
 */
@Data
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private String id;
    /** 用户名 */
    private String username;
    /** 真实姓名 */
    private String realname;
    /** 头像 */
    private String avatar;
    /** 角色编码 */
    private String roleCode;
}
