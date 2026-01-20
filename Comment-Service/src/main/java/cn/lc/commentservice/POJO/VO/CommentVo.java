package cn.lc.commentservice.POJO.VO;

import cn.lc.commentservice.POJO.comment;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author lc
 */
@EqualsAndHashCode(callSuper = true)// 继承父类属性
@Data
public class CommentVo extends comment {
    //根评论,主要用来临时存储递归算法得出的根评论,这样可以释放parentId用于展示谁回复谁
    public Long rootComment;
}
