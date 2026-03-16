package com.example.messenger.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;

@OpenAPIDefinition(info = @Info(
        title = "Messenger API",
        description = "API простого мессенджера",
        version = "1.0.0",
        contact = @Contact(
                name = "Kirill Galko",
                email = "kirillg28031983@gmail.com"
        )
)
)
public class OpenApiConfig {
}
