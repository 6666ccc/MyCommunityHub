package cn.lc.postservice.Service.Impl;

import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import cn.lc.commonlibrary.RabbitEvent.EsEvent;
import cn.lc.commonlibrary.Result.Result;
import cn.lc.postservice.Feign.CommentFeign;
import cn.lc.postservice.Feign.UserFeign;
import cn.lc.postservice.Mapper.PostMapper;
import cn.lc.postservice.POJO.Post;
import cn.lc.postservice.POJO.Tage;
import cn.lc.postservice.POJO.User;
import cn.lc.postservice.POJO.VO.CommentVO;
import cn.lc.postservice.POJO.VO.PostVO;
import cn.lc.postservice.mq.produce.PostProduce;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lc
 */
@Slf4j
@Service
public class PostServiceImpl implements cn.lc.postservice.Service.PostService {
    @Autowired
    private UserFeign userFeign;
    @Autowired
    private PostMapper postMapping;
    @Autowired
    private PostProduce postProduce;
    @Autowired
    private CommentFeign commentFeign;
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 发帖
     */
    @Override
    @GlobalTransactional(name = "test-create-post", rollbackFor = Exception.class)
    public Result<Long> postOut(Post post, Long userId) {
        // 1. 设置作者ID
        post.setUserId(userId);

        // 设置时间
        String now = LocalDateTime.now().toString();
        post.setCreateTime(now);
        post.setUpdateTime(now);

        // 2. 插入数据库
        Long rows = postMapping.insertPost(post);
        Long postId = post.getId();

        if (postId == null || rows <= 0) {
            return Result.error("发帖失败");
        }

        // 3. 发送 ES 同步消息
        sendEsMessage(post, "add");

        log.info("用户 {} 发帖成功, 文章ID: {}", userId, postId);
        return Result.success(postId);
    }

    /**
     * 获取单个文章详情TODO
     */
    @Override
    public Result<Post> postDetail(Long id) {
        Post post = postMapping.getPostById(id);
        if (post == null) {
            return Result.error("文章不存在");
        }

        Result<User> userResult = userFeign.getUserInfoById(post.getUserId());
        if (userResult != null && userResult.getData() != null) {
            post.setUsername(userResult.getData().getNickname());
        }

        // 获取图片
        post.setImageUrls(postMapping.getImageUrls(id));
        // 增加阅读量
        postMapping.addViews(id);

        // 创建 PostVO 并复制属性
        PostVO postVO = new PostVO();
        BeanUtils.copyProperties(post, postVO);

        //获取该文章的评论
        Result commentByPostId = commentFeign.getCommentByPostId(id);

        if (commentByPostId != null && commentByPostId.getData() != null) {
            try {
                List<CommentVO> commentVOS = objectMapper.convertValue(commentByPostId.getData(), new TypeReference<>() {
                });
                postVO.setComments(commentVOS);
                postVO.setCommentCount((long) commentVOS.size());
            } catch (IllegalArgumentException e) {
                log.error("评论数据转换失败", e);
            }
        }
        log.info("最终返回给前端的数据为:{}",postVO);
        return Result.success(postVO);
    }

    /**
     * 分页查询帖子列表
     */
    @Override
    public PageInfo<Post> listPosts(int pageNum, int pageSize, String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        ArrayList<Post> posts = postMapping.listPosts(pageNum, pageSize, keyword);

        for (Post post : posts) {
            // 填充作者信息
            Result<User> userResult = userFeign.getUserInfoById(post.getUserId());
            if (userResult != null && userResult.getData() != null) {
                post.setUsername(userResult.getData().getNickname());
            }
            post.setImageUrls(postMapping.getImageUrls(post.getId()));
        }
        return new PageInfo<>(posts);
    }

