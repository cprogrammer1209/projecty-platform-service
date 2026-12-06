package com.projecty.platform.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import com.projecty.platform.common.security.annotation.PublicApi;
import com.projecty.platform.common.security.annotation.RequirePermission;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The API docs show only the endpoints an API key may call ({@link PublicApi}), at {@code /api/docs/public}, each with
 * the permission it needs (extension {@code x-permission}). Swagger UI at /swagger-ui.html shows the same list.
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "ProjectY Platform API", version = "v1"),
		security = @SecurityRequirement(name = "bearer"))
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "API key")
public class OpenApiConfig {

	@Bean
	public GroupedOpenApi publicApi() {
		return GroupedOpenApi.builder()
			.group("public")
			.pathsToMatch("/api/**")
			.addOpenApiMethodFilter((method) -> method.isAnnotationPresent(PublicApi.class))
			.addOperationCustomizer(permissionExtension())
			.build();
	}

	private OperationCustomizer permissionExtension() {
		return (operation, handlerMethod) -> {
			RequirePermission required = handlerMethod.getMethodAnnotation(RequirePermission.class);
			if (required != null) {
				operation.addExtension("x-permission", required.value());
			}
			return operation;
		};
	}

}
