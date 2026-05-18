package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 操作user相关数据接口
 */
public interface UserMapper {

  /**
   * 新增
   */
  int insert(User user);

  /**
   * 删除
   */
  @Delete("delete from user where id = #{id}")
  int deleteById(Integer id);

  /**
   * 修改
   */
  int updateById(User user);

  /**
   * 根据ID查询
   */
  @Select("select * from user where id = #{id}")
  User selectById(Integer id);

  /**
   * 查询所有
   */
  List<User> selectAll(User user);

  @Select("select * from user where username = #{username}")
  User selectByUsername(String username);

  @Select("select * from user where username = #{username}")
  User findByUsername(String username);

  @Select("select * from user where name = #{name}")
  User selectByName(String name);

  @Select("select * from user where phone = #{phone}")
  User selectByPhone(String phone);

  @Select("select * from user where email = #{email}")
  User selectByEmail(String email);

  @Select("select * from user where openid = #{openid}")
  User selectByOpenid(String openid);

  @Update("update user set last_login_time = now() where id = #{id}")
  int updateLastLoginTime(Integer id);

  @Update("update user set is_disabled = #{isDisabled}, ban_reason = #{banReason} where id = #{id}")
  int updateDisableStatus(@Param("id") Integer id, @Param("isDisabled") Boolean isDisabled,
      @Param("banReason") String banReason);

  @Select("select * from admin where username = #{username}")
  com.example.entity.Admin selectAdminByUsername(String username);

  int updateAdminById(com.example.entity.Admin admin);

  @Select("select * from merchant where username = #{username}")
  com.example.entity.Merchant selectMerchantByUsername(String username);

  @Select("select * from merchant where phone = #{phone}")
  com.example.entity.Merchant selectMerchantByPhone(String phone);

  int updateMerchantById(com.example.entity.Merchant merchant);

  @Update("update user set password = #{password}")
  int updateAllUserPasswords(@Param("password") String password);

  @Update("update merchant set password = #{password}")
  int updateAllMerchantPasswords(@Param("password") String password);

  @Update("update admin set password = #{password}")
  int updateAllAdminPasswords(@Param("password") String password);

}