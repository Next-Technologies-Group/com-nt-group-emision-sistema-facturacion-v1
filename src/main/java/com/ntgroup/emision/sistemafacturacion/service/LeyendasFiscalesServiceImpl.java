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
import com.ntgroup.emision.sistemafacturacion.dto.LeyendasFiscales;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

@Service
@Log4j2
public class LeyendasFiscalesServiceImpl implements LeyendasFiscalesService {

    private static final String COMPLEMENTO_LEYENDAS_FISCALES_VERSION = "1.0";

    @Override
    public LeyendasFiscales getComplemento(CFDI.Complementos.LeyendasFiscales leyendasFiscalesDto, String claveProducto) throws BusinessException {
        LeyendasFiscales leyendasFiscales = new LeyendasFiscales();
        if (leyendasFiscalesDto.getLeyenda() != null && !leyendasFiscalesDto.getLeyenda().isEmpty()) {

            leyendasFiscalesDto.getLeyenda().stream().filter(l -> l != null).forEach(l -> {
                LeyendasFiscales.Leyenda leyenda = new LeyendasFiscales.Leyenda();
                leyenda.setDisposicionFiscal(l.getDisposicionFiscal());
                leyenda.setNorma(l.getNorma());
                leyenda.setTextoLeyenda(l.getTextoLeyenda());
                leyendasFiscales.getLeyenda().add(leyenda);

            });
            leyendasFiscales.setVersion(COMPLEMENTO_LEYENDAS_FISCALES_VERSION);


        }
        return leyendasFiscales;
    }
}
