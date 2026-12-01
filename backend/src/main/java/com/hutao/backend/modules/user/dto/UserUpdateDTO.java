package com.hutao.backend.modules.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理员编辑账号的入参。
 *
 * <p>字段都可空：为 null 表示不修改；password 传了才重置。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter
public class UserUpdateDTO {

    /** 新密码，不传表示不修改 */
    @Size(min = 6, max = 32, message = "password 长度需在 6-32 之间")  // jakarta.validation：长度范围
    private String password;

    /** 昵称，不传表示不修改 */
    @Size(max = 32, message = "nickname 不能超过 32 个字符")  // jakarta.validation：长度上限
    private String nickname;

    /** 角色，不传表示不修改 */
    @Pattern(regexp = "ADMIN|EDITOR", message = "role 只能是 ADMIN 或 EDITOR")  // jakarta.validation：正则
    private String role;

    /** 状态，不传表示不修改 */
    @Min(value = 0, message = "status 只能是 0 或 1")  // jakarta.validation：最小值
    @Max(value = 1, message = "status 只能是 0 或 1")  // jakarta.validation：最大值
    private Integer status;
}
