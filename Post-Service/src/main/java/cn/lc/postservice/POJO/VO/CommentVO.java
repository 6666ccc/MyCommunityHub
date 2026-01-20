package cn.lc.postservice.POJO.VO;

import lombok.Data;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long postId;
    private Long userId;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private String createTime;
    private String updateTime;
    private List<CommentVO> childComment;
    private Long rootComment;
}
