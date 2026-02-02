package cn.lc.authservice.service;


import cn.lc.commonlibrary.Result.Result;
import cn.lc.authservice.pojo.dto.AuthRegisterDTO;
import cn.lc.authservice.pojo.dto.LoginDTO;
import cn.lc.authservice.pojo.dto.RePasswordDTO;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    Result register(AuthRegisterDTO registerDTO);

    Result login(LoginDTO loginDTO);

    Result logout(String token);

    Result resetPassword(RePasswordDTO passwordDTO, Long userId);
}
