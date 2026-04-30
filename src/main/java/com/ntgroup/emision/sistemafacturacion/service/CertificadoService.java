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

import com.ntgroup.emision.sistemafacturacion.dto.CertificadoDTO;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;

public interface CertificadoService {

    /**
     * Metodo para obtener el certificado del API centralizada
     * @param keyName, Identificador unico que tiene cada certificado
     * @return: CertificadoDTO con la información del certificado
     * @throws BusinessException
     */
    CertificadoDTO getCertificadoByKeyName(String keyName) throws BusinessException;

    /**
     * Metodo para generar la cade en base 64 que se necesita para incluir en un comprobante fiscal del SAT
     * @param certificado: certificado a convertir
     * @return: una cadena en base64 que será incluida en un comprobante fiscal del SAT
     */
    String createCertificadoToBase64(byte[] certificado) throws BusinessException;
}
