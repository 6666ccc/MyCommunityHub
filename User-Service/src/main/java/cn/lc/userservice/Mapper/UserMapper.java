package cn.lc.userservice.Mapper;

import cn.lc.userservice.POJO.UserInfo;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    /**
     * 初始化用户信息 (由 MQ 触发)
     * 注意：插入时需显式包含 userId，因为它是从 Auth-Service 传过来的雪花 ID
     */
    int initUserInfo(UserInfo user);

    /**
     * 根据 ID 查询用户信息 (AuthConsumer 幂等校验及业务查询使用)
     */
    UserInfo findById(@Param("userId") Long userId);

    /**
     * 更新用户业务资料 (昵称、简介、性别、邮箱等)
     */
    int updateUserInfo(UserInfo user);

    /**
     * 修改头像
     */
    int updateUserAvatar(@Param("avatar") String avatar, @Param("userId") Long userId);

    /**
     * 逻辑删除或物理删除 (可选，配合账号注销场景)
     */
    int deleteById(@Param("userId") Long userId);

    /**
     *通过userID获取用户信息
     */
    UserInfo getUserInfoById(Long userId);

    /**
     * 批量获取用户信息
     *
     * @param ids
     * @return
     */
    List<UserInfo> getUserInfoBatch(List<Long> ids);
}