package com.hutao.backend.modules.user.dto;

import com.hutao.backend.common.model.PageQuery;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户分页查询入参。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Getter  // Lombok：生成 getter
@Setter  // Lombok：生成 setter，查询参数绑定需要
public class UserQueryDTO extends PageQuery {

    /** 用户名，模糊查询，可空 */
    private String username;

    /** 角色，精确查询，可空 */
    private String role;

    /** 状态，精确查询，可空 */
    private Integer status;
}
