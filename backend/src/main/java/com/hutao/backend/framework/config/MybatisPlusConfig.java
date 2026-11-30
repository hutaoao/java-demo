package com.hutao.backend.framework.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置。
 *
 * <p>{@code @MapperScan} 只扫描各业务模块的 mapper 子包，不能写成 {@code com.hutao.backend.modules}
 * 这种大包：那会把 Service 接口也当成 Mapper 注册，启动后调用业务方法会报
 * {@code Invalid bound statement (not found)}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Configuration  // Spring：声明这是一个配置类，启动时加载
@MapperScan("com.hutao.backend.modules.**.mapper")  // MyBatis：只扫 mapper 子包，避免误扫 Service 接口
public class MybatisPlusConfig {

    /**
     * MyBatis-Plus 核心拦截器，负责分页与乐观锁。
     *
     * @return 拦截器
     */
    @Bean  // Spring：把方法返回值注册为 Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件：让 selectPage 自动拼 LIMIT，并查询总数
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        // 乐观锁插件：让实体上的 @Version 生效
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }
}
