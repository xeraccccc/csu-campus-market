package com.campusloop.config;

import com.mysql.cj.jdbc.MysqlDataSource;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
@ComponentScan("com.campusloop.controller")
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/market/**")
                .addResourceLocations("/market/");
    }

    @Bean
    public DataSource dataSource() {
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(System.getenv().getOrDefault(
                "CAMPUS_LOOP_DB_URL", "jdbc:mysql://127.0.0.1:3307/university_project"));
        dataSource.setUser(System.getenv("CAMPUS_LOOP_DB_USER"));
        dataSource.setPassword(System.getenv("CAMPUS_LOOP_DB_PASSWORD"));
        return dataSource;
    }
}
