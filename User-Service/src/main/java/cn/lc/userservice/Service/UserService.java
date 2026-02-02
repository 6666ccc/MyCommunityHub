package cn.lc.userservice.Service;

import cn.lc.userservice.POJO.UserInfo;
import cn.lc.commonlibrary.Result.Result;

import java.util.List;

public interface UserService {

    /**
     * 初始化用户信息 (由 MQ 消费者调用，用于 Auth 注册后的数据同步)
     */
    Result initUserInfo(UserInfo userInfo);

    /**
     * 根据用户 ID 获取业务资料
     */
    Result<UserInfo> getUserInfoById(Long userId);

    /**
     * 更新用户业务资料 (昵称、简介等)
     */
    Result updateUserInfo(UserInfo userInfo);

    /**
     * 更新头像记录
     */
    Result uploadAvatar(String url, Long userId);

    // --- 社交业务扩展 ---

    /**
     * 关注用户
     */
    Result follow(Long userId, Long targetId);

    /**
     * 获取粉丝列表
     */
    Result getFollowers(Long userId);

    List<UserInfo> getUserInfoBatch(List<Long> ids);
}
