package com.hutao.backend.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录入参。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter/toString 等
public class LoginDTO {

    /** 用户名 */
    @NotBlank(message = "username 不能为空")  // jakarta.validation：不能为 null、空串、纯空白
    private String username;

    /** 密码（明文只在登录请求里出现） */
    @NotBlank(message = "password 不能为空")  // jakarta.validation：不能为 null、空串、纯空白
    private String password;
}
