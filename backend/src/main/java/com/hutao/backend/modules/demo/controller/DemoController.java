package com.hutao.backend.modules.demo.controller;

import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import com.hutao.backend.common.model.PageQuery;
import com.hutao.backend.common.model.Result;
import com.hutao.backend.modules.demo.dto.ValidationDemoDTO;
import com.hutao.backend.modules.demo.service.TransactionDemoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 教学演示接口，用来观察统一响应、全局异常和参数校验。
 *
 * <p>这组接口不承载真实业务，只用于验证"正常 / 校验失败 / 业务异常 / 系统异常"
 * 四种情况下响应体长什么样。后续可整体删除。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestController  // Spring Web：= @Controller + @ResponseBody，返回值直接作为 JSON 响应体
@RequestMapping("/api/demo")  // Spring Web：给本 Controller 下所有接口加统一路径前缀
@RequiredArgsConstructor  // Lombok：生成构造器，注入 final 依赖
public class DemoController {

    private final TransactionDemoService transactionDemoService;

    /**
     * 成功响应：返回统一结构，data 为一段文本。
     *
     * @return 成功响应
     */
    @GetMapping("/success")  // Spring Web：响应 HTTP GET /api/demo/success
    public Result<String> success() {
        return Result.ok("hello");
    }

    /**
     * 请求体参数校验：字段不合法时由全局异常处理器返回 1000。
     *
     * @param dto 待校验的请求体
     * @return 校验通过后的提示
     */
    @PostMapping("/validate")  // Spring Web：响应 HTTP POST /api/demo/validate
    public Result<String> validate(@Valid @RequestBody ValidationDemoDTO dto) {  // @Valid：jakarta.validation 触发校验；@RequestBody：Spring Web 把 JSON 反序列化成对象
        return Result.ok("校验通过：name=" + dto.getName() + ", age=" + dto.getAge());
    }

    /**
     * 查询参数校验：pageNum/pageSize 超出范围时返回 1000。
     *
     * @param query 分页参数
     * @return 回显分页参数
     */
    @GetMapping("/page")  // Spring Web：响应 HTTP GET /api/demo/page，并把查询参数绑定到 PageQuery
    public Result<String> page(@Valid PageQuery query) {
        return Result.ok("pageNum=" + query.getPageNum() + ", pageSize=" + query.getPageSize());
    }

    /**
     * 业务异常：模拟"可预期"的错误，返回 3000。
     *
     * @return 不会正常返回
     */
    @GetMapping("/business-error")  // Spring Web：响应 HTTP GET /api/demo/business-error
    public Result<Void> businessError() {
        throw new BusinessException(ErrorCode.BUSINESS_ERROR, "演示业务异常：用户名已存在");
    }

    /**
     * 系统异常：模拟未预期 bug，返回 5000。
     *
     * @return 不会正常返回
     */
    @GetMapping("/system-error")  // Spring Web：响应 HTTP GET /api/demo/system-error
    public Result<Void> systemError() {
        throw new IllegalStateException("演示系统异常：数据库连接失败");
    }

    /**
     * 事务回滚演示：更新文章 + 写日志后抛异常，两步都应回滚。
     *
     * @param id 文章 id
     * @return 不会正常返回
     */
    @PostMapping("/tx/rollback/{id}")  // Spring Web：响应 HTTP POST /api/demo/tx/rollback/{id}
    public Result<Void> txRollback(@PathVariable Long id) {  // @PathVariable：取 URL 路径变量
        transactionDemoService.publishAndFail(id);
        return Result.ok();
    }

    /**
     * 事务吞异常演示：异常被 catch 掉，事务不会回滚（错误示范）。
     *
     * @param id 文章 id
     * @return 成功响应，但两步写入都会提交
     */
    @PostMapping("/tx/swallow/{id}")  // Spring Web：响应 HTTP POST /api/demo/tx/swallow/{id}
    public Result<Void> txSwallow(@PathVariable Long id) {
        transactionDemoService.publishAndSwallow(id);
        return Result.ok();
    }
}
