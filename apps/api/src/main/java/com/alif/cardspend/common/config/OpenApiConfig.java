package com.alif.cardspend.common.config;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alif.cardspend.common.web.ApiError;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI cardSpendOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Card Spend API")
                .version("v1")
                .description("""
                        Card spend at merchants: save merchants found on the map, record card transactions \
                        against them, reverse a transaction, and convert overseas spend to MYR at the rate of \
                        the transaction date.

                        Every response carries an `X-Correlation-Id` header. Send your own to trace a request \
                        through the logs. Errors always use the `ApiError` shape."""));
    }

    // Controllers only list the error status codes; this gives every 4xx and 5xx the ApiError body.
    @Bean
    OpenApiCustomizer errorResponsesUseApiError() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            ModelConverters.getInstance().readAll(ApiError.class).forEach(openApi.getComponents()::addSchemas);
            Schema<?> apiError = new Schema<>().$ref("#/components/schemas/ApiError");

            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation ->
                    operation.getResponses().forEach((code, response) -> {
                        if (code.startsWith("4") || code.startsWith("5")) {
                            response.setContent(new Content()
                                    .addMediaType("application/json", new MediaType().schema(apiError)));
                        }
                    })));
        };
    }
}
