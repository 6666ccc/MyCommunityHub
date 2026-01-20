package cn.lc.commonlibrary.util;

import java.util.UUID;

public class TokenUtil {

    // 生成随机 UUID token
    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
