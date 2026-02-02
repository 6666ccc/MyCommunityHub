package cn.lc.userservice.Controller;

import cn.lc.userservice.POJO.UserInfo;
import cn.lc.commonlibrary.Result.Result;
import cn.lc.userservice.Service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author lc
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取当前登录用户自己的信息
     * 逻辑：网关解析 JWT 后，将 userId 放入 Header 透传
     * * @param userId 从网关获取的当前用户ID
     */
    @GetMapping("/me")
    public Result getMyInfo(@RequestHeader("userId") Long userId) {
        log.info("获取当前用户信息，userId: {}", userId);
        return userService.getUserInfoById(userId);
    }

    /**
     * 根据用户ID获取用户信息 (内部/外部调用)
     * 常用于：文章详情页显示作者信息、社交列表展示
     *
     * @param id 用户ID
     */
    @GetMapping("/getUserInfoById")
    public Result getUserInfoById(@RequestParam("id") Long id) {
        return userService.getUserInfoById(id);
    }

    /**
     * 批量根据用户ID获取用户信息
     * 目前只有评论获取评论者信息时使用到
     * @param ids ID列表
     */
    @GetMapping("/getUserInfoBatch")
    public Result<List<UserInfo>> getUserInfoBatch(@RequestParam("ids") List<Long> ids) {
        return Result.success(userService.getUserInfoBatch(ids));
    }

    /**
     * 更新用户信息(不包括头像)
     *
     * @param userInfo 用户信息实体
     * @param userId 从网关获取的当前用户ID (确保用户只能改自己的数据)
     */
    @PostMapping("/updateUserInfo")
    public Result updateUserInfo(@RequestBody UserInfo userInfo,
                                 @RequestHeader("userId") Long userId) {
        userInfo.setUserId(userId);
        return userService.updateUserInfo(userInfo);
    }

    /**
     * 上传/更新头像
     * 逻辑：文件微服务返回 URL 后，调用此接口更新数据库地址
     *
     * @param url 头像访问地址
     * @param userId 从网关获取的当前用户ID
     */
    @PostMapping("/uploadAvatar")
    public Result uploadAvatar(@RequestParam("url") String url,
                               @RequestHeader("userId") Long userId) {
        log.info("更改用户头像接口被调用");
        return userService.uploadAvatar(url, userId);
    }

    /**
     * 关注用户/取消关注 (新增业务接口示例)
     */
    @PostMapping("/follow/{targetId}")
    public Result followUser(@PathVariable Long targetId,
                             @RequestHeader("userId") Long userId) {
        return userService.follow(userId, targetId);
    }

    @GetMapping("/test")
    public String test() {
        return "User-Service is running, business profile module only.";
    }
}
