package itch.tspw.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@PropertySource("classpath:file-upload.properties")
public class WebConfig implements WebMvcConfigurer {

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String rutaFinal = uploadPath.endsWith("/") ? uploadPath : uploadPath + "/";
        
        registry.addResourceHandler("/imagenes/**")
                .addResourceLocations("file:" + rutaFinal);
    }
}