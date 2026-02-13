package com.stardust.modules.system.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stardust.modules.system.entity.SysUser;
import com.stardust.modules.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器：确保默认用户密码是正确的 BCrypt 编码
 * 启动时检查默认用户密码，如果密码无法验证则重新编码
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        resetPasswordIfNeeded("admin", "admin123");
        resetPasswordIfNeeded("teacher", "123456");
        resetPasswordIfNeeded("student", "123456");
    }

    private void resetPasswordIfNeeded(String username, String rawPassword) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            return;
        }
        // 检查密码是否能正确匹配，不能匹配则重置
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            String encoded = passwordEncoder.encode(rawPassword);
            user.setPassword(encoded);
            userMapper.updateById(user);
            log.info("已重置用户 {} 的密码", username);
        }
    }
}
