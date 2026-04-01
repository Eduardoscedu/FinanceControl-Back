package com.FinControll.financecontrol.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Finance Control API")
                        .version("1.0.0")
                        .description("API REST para controle financeiro pessoal com gerenciamento de usuários, categorias, transações, resumos mensais, alertas de gasto e sugestões automáticas de economia.")
                        .contact(new Contact()
                                .name("Sargento")
                                .email("seu-email@exemplo.com")));
    }
}