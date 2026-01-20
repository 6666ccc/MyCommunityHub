package cn.lc.authservice.POJO.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 修改/重置密码请求数据对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RePasswordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 旧密码 (用于身份二次验证)
     */
    private String oldPassword;

    /**
     * 新密码
     */
    private String newPassword;

    /**
     * 确认新密码 (前端校验一致性)
     */
    private String confirmPassword;

    /**
     * 如果是“忘记密码”场景，则需要此字段
     */
    private String emailCaptcha;
}