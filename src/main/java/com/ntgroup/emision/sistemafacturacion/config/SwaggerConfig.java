/*
 * Copyright (C) 2024-2026 Next Technologies
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * This software incorporates iText 5.5.13.3 (Copyright (C) 1999-2022 iText Group NV),
 * licensed under the GNU Affero General Public License version 3 with Additional Terms
 * pursuant to Section 7. Source code available at:
 * https://github.com/Next-Technologies-Group/com-nt-group-emision-sistema-facturacion-v1
 */
package com.ntgroup.emision.sistemafacturacion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Collections;

@Configuration
@EnableSwagger2
public class SwaggerConfig {

    @Bean
    public Docket apiDocket(){
        return new Docket(DocumentationType.SWAGGER_2)
                .select().apis(RequestHandlerSelectors.basePackage("com.ntgroup.emision.sistemafacturacion.controller"))
                .paths(PathSelectors.any())
                .build().apiInfo(getApiInfo());
    }

    private ApiInfo getApiInfo(){
        return new ApiInfo(
                "Plataforma de Timbrado Next Technologies — CFDI SAT 4.0",
                "API REST para generación, sellado y timbrado de CFDIs (SAT México CFDI 4.0). " +
                "Desarrollada con iTextPDF 5.5.13.3 bajo licencia AGPL-3.0. " +
                "Código fuente disponible en: https://github.com/Next-Technologies-Group/com-nt-group-emision-sistema-facturacion-v1",
                "1.5.44",
                "https://github.com/Next-Technologies-Group/com-nt-group-emision-sistema-facturacion-v1",
                new Contact(
                        "Next Technologies",
                        "https://github.com/Next-Technologies-Group/com-nt-group-emision-sistema-facturacion-v1",
                        ""),
                "GNU Affero General Public License v3 (AGPL-3.0)",
                "https://www.gnu.org/licenses/agpl-3.0.html",
                Collections.emptyList());
    }
}
