package cn.lc.authservice.Mapper;

import cn.lc.authservice.POJO.AuthAccount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuthMapper {

    /**
     * 插入新账号 (注册时调用)
     */
    int insertAccount(AuthAccount account);

    /**
     * 根据用户名查询 (登录校验)
     */
    AuthAccount findByUsername(@Param("username") String username);

    /**
     * 根据 ID 查询 (用于修改密码前的校验)
     */
    AuthAccount findById(@Param("id") Long id);

    /**
     * 更新密码
     */
    int updatePassword(@Param("userId") Long userId, @Param("newPassword") String newPassword);

    /**
     * 更新账号状态 (0-正常, 1-封禁, 2-注销)
     */
    int updateStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 检验是否邮箱重复
     * @param email
     * @return
     */
    AuthAccount findByEmail(String email);


    /**
     * 1. 根据角色代码获取角色 ID (例如输入 'ROLE_USER')
     * 使用注解方式，省去写 XML
     */
    @Select("SELECT id FROM role WHERE code = #{code}")
    Long findRoleIdByCode(@Param("code") String code);

    /**
     * 2. 绑定用户与角色 (往 user_role 表插入数据)
     */
    @Insert("INSERT INTO user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    int assignRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}