    /**
     * 删除帖子
     */
    @Override
    public Result<String> deletePost(Long id, Long userId) {
        Post post = postMapping.getPostById(id);
        if (post == null) {
            return Result.error("文章不存在");
        }

        // 权限检查
        if (checkPermission(post, userId)) {
            return Result.error("没有权限删除");
        }

        if (postMapping.delectPost(id) > 0) {
            // 异步删除关联资源（评论、图片记录、OSS文件）
            DeleteImagesEvent event = new DeleteImagesEvent();
            event.setArticleId(id);
            event.setImageUrls(postMapping.getImageUrls(id));

            postProduce.sendDeleteCommentMessage(event);
            postProduce.sendDeleteImageUrlMessage(event);
            postProduce.sendDeleteImageMessage(event);

            // 同步删除 ES 索引
            postProduce.sendWritePostMessageToEs(
                    EsEvent.builder()
                            .id(id)
                            .doType("delete")
                            .build()
            );
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 修改帖子
     */
    @Override
    public Result<String> updatePost(Long id, Post post, Long userId) {
        Post oldPost = postMapping.getPostById(id);
        if (oldPost == null) {
            return Result.error("文章不存在");
        }

        if (checkPermission(oldPost, userId)) {
            return Result.error("没有权限修改");
        }

        post.setUpdateTime(LocalDateTime.now().toString());
        if (postMapping.updatePost(id, post) > 0) {
            // 更新 ES
            Post updated = postMapping.getPostById(id);
            sendEsMessage(updated, "update");
            return Result.success("修改成功");
        }
        return Result.error("修改失败");
    }

    /**
     * 点赞帖子
     */
    @Override
    public Result<String> likePost(Long id, Long userId) {
        try {
            if (postMapping.insertLike(userId, id) > 0) {
                postProduce.sendUpdateCountMessage(id, "LIKE", 1);
                return Result.success("点赞成功");
            }
        } catch (Exception e) {
            return Result.error("已点过赞");
        }
        return Result.error("点赞失败");
    }

    /**
     * 取消点赞
     */
    @Override
    public Result<String> unlikePost(Long id, Long userId) {
        if (postMapping.deleteLike(userId, id) > 0) {
            postProduce.sendUpdateCountMessage(id, "LIKE", -1);
            return Result.success("取消成功");
        }
        return Result.error("未点赞过");
    }

    /**
     * 收藏
     */
    @Override
    public Result<String> collectPost(Long id, Long userId) {
        try {
            if (postMapping.insertCollection(userId, id) > 0) {
                postProduce.sendUpdateCountMessage(id, "COLLECT", 1);
                return Result.success("收藏成功");
            }
        } catch (Exception e) {
            return Result.error("已收藏");
        }
        return Result.error("收藏失败");
    }

    /**
     * 权限检查辅助方法
     */
    private boolean checkPermission(Post post, Long userId) {
        // 1. 检查是否是作者本人
        if (post.getUserId().equals(userId)) {
            return false;
        }

        // 2. 检查是否是管理员 (需要调一次 UserFeign 确认角色)
        Result<User> userResult = userFeign.getUserInfoById(userId);
        if (userResult != null && userResult.getData() != null) {
            return userResult.getData().getRole() != 1;
        }
        return true;
    }

    /**
     * 发送 ES 消息辅助方法
     */
    private void sendEsMessage(Post post, String type) {
        EsEvent esEvent = new EsEvent();
        esEvent.setId(post.getId());
        esEvent.setTitle(post.getTitle());
        esEvent.setContent(post.getContent());
        esEvent.setUserId(post.getUserId());
        esEvent.setLikeCount((int) post.getLikeCount());
        esEvent.setDoType(type);
        esEvent.setCreateTime(LocalDateTime.now());
        postProduce.sendWritePostMessageToEs(esEvent);
    }

    @Override
    public Result<String> upload(String url, long postId) {
        postMapping.inserImage(url, postId);
        return Result.success("上传成功");
    }

    @Override
    public Result<String> uncollectPost(Long id, Long userId) {
        if (postMapping.deleteCollection(userId, id) > 0) {
            postProduce.sendUpdateCountMessage(id, "COLLECT", -1);
            return Result.success("取消成功");
        }
        return Result.error("未收藏过");
    }

    /**
     * todo
     * 获取标签数据
     * @return
     */
    @Override
    public Result<List<Tage>> getTage() {
        return null;
    }
}