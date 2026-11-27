package com.hutao.backend.framework.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置。
 *
 * <p>{@code @MapperScan} 只扫描各业务模块的 mapper 子包，不能写成 {@code com.hutao.backend.modules}
 * 这种大包：那会把 Service 接口也当成 Mapper 注册，启动后调用业务方法会报
 * {@code Invalid bound statement (not found)}。
 *
 * <p>分页插件会在第 4 步加入这里。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Configuration  // Spring：声明这是一个配置类，启动时加载
@MapperScan("com.hutao.backend.modules.**.mapper")  // MyBatis：只扫 mapper 子包，避免误扫 Service 接口
public class MybatisPlusConfig {
}
