package cn.lc.userservice.Service.Impl;

import cn.lc.userservice.Mapper.UserMapper;
import cn.lc.userservice.POJO.UserInfo;
import cn.lc.commonlibrary.Result.Result;
import cn.lc.commonlibrary.RabbitEvent.DeleteImagesEvent;
import cn.lc.userservice.Service.UserService;
import cn.lc.userservice.mq.Producer.MessageProducer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class UserInfoServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MessageProducer messageProducer;

    /**
     * 初始化用户信息
     * 场景：接收来自 Auth-Service 的 RabbitMQ 注册消息后调用
     */
    @Override
    @Transactional
    public Result initUserInfo(UserInfo userInfo) {
        log.info("初始化用户业务资料, userId: {}", userInfo.getUserId());
        try {
            // 检查是否已经初始化过，防止 MQ 重复消费
            UserInfo exist = userMapper.getUserInfoById(userInfo.getUserId());
            if (exist != null) {
                return Result.success("资料已存在，无需初始化");
            }
            userMapper.initUserInfo(userInfo);
            return Result.success("初始化成功");
        } catch (Exception e) {
            log.error("初始化用户资料异常", e);
            return Result.error("初始化资料失败");
        }
    }

    /**
     * 更新用户信息
     * 权限：只允许修改 nickname, bio, email
     */
    @Override
    public Result updateUserInfo(UserInfo user) {
        log.info("更新用户业务资料: {}", user.getUserId());
        // 注意：不再通过 username 查询，全部改为 userId
        UserInfo current = userMapper.getUserInfoById(user.getUserId());
        if (current == null) {
            return Result.error("用户不存在");
        }

        userMapper.updateUserInfo(user);
        return Result.success("修改成功");
    }

    /**
     * 通过 ID 获取用户信息
     * 场景：个人中心展示、文章作者展示
     */
    @Override
    public Result<UserInfo> getUserInfoById(Long id) {
        UserInfo userInfo = userMapper.getUserInfoById(id);
        if (userInfo == null) {
            return Result.error("用户不存在");
        }
        return Result.success(userInfo);
    }

    /**
     * 上传/更新头像
     */
    @Override
    @Transactional
    public Result uploadAvatar(String url, Long userId) {
        log.info("更新用户头像, userId: {}", userId);

        UserInfo current = userMapper.getUserInfoById(userId);
        if (current == null) {
            return Result.error("用户资料不存在");
        }

        // 发送事件通知 file-service 删除 OSS/COS 上的旧头像
        if (current.getAvatar() != null && !current.getAvatar().isEmpty()) {
            DeleteImagesEvent event = new DeleteImagesEvent();
            event.setImageUrls(Collections.singletonList(current.getAvatar()));
            messageProducer.sendAvatarDeleteMessage(event);
        }

        // 更新数据库记录
        userMapper.updateUserAvatar(url, userId);
        return Result.success("头像更新成功");
    }

    @Override
    public Result follow(Long userId, Long targetId) {
        return null;
    }

    @Override
    public Result getFollowers(Long userId) {
        return null;
    }

    /**
     * 批量获取用户信息
     *
     * @param ids
     * @return
     */
    @Override
    public List<UserInfo> getUserInfoBatch(List<Long> ids) {
        try {
            //1. 校验ids是否为空
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }
            //2. 调用mapper方法查询用户信息
            List<UserInfo> userInfoBatch = userMapper.getUserInfoBatch(ids);
            log.info("批量获取用户信息,查询到的数据为:{}",userInfoBatch);
            //TODO
            return userInfoBatch;
        } catch (Exception e) {
            log.error("批量获取用户信息异常", e);
            return Collections.emptyList();
        }
    }
}
