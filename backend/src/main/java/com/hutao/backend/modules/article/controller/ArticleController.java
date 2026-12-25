package com.hutao.backend.modules.article.controller;

import com.hutao.backend.common.annotation.OperationLog;
import com.hutao.backend.common.model.PageVO;
import com.hutao.backend.common.model.Result;
import com.hutao.backend.modules.article.dto.ArticleDTO;
import com.hutao.backend.modules.article.dto.ArticleQueryDTO;
import com.hutao.backend.modules.article.service.ArticleService;
import com.hutao.backend.modules.article.vo.ArticleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文章接口层。
 *
 * <p>Controller 只做三件事：接参数、调 Service、包 Result；不写业务逻辑、不碰 SQL。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestController  // Spring Web：REST 控制器，返回值直接作为响应体
@RequestMapping("/api/articles")  // Spring Web：统一路径前缀
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
@Tag(name = "文章管理", description = "文章的增删改查与发布")  // swagger：接口分组与说明
public class ArticleController {

    private final ArticleService articleService;

    /**
     * 新增文章。
     *
     * @param dto 文章入参
     * @return 新文章 id
     */
    @Operation(summary = "新增文章")  // swagger：接口摘要
    @OperationLog(module = "article", action = "create")  // 本项目自定义：由 OperationLogAspect 记录审计日志
    @PostMapping  // Spring Web：响应 HTTP POST /api/articles
    public Result<Long> create(@Valid @RequestBody ArticleDTO dto) {  // @Valid：触发校验；@RequestBody：把 JSON 转成 DTO
        return Result.ok(articleService.create(dto));
    }

    /**
     * 修改文章。
     *
     * @param id  文章 id
     * @param dto 文章入参
     * @return 空响应
     */
    @Operation(summary = "修改文章")  // swagger：接口摘要
    @OperationLog(module = "article", action = "update")  // 本项目自定义：由 OperationLogAspect 记录审计日志
    @PutMapping("/{id}")  // Spring Web：响应 HTTP PUT /api/articles/{id}
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleDTO dto) {  // @PathVariable：取 URL 路径变量
        articleService.update(id, dto);
        return Result.ok();
    }

    /**
     * 发布文章。
     *
     * <p>注意：发布日志由 Service 内的事务写入，不走 AOP——它必须和状态更新同事务。
     *
     * @param id 文章 id
     * @return 空响应
     */
    @Operation(summary = "发布文章")  // swagger：接口摘要
    @PostMapping("/{id}/publish")  // Spring Web：响应 HTTP POST /api/articles/{id}/publish
    public Result<Void> publish(@PathVariable Long id) {
        articleService.publish(id);
        return Result.ok();
    }

    /**
     * 删除文章。
     *
     * @param id 文章 id
     * @return 空响应
     */
    @Operation(summary = "删除文章")  // swagger：接口摘要
    @OperationLog(module = "article", action = "delete")  // 本项目自定义：由 OperationLogAspect 记录审计日志
    @DeleteMapping("/{id}")  // Spring Web：响应 HTTP DELETE /api/articles/{id}
    public Result<Void> delete(@PathVariable Long id) {
        articleService.delete(id);
        return Result.ok();
    }

    /**
     * 按 id 查询。
     *
     * @param id 文章 id
     * @return 文章出参
     */
    @Operation(summary = "查询文章详情")  // swagger：接口摘要
    @GetMapping("/{id}")  // Spring Web：响应 HTTP GET /api/articles/{id}
    public Result<ArticleVO> get(@PathVariable Long id) {
        return Result.ok(articleService.getById(id));
    }

    /**
     * 分页查询文章。
     *
     * @param query 分页与筛选条件
     * @return 分页结果
     */
    @Operation(summary = "分页查询文章")  // swagger：接口摘要
    @GetMapping  // Spring Web：响应 HTTP GET /api/articles，并绑定查询参数
    public Result<PageVO<ArticleVO>> page(@Valid ArticleQueryDTO query) {  // @Valid：触发 PageQuery 的分页参数校验
        return Result.ok(articleService.page(query));
    }
}
