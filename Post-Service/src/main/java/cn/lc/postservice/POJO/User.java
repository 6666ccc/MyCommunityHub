package cn.lc.postservice.POJO;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class User {
    @JsonSerialize(using = ToStringSerializer.class)
    private long id;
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
