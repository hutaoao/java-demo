package com.hutao.backend.modules.user.controller;

import com.hutao.backend.common.model.Result;
import com.hutao.backend.modules.user.dto.LoginDTO;
import com.hutao.backend.modules.user.dto.RegisterDTO;
import com.hutao.backend.modules.user.service.UserService;
import com.hutao.backend.modules.user.vo.LoginVO;
import com.hutao.backend.modules.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：注册、登录、当前用户。
 *
 * <p>登录/注册不经过 JWT 拦截器；{@code /api/auth/me} 需要带 token。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestController  // Spring Web：REST 控制器
@RequestMapping("/api/auth")  // Spring Web：统一路径前缀
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
@Tag(name = "认证", description = "注册、登录、当前用户")  // swagger：接口分组与说明
public class AuthController {

    private final UserService userService;

    /**
     * 注册账号，第一个注册的用户自动成为管理员。
     *
     * @param dto 注册入参
     * @return 新用户 id
     */
    @Operation(summary = "注册账号")  // swagger：接口摘要
    @PostMapping("/register")  // Spring Web：响应 HTTP POST /api/auth/register
    public Result<Long> register(@Valid @RequestBody RegisterDTO dto) {  // @Valid：触发校验；@RequestBody：JSON 转 DTO
        return Result.ok(userService.register(dto));
    }

    /**
     * 登录并签发 token。
     *
     * @param dto 登录入参
     * @return token 与用户信息
     */
    @Operation(summary = "登录并获取 token")  // swagger：接口摘要
    @PostMapping("/login")  // Spring Web：响应 HTTP POST /api/auth/login
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {  // @Valid：触发校验；@RequestBody：JSON 转 DTO
        return Result.ok(userService.login(dto));
    }

    /**
     * 当前登录用户。
     *
     * @return 用户信息
     */
    @Operation(summary = "查询当前登录用户")  // swagger：接口摘要
    @GetMapping("/me")  // Spring Web：响应 HTTP GET /api/auth/me
    public Result<UserVO> me() {
        return Result.ok(userService.currentUser());
    }
}
