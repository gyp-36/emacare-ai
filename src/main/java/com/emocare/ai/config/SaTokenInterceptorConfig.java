package com.emocare.ai.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 拦截器配置
 */
@Configuration
public class SaTokenInterceptorConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截器
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 校验登录状态
            StpUtil.checkLogin();
        }) {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
                // SSE / 异步分派：响应已提交或请求已被分派过，不重复校验 SaToken
                // （asyncDispatch 线程上的 ThreadLocal 上下文已丢失，校验必抛 SaTokenContextException）
                if (response.isCommitted() || request.getAttribute("org.apache.catalina.ASYNC_DISPATCHED") != null) {
                    return true;
                }
                return super.preHandle(request, response, handler);
            }
        }).addPathPatterns("/**")
          .excludePathPatterns(
              "/user/register",
              "/user/login",
              "/error"
          );
    }
}
