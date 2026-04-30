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

package com.ntgroup.emision.sistemafacturacion.utils;

import com.ntgroup.emision.sistemafacturacion.dto.CTipoDeComprobante;
import com.nexttech.dto.facto.util.enums.EnumTipoCfdi;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Utils {

    private static final int DECIMALES_SAT = 6;

    /**
     * Metodo para obtener el tipo de comprobante fiscal SAT apartir del enum utilizado en Facto Hospitality
     * @param tipoCfdi
     * @return
     */
    public static CTipoDeComprobante getTipoComprobante(EnumTipoCfdi tipoCfdi) throws BusinessException {

        switch (tipoCfdi){

            case FACTURA:
            case DONATIVO:
            case FACTURA_GLOBAL:
            case ANTICIPO:
                return CTipoDeComprobante.I;

            case NOTA_CREDITO:
                return CTipoDeComprobante.E;
            case NOMINA:
                return CTipoDeComprobante.N;
            case PAGO:
                return CTipoDeComprobante.P;
            case TRASLADO:
                return CTipoDeComprobante.T;

            default:
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | El Tipo de CFDI "+tipoCfdi+" no es valido para el proceso de generación del comprobante fiscal");

        }
    }


    public static BigDecimal validateScaleTasaImpuestoFederal(BigDecimal tasa) {
        if(tasa != null) {
            if (tasa.scale() != DECIMALES_SAT) {

                tasa = tasa.setScale(DECIMALES_SAT, RoundingMode.DOWN);
            }
        }
        return tasa;
    }

    public static  String getXMLSPrefixByType(String prefixName){

        return Constantes.XMLNS_PREFIX.concat(prefixName);
    }
}
