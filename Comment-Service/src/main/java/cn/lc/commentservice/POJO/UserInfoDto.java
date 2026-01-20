package cn.lc.commentservice.POJO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserInfoDto {
    private Long userId;
    private String nickname;
    private String avatar;
}

