package cn.lc.commentservice.POJO;

import cn.lc.commentservice.POJO.VO.CommentVo;
import lombok.Data;

import java.util.List;

/**
 * @author lc
 */
@Data
public class comment {
    private Long id;
    private Long postId;
    private Long userId;
    private String nickname;
    private Long parentId;
    private String content;
    private Integer likeCount;
    private Integer status;
    private String createTime;
    private String updateTime;
    private List<CommentVo> childComment;
}
