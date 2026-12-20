package pt.isec.pd.cotravel.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/** Cabeçalho do OpenAPI gerado: título, versão do contrato e o esquema Bearer (JWT). */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "CoTravel API", version = "3.0.1",
                description = "Contrato REST entre o GPS G34 e o PD G25"),
        servers = @Server(url = "http://localhost:8081"),
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
