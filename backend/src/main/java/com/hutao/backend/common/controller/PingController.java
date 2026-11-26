package com.hutao.backend.common.controller;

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
 * <p>注意：本步故意只返回纯字符串，不包统一的 {@code Result} 结构；
 * 统一返回会在第 2 步引入，避免一步塞太多概念。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@RestController  // = @Controller + @ResponseBody：返回值直接作为 HTTP 响应体，不渲染页面
public class PingController {

    /**
     * 响应 GET /api/ping 请求。
     *
     * @return 固定字符串 {@code pong}，表示服务存活
     */
    @GetMapping("/api/ping")  // 用 GetMapping 对应 HTTP GET 语义；PostMapping 对应 POST
    public String ping() {
        return "pong";
    }
}
