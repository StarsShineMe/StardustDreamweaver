package com.stardust.core.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.stardust.common.model.LoginUser;
import com.stardust.core.util.SecurityUtils;
import java.time.LocalDateTime;

/**
 * MyBatis Plus 配置
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    /**
     * 自动填充处理
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime::now, LocalDateTime.class);
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime::now, LocalDateTime.class);
                this.strictInsertFill(metaObject, "delFlag", () -> 0, Integer.class);
                
                // 自动填充创建人/更新人
                try {
                    LoginUser user = SecurityUtils.getLoginUser();
                    if (user != null) {
                        this.strictInsertFill(metaObject, "createBy", user::getUsername, String.class);
                        this.strictInsertFill(metaObject, "updateBy", user::getUsername, String.class);
                    }
                } catch (Exception e) {
                    // 忽略异常（如非Web环境调用）
                }
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime::now, LocalDateTime.class);
                try {
                    LoginUser user = SecurityUtils.getLoginUser();
                    if (user != null) {
                        this.strictUpdateFill(metaObject, "updateBy", user::getUsername, String.class);
                    }
                } catch (Exception e) {
                }
            }
        };
    }
}
