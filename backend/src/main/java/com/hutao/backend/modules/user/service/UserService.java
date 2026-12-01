package com.hutao.backend.modules.user.service;

import com.hutao.backend.common.model.PageVO;
import com.hutao.backend.modules.user.dto.LoginDTO;
import com.hutao.backend.modules.user.dto.RegisterDTO;
import com.hutao.backend.modules.user.dto.UserCreateDTO;
import com.hutao.backend.modules.user.dto.UserQueryDTO;
import com.hutao.backend.modules.user.dto.UserUpdateDTO;
import com.hutao.backend.modules.user.vo.LoginVO;
import com.hutao.backend.modules.user.vo.UserVO;

/**
 * 用户业务接口。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
public interface UserService {

    /**
     * 注册账号。第一个注册的用户自动成为管理员。
     *
     * @param dto 注册入参
     * @return 新用户 id
     */
    Long register(RegisterDTO dto);

    /**
     * 登录并签发 token。
     *
     * @param dto 登录入参
     * @return token 与用户信息
     */
    LoginVO login(LoginDTO dto);

    /**
     * 查询当前登录用户。
     *
     * @return 用户信息
     */
    UserVO currentUser();

    /**
     * 分页查询用户（管理员）。
     *
     * @param query 分页与筛选条件
     * @return 分页结果
     */
    PageVO<UserVO> page(UserQueryDTO query);

    /**
     * 创建账号（管理员）。
     *
     * @param dto 创建入参
     * @return 新用户 id
     */
    Long create(UserCreateDTO dto);

    /**
     * 编辑账号（管理员）：昵称、角色、状态、可选重置密码。
     *
     * @param id  用户 id
     * @param dto 编辑入参
     */
    void update(Long id, UserUpdateDTO dto);
}
