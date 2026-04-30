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

import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Interceptor que agrega el header HTTP {@code X-Source-Code} a todas las respuestas.
 *
 * <p>Requerido por la Sección 13 de la GNU Affero General Public License v3:
 * "si tu versión interactúa con usuarios remotamente a través de una red, debe
 * proporcionar una forma para que los usuarios obtengan el código fuente."
 *
 * <p>El header apunta al repositorio público donde está disponible el código
 * fuente completo de esta aplicación, cumpliendo con el requisito de oferta
 * de código fuente de la AGPL-3.0.
 */
public class SourceCodeHeaderInterceptor implements HandlerInterceptor {

    private static final String HEADER_NAME = "X-Source-Code";
    private static final String SOURCE_URL =
            "https://github.com/Next-Technologies-Group/com-nt-group-emision-sistema-facturacion-v1";

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler) {
        response.setHeader(HEADER_NAME, SOURCE_URL);
        return true;
    }
}
