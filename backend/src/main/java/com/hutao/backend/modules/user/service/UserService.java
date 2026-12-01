package com.hutao.backend.modules.user.service;

import com.hutao.backend.modules.user.dto.LoginDTO;
import com.hutao.backend.modules.user.dto.RegisterDTO;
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
}
