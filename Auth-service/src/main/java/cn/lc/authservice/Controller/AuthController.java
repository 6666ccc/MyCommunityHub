package cn.lc.authservice.controller;

import cn.lc.commonlibrary.Result.Result;
import cn.lc.authservice.pojo.dto.AuthRegisterDTO;
import cn.lc.authservice.pojo.dto.LoginDTO;
import cn.lc.authservice.pojo.dto.RePasswordDTO;
import cn.lc.authservice.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // 1. 注册 (Auth-Service 独有逻辑)
    @PostMapping("/register")
    public Result register(@RequestBody AuthRegisterDTO registerDTO) {
        return authService.register(registerDTO);
    }

    // 2. 登录 (返回 JWT)
    @PostMapping("/login")
    public Result login(@RequestBody LoginDTO loginDTO) {
        return authService.login(loginDTO);
    }

    // 3. 登出
    @PostMapping("/logout")
    public Result logout(@RequestHeader("Authorization") String token) {
        return authService.logout(token);
    }

    // 4. 重置密码
    @PostMapping("/password/reset")
    public Result resetPassword(@RequestBody RePasswordDTO passwordDTO,
                                @RequestHeader("userId") Long userId) {
        return authService.resetPassword(passwordDTO, userId);
    }
}