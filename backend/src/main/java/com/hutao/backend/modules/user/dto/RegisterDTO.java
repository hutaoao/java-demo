package com.hutao.backend.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册入参。
 *
 * <p>用户名限制 4-32 位、字母/数字/下划线；密码 6-32 位；昵称可空。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter/toString 等
public class RegisterDTO {

    /** 用户名，唯一 */
    @NotBlank(message = "username 不能为空")  // jakarta.validation：不能为 null、空串、纯空白
    @Size(min = 4, max = 32, message = "username 长度需在 4-32 之间")  // jakarta.validation：长度范围
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username 只能包含字母、数字、下划线")  // jakarta.validation：正则匹配
    private String username;

    /** 密码，明文只在这里出现，入库前会 BCrypt 加密 */
    @NotBlank(message = "password 不能为空")  // jakarta.validation：不能为 null、空串、纯空白
    @Size(min = 6, max = 32, message = "password 长度需在 6-32 之间")  // jakarta.validation：长度范围
    private String password;

    /** 昵称，可空 */
    @Size(max = 32, message = "nickname 不能超过 32 个字符")  // jakarta.validation：长度上限
    private String nickname;
}
