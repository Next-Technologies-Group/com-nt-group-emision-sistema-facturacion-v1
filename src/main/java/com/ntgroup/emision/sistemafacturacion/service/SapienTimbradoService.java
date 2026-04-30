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

package com.ntgroup.emision.sistemafacturacion.service;

import com.ntgroup.emision.sistemafacturacion.dto.SistemaFacturacionRequest;
import com.ntgroup.emision.sistemafacturacion.dto.SapienTimbradoResponse;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;

import java.lang.reflect.InvocationTargetException;

/**
 * Servicio de timbrado a través del PAC SAPIEN (SW.com.mx).
 * Orquesta el sellado del XML, el timbrado via API REST y la generación del PDF.
 *
 * <p>Modos de operación del sellado:</p>
 * <ul>
 *   <li><b>Modo certificado propio</b>: incluir en el request los campos
 *       {@code certificado.fileCer} (bytes del .cer codificados en Base64 JSON),
 *       {@code certificado.fileKey} (bytes del .key codificados en Base64 JSON),
 *       {@code certificado.password} y {@code certificado.numero}.
 *       El flag {@code certificadoPropio} puede omitirse; se activa automáticamente
 *       si los datos del certificado están presentes.</li>
 *   <li><b>Modo keyName</b>: incluir solo {@code keyNameCertificado} con el identificador
 *       del certificado en el API centralizado. Dejar {@code certificado} nulo o vacío.</li>
 * </ul>
 */
public interface SapienTimbradoService {

    /**
     * Timbra un CFDI usando el PAC SAPIEN y genera su PDF.
     *
     * @param request objeto con el CFDI DTO, certificado y datos de configuración.
     *                Soporta dos modos de sellado (ver Javadoc de la interfaz).
     * @return respuesta unificada con XML timbrado y PDF en Base64
     * @throws BusinessException si los datos del certificado son incoherentes (HTTP 400),
     *                           si el PAC devuelve un error (HTTP 400/502), o si
     *                           ocurre un error interno durante el sellado
     */
    SapienTimbradoResponse timbrar(SistemaFacturacionRequest request)
            throws BusinessException, InvocationTargetException, IllegalAccessException;
}
