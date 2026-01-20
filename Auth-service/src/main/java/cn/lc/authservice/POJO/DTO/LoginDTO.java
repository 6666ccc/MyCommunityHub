package cn.lc.authservice.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户登录请求数据对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 身份标识（可以是用户名，也可以是邮箱，根据业务逻辑决定）
     */
    private String username;

    /**
     * 登录密码
     */
    private String password;

    /**
     * 验证码（如果登录需要开启图形验证码校验）
     */
    private String captcha;

    /**
     * 验证码生成的唯一标识（用于在 Redis 中匹配验证码）
     */
    private String captchaKey;
}