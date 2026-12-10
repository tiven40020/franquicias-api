package com.franquicias.infrastructure.config;

import com.franquicias.application.service.FranquiciaService;
import com.franquicias.domain.port.out.FranquiciaRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public FranquiciaService franquiciaService(FranquiciaRepositoryPort repositorio) {
        return new FranquiciaService(repositorio);
    }
}