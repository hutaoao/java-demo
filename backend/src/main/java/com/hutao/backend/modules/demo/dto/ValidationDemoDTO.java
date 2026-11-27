package com.hutao.backend.modules.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 参数校验演示用的请求体。
 *
 * <p>字段上的注解就是"校验规则"，由 {@code @Valid} 触发；校验失败会抛异常，
 * 被全局异常处理器统一转成 1000 响应。
 *
 * <p>类比前端：相当于表单的 rules 配置，只是校验发生在后端，无法被绕过。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter 等，JSON 反序列化需要 setter
public class ValidationDemoDTO {

    /** 名称，不能为空白 */
    @NotBlank(message = "name 不能为空")  // jakarta.validation：字符串不能为 null、空串或纯空白
    private String name;

    /** 年龄，必须在 1-150 之间 */
    @Min(value = 1, message = "age 必须大于等于 1")  // jakarta.validation：数值不能小于 1
    @Max(value = 150, message = "age 不能超过 150")  // jakarta.validation：数值不能大于 150
    private Integer age;

    /** 邮箱，必须符合邮箱格式 */
    @Email(message = "email 格式不正确")  // jakarta.validation：字符串必须是合法邮箱格式
    private String email;
}
