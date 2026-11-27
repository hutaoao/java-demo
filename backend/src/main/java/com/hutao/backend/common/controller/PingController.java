package com.hutao.backend.common.controller;

import com.hutao.backend.common.model.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 探针接口，用来验证"应用真的起来了"。
 *
 * <p>为什么存在：刚搭好的工程需要先有一个能访问、能验证的接口，
 * 否则"编译成功"不等于"Web 服务正常"。这是最小可运行闭环。
 *
 * <p>放在 {@code common/controller}：它不属于任何业务模块，是全项目共用的探活能力。
 *
 * <p>类比前端：相当于 Express/Koa 里一个最简单的路由，或者前端的 {@code /health} 接口。
 *
 * <p>从第 2 步起，它也返回统一响应结构 {@link Result}，data 为 {@code pong}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestController  // Spring Web：= @Controller + @ResponseBody，返回值直接作为 HTTP 响应体，不渲染页面
public class PingController {

    /**
     * 响应 GET /api/ping 请求。
     *
     * @return 统一响应体，data 为 {@code pong}
     */
    @GetMapping("/api/ping")  // Spring Web：把 HTTP GET /api/ping 请求映射到这个方法
    public Result<String> ping() {
        return Result.ok("pong");
    }
}
