package com.hutao.backend.modules.user.controller;

import com.hutao.backend.common.annotation.RequireRole;
import com.hutao.backend.common.model.PageVO;
import com.hutao.backend.common.model.Result;
import com.hutao.backend.modules.user.dto.UserCreateDTO;
import com.hutao.backend.modules.user.dto.UserQueryDTO;
import com.hutao.backend.modules.user.dto.UserUpdateDTO;
import com.hutao.backend.modules.user.service.UserService;
import com.hutao.backend.modules.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 账号管理接口，仅管理员可访问。
 *
 * <p>管理员可以创建账号、编辑昵称/角色/状态、重置密码；不能禁用自己或修改自己的角色。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestController  // Spring Web：REST 控制器
@RequestMapping("/api/users")  // Spring Web：统一路径前缀
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
@Tag(name = "账号管理", description = "管理员管理账号")  // swagger：接口分组与说明
public class UserController {

    private final UserService userService;

    /**
     * 分页查询账号。
     *
     * @param query 分页与筛选条件
     * @return 分页结果
     */
    @Operation(summary = "分页查询账号")  // swagger：接口摘要
    @RequireRole("ADMIN")  // 本项目自定义：仅 ADMIN 可访问
    @GetMapping  // Spring Web：响应 HTTP GET /api/users
    public Result<PageVO<UserVO>> page(@Valid UserQueryDTO query) {
        return Result.ok(userService.page(query));
    }

    /**
     * 创建账号。
     *
     * @param dto 创建入参
     * @return 新用户 id
     */
    @Operation(summary = "创建账号")  // swagger：接口摘要
    @RequireRole("ADMIN")  // 本项目自定义：仅 ADMIN 可访问
    @PostMapping  // Spring Web：响应 HTTP POST /api/users
    public Result<Long> create(@Valid @RequestBody UserCreateDTO dto) {  // @Valid：触发校验；@RequestBody：JSON 转 DTO
        return Result.ok(userService.create(dto));
    }

    /**
     * 编辑账号。
     *
     * @param id  用户 id
     * @param dto 编辑入参
     * @return 空响应
     */
    @Operation(summary = "编辑账号")  // swagger：接口摘要
    @RequireRole("ADMIN")  // 本项目自定义：仅 ADMIN 可访问
    @PutMapping("/{id}")  // Spring Web：响应 HTTP PUT /api/users/{id}
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {  // @PathVariable：取路径变量
        userService.update(id, dto);
        return Result.ok();
    }
}
