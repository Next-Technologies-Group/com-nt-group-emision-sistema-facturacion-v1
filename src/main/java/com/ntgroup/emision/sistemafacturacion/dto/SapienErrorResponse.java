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

package com.ntgroup.emision.sistemafacturacion.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representación del cuerpo de error devuelto por el PAC SAPIEN cuando el timbrado falla.
 * <p>
 * Ejemplo de uso: error 307 — el comprobante ya contiene un timbre previo. En ese caso,
 * {@code messageDetail} contiene el XML completo ya timbrado (con {@code tfd:TimbreFiscalDigital}).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SapienErrorResponse {

    private String message;
    private String messageDetail;
    private String status;

    public SapienErrorResponse() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessageDetail() {
        return messageDetail;
    }

    public void setMessageDetail(String messageDetail) {
        this.messageDetail = messageDetail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
