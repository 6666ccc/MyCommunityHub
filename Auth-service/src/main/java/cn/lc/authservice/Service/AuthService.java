package cn.lc.authservice.Service;


import cn.lc.commonlibrary.Result.Result;
import cn.lc.authservice.POJO.DTO.AuthRegisterDTO;
import cn.lc.authservice.POJO.DTO.LoginDTO;
import cn.lc.authservice.POJO.DTO.RePasswordDTO;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    Result register(AuthRegisterDTO registerDTO);

    Result login(LoginDTO loginDTO);

    Result logout(String token);

    Result resetPassword(RePasswordDTO passwordDTO, Long userId);
}
