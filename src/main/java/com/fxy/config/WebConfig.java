package com.fxy.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 方案A：存项目根目录 /upload/avatar/
        // Windows 示例：file:D:/xxx/your-project/upload/avatar/
        // 我这里用相对路径：项目运行目录下的 upload/avatar/
        String basePath = System.getProperty("user.dir") + "/upload/avatar/";

        registry.addResourceHandler("/upload/avatar/**")
                .addResourceLocations("file:" + basePath);
    }
}
