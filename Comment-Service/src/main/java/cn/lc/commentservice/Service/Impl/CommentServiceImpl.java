package cn.lc.commentservice.Service.Impl;

import cn.lc.commentservice.Feign.UserFeign;
import cn.lc.commentservice.Feign.NotificationFeign;
import cn.lc.commentservice.Mapper.CommentMapper;
import cn.lc.commentservice.POJO.User;
import cn.lc.commentservice.POJO.UserInfoDto;
import cn.lc.commentservice.POJO.NotificationCreateDTO;
import cn.lc.commentservice.POJO.VO.CommentVo;
import cn.lc.commentservice.Service.CommentService;
import cn.lc.commentservice.mq.consumer.CommentLikeConsumer;
import cn.lc.commentservice.mq.producer.LikeCommentProducer;
import cn.lc.commonlibrary.Result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lc
 */
@Slf4j
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final UserFeign userFeign;
    private final RabbitTemplate rabbitTemplate;
    private final LikeCommentProducer producer;
    private final NotificationFeign notificationFeign;

    public CommentServiceImpl(CommentMapper commentMapper, UserFeign userFeign, RabbitTemplate rabbitTemplate, LikeCommentProducer producer, NotificationFeign notificationFeign) {
        this.commentMapper = commentMapper;
        this.userFeign = userFeign;
        this.rabbitTemplate = rabbitTemplate;
        this.producer = producer;
        this.notificationFeign = notificationFeign;
    }


    /**
     * 获取文章下的所有评论
     *
     * @param postId 文章ID
     * @return 评论列表
     */
    @Override
    public Result<List<CommentVo>> getCommentByPostId(Long postId) {
        // 1. 获取该文章下的所有评论
        List<CommentVo> allComments = commentMapper.getCommentByPostId(postId);

        if (allComments == null || allComments.isEmpty()) {
            return Result.success(new ArrayList<>());
        }
        // 1.1 提取所有评论者的 ID（去重，避免重复查询）
        List<Long> userIds = allComments.stream()
                .map(CommentVo::getUserId)
                .distinct()
                .collect(Collectors.toList());

        Result<List<UserInfoDto>> userResult = userFeign.getUserInfoBatch(userIds);

        if (userResult != null && userResult.getData() != null) {
            Map<Long, UserInfoDto> userMap = userResult.getData().stream()
                    .collect(Collectors.toMap(UserInfoDto::getUserId, u -> u));

            allComments.forEach(comment -> {
                UserInfoDto user = userMap.get(comment.getUserId());
                if (user != null) {
                    comment.setNickname(user.getNickname());
                }
            });
        }

        // 2. 分离父级评论并建立映射 (你原本的逻辑)
        List<CommentVo> parentComments = new ArrayList<>();
        Map<Long, CommentVo> parentMap = new HashMap<>();

        for (CommentVo comment : allComments) {
            if (comment.getParentId() == null || comment.getParentId() == 0) {
                comment.setChildComment(new ArrayList<>());
                parentComments.add(comment);
                parentMap.put(comment.getId(), comment);
            }
        }

        // 3. 处理子评论
        for (CommentVo comment : allComments) {
            if (comment.getParentId() != null && comment.getParentId() > 0) {
                // 这里你使用了 rootComment 来找父节点，逻辑很清晰
                CommentVo parent = parentMap.get(comment.getRootComment());
                if (parent != null) {
                    parent.getChildComment().add(comment);
                }
            }
        }
        return Result.success(parentComments);
    }

    /**
     * 添加评论
     *
     * @param comment 评论对象
     * @return 添加结果
     */
    @Override
    public Result<String> addComment(CommentVo comment, Long userId) {
        log.info("从token解析得到的数据是:{}", userId);
        if (userId == null) {
            return Result.error("用户未登录");
        }
        comment.setUserId(userId);

        if (comment.getParentId() != null && comment.getParentId() > 0) {
            CommentVo parentCommentById = commentMapper.getCommentById(comment.getParentId());
            if (parentCommentById == null) {
                return Result.error("父级评论不存在");
            }
            Long parentRoot = parentCommentById.getRootComment();
            if (parentRoot == null || parentRoot == 0) {
                comment.setRootComment(parentCommentById.getId());
            } else {
                comment.setRootComment(parentRoot);
            }
            
            // 只有当回复他人时才发送通知
            if (!userId.equals(parentCommentById.getUserId())) {
                NotificationCreateDTO dto = new NotificationCreateDTO();
                dto.setFromUserId(userId);
                dto.setToUserId(parentCommentById.getUserId());
                dto.setType(0);
                dto.setTargetId(parentCommentById.getId());
                dto.setContent(comment.getContent());
                try {
                    log.info("满足通知条件: 用户{} 回复 用户{}, 准备调用通知服务...", userId, parentCommentById.getUserId());
                    notificationFeign.createNotification(dto);
                    log.info("通知服务调用完成");
                } catch (Exception e) {
                    log.error("发送评论回复通知失败: {}", e.getMessage(), e);
                }
            } else {
                log.info("用户 {} 回复了自己，跳过发送通知", userId);
            }
        } else {
            log.info("这是一级评论(对帖子的评论), 当前逻辑未配置通知帖子作者, 跳过通知");
            comment.setRootComment(0L);
        }
        comment.setLikeCount(0);
        comment.setStatus(1);

        commentMapper.addComment(comment);
        return Result.success("评论成功");
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     * @return 删除结果
     */
    @Override
    public Result<String> deleteComment(Long commentId, Long userId) {
        Result<User> userByUsername = userFeign.getUserByUsername(userId);
        User userData = userByUsername.getData();
        if (userData == null) {
            return Result.error("用户不存在");
        }
        CommentVo commentById = commentMapper.getCommentById(commentId);

        if (!commentById.getUserId().equals(userData.getId()) || userData.getStatus() != 0) {
            return Result.error("用户没有权限");
        } else {
            int i = commentMapper.deleteComment(commentId, userData.getId());
            return i > 0 ? Result.success("删除成功") : Result.error("删除失败");
        }
    }

    /**
     * 获取用户所有评论
     *
     * @param username 用户名
     * @return 评论列表
     */
    @Override
    public Result<List<CommentVo>> getUserComments(Long username) {
        Result<User> userByUsername = userFeign.getUserByUsername(username);
        User userData = userByUsername.getData();
        if (userData == null) {
            return Result.error("用户不存在");
        }
        List<CommentVo> userComments = commentMapper.getUserComments(userData.getId());
        return Result.success(userComments);
    }

    /**
     * 点赞评论
     *
     * @param commentId 评论ID
     * @param userId    用户名
     * @return 点赞结果
     */
    @Override
    public Result<String> likeComment(Long commentId, Long userId) {
        producer.sendLikeEvent(commentId, userId, true);
        try {
            CommentVo target = commentMapper.getCommentById(commentId);
            if (target != null && !userId.equals(target.getUserId())) {
                NotificationCreateDTO dto = new NotificationCreateDTO();
                dto.setFromUserId(userId);
                dto.setToUserId(target.getUserId());
                dto.setType(2);
                dto.setTargetId(commentId);
                dto.setContent(target.getContent());
                notificationFeign.createNotification(dto);
            }
        } catch (Exception e) {
            log.error("发送评论点赞通知失败", e);
        }
        return Result.success("点赞请求已提交");
    }

    /**
     * 取消点赞评论
     *
     * @param commentId 评论ID
     * @param userId    用户名
     * @return 取消点赞结果
     */

    @Override
    public Result<String> unlikeComment(Long commentId, Long userId) {
        producer.sendLikeEvent(commentId, userId, false);
        return Result.success("取消点赞请求已提交");
    }

    /**
     * 删除文章下的所有评论
     *
     * @param postId 文章ID
     * @param userId 用户名
     * @return 删除结果
     */
    @Override
    public Result<String> deleteCommentByPostId(Long postId, Long userId) {
        // 1. 校验用户是否存在
        Result<User> userResult = userFeign.getUserByUsername(userId);
        User userData = userResult.getData();
        if (userData == null) {
            return Result.error("用户不存在");
        }

        // 2. 删除评论
        try {
            int rows = commentMapper.deleteCommentByPostId(postId);
            log.info("用户 {} 删除了文章 {} 下的 {} 条评论", userId, postId, rows);
            return Result.success("删除成功，共删除 " + rows + " 条评论");
        } catch (Exception e) {
            log.error("删除文章评论失败: {}", e.getMessage());
            return Result.error("删除评论失败");
        }
    }

}
