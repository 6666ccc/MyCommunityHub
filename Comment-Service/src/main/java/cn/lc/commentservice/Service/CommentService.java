package cn.lc.commentservice.Service;


import cn.lc.commentservice.POJO.VO.CommentVo;
import cn.lc.commonlibrary.Result.Result;
import org.springframework.stereotype.Service;


/**
 * @author lc
 */
@Service
public interface CommentService {
    Result getCommentByPostId(Long postId);

    Result<String> addComment(CommentVo comment, Long userId);

    Result<String> deleteComment(Long commentId, Long userId);

    Result getUserComments(Long userId);

    Result<String> likeComment(Long commentId, Long userId);

    Result<String> unlikeComment(Long commentId, Long userId);

    Result<String> deleteCommentByPostId(Long postId, Long userId);
}
