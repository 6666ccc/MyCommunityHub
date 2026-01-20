package cn.lc.commentservice.POJO;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @author lc
 */
@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String bio;
    private Integer role;
    private String email;
    private Integer status;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String creatTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updateTime;

}
