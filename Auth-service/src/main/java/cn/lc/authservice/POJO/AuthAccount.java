package cn.lc.authservice.pojo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthAccount {

    /**
     * 分布式唯一 ID (雪花算法生成)
     * 对应数据库 bigint
     */
    private Long id;

    /**
     * 登录名
     */
    private String username;

    /**
     * 加密后的密码 (BCrypt 格式)
     */
    private String password;

    private List<String> roles;

    /**
     * 绑定邮箱 (用于找回密码或登录)
     */
    private String email;

    /**
     * 账号状态: 0-正常, 1-封禁, 2-注销
     */
    private Integer status;

    /**
     * 角色权限标识: 0-普通用户, 1-管理员
     */
    private Integer role;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}