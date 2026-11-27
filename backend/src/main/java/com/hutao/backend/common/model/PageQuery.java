package com.hutao.backend.common.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 分页查询基类，统一分页入参。
 *
 * <p>列表接口的查询对象继承它，避免每个接口重复声明 pageNum/pageSize。
 * 页大小上限 100，防止前端传超大值把数据库拖垮。
 *
 * <p>注意：这里只做参数承载，不依赖 MyBatis-Plus 的 Page；
 * Service 负责转换成 Page，接口层不暴露框架类型。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Data  // Lombok：生成 getter/setter/toString/equals/hashCode；查询参数绑定需要 setter
public class PageQuery {

    /** 页码，从 1 开始 */
    @Min(value = 1, message = "pageNum 必须大于等于 1")  // jakarta.validation：数值不能小于 1
    private Integer pageNum = 1;

    /** 每页条数，默认 10，最大 100 */
    @Min(value = 1, message = "pageSize 必须大于等于 1")  // jakarta.validation：数值不能小于 1
    @Max(value = 100, message = "pageSize 不能超过 100")  // jakarta.validation：数值不能大于 100
    private Integer pageSize = 10;
}
