package cn.lc.authservice.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户注册请求数据对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthRegisterDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 登录用户名
     */
    private String username;

    /**
     * 登录密码
     */
    private String password;

    /**
     * 确认密码（用于前端校验，后端可选）
     */
    private String confirmPassword;

    /**
     * 注册邮箱
     */
    private String email;

    /**
     * 验证码（如果你的注册流程包含邮箱/短信验证码）
     */
    private String captcha;
}