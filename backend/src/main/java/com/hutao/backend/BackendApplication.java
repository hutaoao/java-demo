package com.hutao.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/**
 * 应用启动入口，整个 Spring Boot 程序的起点。
 *
 * <p>类比前端：这个类相当于 main.ts / index.js（应用入口文件），
 * 但它不只"启动"，还自带一套约定式的自动装配能力。
 *
 * <p>{@link SpringBootApplication} 是组合注解，目前只需理解两个核心作用：
 * <ol>
 *   <li>标记"这是一个 Spring Boot 应用"，启动时触发自动配置：框架看 classpath
 *       里有哪些依赖，就自动创建并装配好对应的 Bean（类比 Vite/CRA 的约定：
 *       src/main.js 自动作为入口，不必手写一堆配置）；</li>
 *   <li>以当前包 {@code com.hutao.backend} 为根，扫描并注册子包下的组件
 *       （@RestController / @Service 等），所以代码都要放在这个包及其子包下。</li>
 * </ol>
 *
 * <p>{@link SpringApplication#run} 负责真正启动内嵌 Web 服务器（默认 Tomcat，端口由 server.port 决定，默认 9091），
 * 并把扫描到的 Bean 组装成完整应用。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@SpringBootApplication  // Spring Boot：组合注解 = @Configuration + @EnableAutoConfiguration + @ComponentScan
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
