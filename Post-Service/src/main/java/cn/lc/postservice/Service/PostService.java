package cn.lc.postservice.Service;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.POJO.Post;
import cn.lc.postservice.POJO.Tage;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * 帖子业务接口
 * 已重构：全面使用 userId (Long) 替代 username (String)
 * @author lc
 */
public interface PostService {

    /**
     * 发布帖子
     */
    Result<Long> postOut(Post post, Long userId);

    /**
     * 获取帖子详情
     */
    Result<Post> postDetail(Long id);

    /**
     * 分页查询帖子列表
     */
    PageInfo<Post> listPosts(int pageNum, int pageSize, String keyword);

    /**
     * 删除帖子
     */
    Result<String> deletePost(Long id, Long userId);

    /**
     * 修改帖子
     */
    Result<String> updatePost(Long id, Post post, Long userId);

    /**
     * 关联图片与帖子
     */
    Result<String> upload(String url, long postId);

    /**
     * 点赞帖子
     */
    Result<String> likePost(Long id, Long userId);

    /**
     * 取消点赞
     */
    Result<String> unlikePost(Long id, Long userId);


    /**
     * 收藏帖子
     */
    Result<String> collectPost(Long id, Long userId);

    /**
     * 取消收藏
     */
    Result<String> uncollectPost(Long id, Long userId);

    /**
     * todo
     * 获取标签
     * @return
     */
    Result<List<Tage>> getTage();
}