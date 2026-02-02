package cn.lc.authservice.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.crypto.digest.BCrypt;
import cn.lc.commonlibrary.Jwt.JwtUtil;
import cn.lc.commonlibrary.Result.Result;
import cn.lc.authservice.mq.producer.AuthProducer;
import cn.lc.authservice.mapper.AuthMapper;
import cn.lc.authservice.pojo.AuthAccount;
import cn.lc.authservice.pojo.dto.AuthRegisterDTO;
import cn.lc.authservice.pojo.dto.LoginDTO;
import cn.lc.authservice.pojo.dto.RePasswordDTO;
import cn.lc.authservice.service.AuthService;
import cn.lc.authservice.util.SnowflakeIdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    private static final String DEFAULT_BLACKLIST_PREFIX = "jwt:blacklist:";

    @Autowired
    private AuthMapper authAccountMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private AuthProducer authProducer;

    @Autowired
    private SnowflakeIdWorker idWorker;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result register(AuthRegisterDTO registerDTO) {

        // 1. 业务校验：密码一致性
        Assert.isTrue(
                registerDTO.getPassword().equals(registerDTO.getConfirmPassword()),
                "两次输入的密码不一致"
        );

        // 2. 唯一性校验：用户名
        if (authAccountMapper.findByUsername(registerDTO.getUsername()) != null) {
            return Result.error("用户名已存在");
        }

        if (authAccountMapper.findByEmail(registerDTO.getEmail()) != null) {
            return Result.error("该邮箱已被注册");
        }

        // 4. 生成分布式唯一 ID
        Long userId = idWorker.nextId();

        // 5. 持久化账号信息
        AuthAccount account = AuthAccount.builder()
                .id(userId)
                .username(registerDTO.getUsername())
                .password(BCrypt.hashpw(registerDTO.getPassword(), BCrypt.gensalt()))
                .email(registerDTO.getEmail())
                .status(0)
                .build();
        authAccountMapper.insertAccount(account);

        // 6. 分配默认角色
        authAccountMapper.assignRole(userId, 2L);

        // 7. 异步通知 User-Service
        authProducer.sendRegisterMessage(
                userId,
                registerDTO.getUsername(),
                registerDTO.getEmail()
        );

        log.info("用户注册成功: username={}, userId={}", registerDTO.getUsername(), userId);

        return Result.success("注册成功");
    }


    /**
     * 2. 登录逻辑
     */
    @Override
    public Result login(LoginDTO loginDTO) {
        // 1. 查询账号
        AuthAccount account = authAccountMapper.findByUsername(loginDTO.getUsername());
        if (account == null) {
            return Result.error("账号或密码错误");
        }

        // 2. 检查状态
        if (account.getStatus() == 1) {
            return Result.error("账号已被封禁");
        }

        // 3. 校验密码
        if (!BCrypt.checkpw(loginDTO.getPassword(), account.getPassword())) {
            return Result.error("账号或密码错误");
        }

        // 4. 生成包含 userId 的 Token
        String token = JwtUtil.generateToken(account.getId(), account.getUsername());

        log.info("用户登录成功: {}", account.getUsername());
        return Result.success(token);
    }

    /**
     * 3. 登出逻辑
     */
    @Override
    public Result logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            String jwt = token.substring(7);
            Long expiration = JwtUtil.getExpirationTimeMillis(jwt);
            if (expiration != null) {
                long ttl = expiration - System.currentTimeMillis();
                if (ttl > 0) {
                    // 加入 Redis 黑名单
                    redisTemplate.opsForValue().set(resolveBlacklistPrefix() + jwt, "1", ttl, TimeUnit.MILLISECONDS);
                }
            }
        }
        return Result.success("登出成功");
    }

    private String resolveBlacklistPrefix() {
        String prefix = System.getProperty("jwt.blacklistPrefix");
        if (prefix == null || prefix.trim().isEmpty()) {
            prefix = System.getenv("JWT_BLACKLIST_PREFIX");
        }
        if (prefix == null || prefix.trim().isEmpty()) {
            prefix = DEFAULT_BLACKLIST_PREFIX;
        }
        return prefix;
    }

    /**
     * 4. 重置/修改密码
     */
    @Override
    public Result resetPassword(RePasswordDTO dto, Long userId) {
        AuthAccount account = authAccountMapper.findById(userId);
        if (account == null) {
            return Result.error("用户不存在");
        }

        // 校验旧密码
        if (!BCrypt.checkpw(dto.getOldPassword(), account.getPassword())) {
            return Result.error("原密码错误");
        }

        // 加密新密码
        String newHash = BCrypt.hashpw(dto.getNewPassword(), BCrypt.gensalt());
        authAccountMapper.updatePassword(userId, newHash);

        return Result.success("密码修改成功");
    }
}
