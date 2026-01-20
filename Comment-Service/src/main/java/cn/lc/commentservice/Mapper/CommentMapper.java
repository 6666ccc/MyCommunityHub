package cn.lc.commentservice.Mapper;


import cn.lc.commentservice.POJO.VO.CommentVo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author lc
 */
@Mapper
public interface CommentMapper {

    List<CommentVo> getCommentByPostId(Long postId);

    CommentVo getCommentById(Long parentId);

    int addComment(CommentVo comment);

    int deleteComment(Long commentId, Long userId);

    List<CommentVo> getUserComments(Long id);

    int like(Long commentId);

    int unlike(Long commentId);

    int deleteCommentByPostId(Long articleId);
}
