package com.workalert.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
  private final AuthInterceptor authInterceptor;
  private final AdminInterceptor adminInterceptor;

  @Value("${app.upload.base-path}")
  private String uploadBasePath;

  @Autowired
  public WebConfig(AuthInterceptor authInterceptor, AdminInterceptor adminInterceptor) {
    this.authInterceptor = authInterceptor;
    this.adminInterceptor = adminInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(authInterceptor)
      .addPathPatterns("/api/**")
      .excludePathPatterns("/api/v1/auth/wx-login", "/actuator/**");

    registry.addInterceptor(adminInterceptor)
      .addPathPatterns("/admin/**");
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    String normalized = uploadBasePath.replace("\\", "/");
    if (!normalized.endsWith("/")) {
      normalized = normalized + "/";
    }
    registry.addResourceHandler("/static/evidence/**")
      .addResourceLocations("file:" + normalized);
  }
}
