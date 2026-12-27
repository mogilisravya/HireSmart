package com.hiresmart.config;
import org.springframework.context.annotation.*;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
@Configuration public class OpenApiConfig {
 @Bean OpenAPI api(){return new OpenAPI().info(new Info().title("HireSmart API").version("1.0").description("Recruitment and resume matching"))
  .schemaRequirement("bearerAuth",new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
  .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));}
}
