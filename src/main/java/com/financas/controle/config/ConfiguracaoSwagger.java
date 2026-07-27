package com.financas.controle.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoSwagger {

    private static final String ESQUEMA_SEGURANCA = "bearerAuth";

    @Bean
    public OpenAPI documentacaoApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Controle Financeiro")
                        .description("Sistema de controle financeiro pessoal: receitas, despesas, "
                                + "categorias, metas e relatórios. Autenticação via JWT.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe Controle Financeiro")
                                .email("contato@financas.com"))
                        .license(new License().name("MIT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_SEGURANCA))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_SEGURANCA, new SecurityScheme()
                                .name(ESQUEMA_SEGURANCA)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Informe o token JWT obtido no login, sem o prefixo 'Bearer'.")));
    }
}
