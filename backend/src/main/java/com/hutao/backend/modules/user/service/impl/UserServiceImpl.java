package com.hutao.backend.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hutao.backend.common.context.LoginUser;
import com.hutao.backend.common.context.UserContext;
import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.framework.jwt.JwtUtils;
import com.hutao.backend.modules.user.dto.LoginDTO;
import com.hutao.backend.modules.user.dto.RegisterDTO;
import com.hutao.backend.modules.user.entity.User;
import com.hutao.backend.modules.user.mapper.UserMapper;
import com.hutao.backend.modules.user.service.UserService;
import com.hutao.backend.modules.user.vo.LoginVO;
import com.hutao.backend.modules.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 用户业务实现。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Service  // Spring：注册为业务层 Bean
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public Long register(RegisterDTO dto) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (exists > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        // 明文密码只在内存里出现一次，入库前 BCrypt 哈希
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        // 第一个注册的用户是管理员，之后注册的都是编辑
        user.setRole(userMapper.selectCount(null) == 0 ? "ADMIN" : "EDITOR");
        user.setStatus(1);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 并发注册时唯一索引兜底
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        return user.getId();
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            // 用户不存在和密码错误返回同一条消息，避免被枚举用户名
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole());
        String token = jwtUtils.generate(loginUser);
        return new LoginVO(token, "Bearer", jwtUtils.getExpireSeconds(), toVO(user));
    }

    @Override
    public UserVO currentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return toVO(user);
    }

    /**
     * Entity → VO，password 不拷贝。
     *
     * @param user 用户实体
     * @return 用户出参
     */
    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);  // Spring：同名属性拷贝；UserVO 没有 password，不会带出
        return vo;
    }
}
