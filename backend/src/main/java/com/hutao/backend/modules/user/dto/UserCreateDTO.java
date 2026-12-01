package com.hutao.backend.modules.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员创建账号的入参。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter
public class UserCreateDTO {

    /** 用户名，唯一 */
    @NotBlank(message = "username 不能为空")  // jakarta.validation：不能为 null、空串、纯空白
    @Size(min = 4, max = 32, message = "username 长度需在 4-32 之间")  // jakarta.validation：长度范围
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username 只能包含字母、数字、下划线")  // jakarta.validation：正则
    private String username;

    /** 初始密码 */
    @NotBlank(message = "password 不能为空")  // jakarta.validation：不能为 null、空串、纯空白
    @Size(min = 6, max = 32, message = "password 长度需在 6-32 之间")  // jakarta.validation：长度范围
    private String password;

    /** 昵称，可空 */
    @Size(max = 32, message = "nickname 不能超过 32 个字符")  // jakarta.validation：长度上限
    private String nickname;

    /** 角色：ADMIN / EDITOR，不传默认 EDITOR */
    @Pattern(regexp = "ADMIN|EDITOR", message = "role 只能是 ADMIN 或 EDITOR")  // jakarta.validation：正则
    private String role;

    /** 状态：1 启用，0 禁用，不传默认 1 */
    @Min(value = 0, message = "status 只能是 0 或 1")  // jakarta.validation：最小值
    @Max(value = 1, message = "status 只能是 0 或 1")  // jakarta.validation：最大值
    private Integer status;
}
