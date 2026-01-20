package cn.lc.postservice.POJO.VO;

import cn.lc.postservice.POJO.Post;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PostVO extends Post {
    private List<CommentVO> comments;
    private Long commentCount;
}
