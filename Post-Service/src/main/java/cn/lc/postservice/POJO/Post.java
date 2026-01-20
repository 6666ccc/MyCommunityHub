package cn.lc.postservice.POJO;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.List;

@Data
public class Post {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String username;
    private String title;
    private String content;
    private String tagId;

    private long viewCount;
    private long likeCount;
    private long collectCount;

    private String createTime;
    private String updateTime;
    private int status;

    private String image;
    private List<String> imageUrls;

    // --- 新增：用于详情页回显 ---
    private Boolean isLiked;
    private Boolean isCollected;

}