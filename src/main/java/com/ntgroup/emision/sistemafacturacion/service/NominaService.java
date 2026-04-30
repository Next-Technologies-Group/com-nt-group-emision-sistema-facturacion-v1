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
import java.util.Date;

import javax.xml.datatype.XMLGregorianCalendar;

import com.ntgroup.emision.sistemafacturacion.dto.Nomina;
import com.nexttech.dto.facto.util.dto.CFDI;

public interface NominaService {
    public Nomina getComplementoNomina(CFDI.Nomina nominaDto, String claveProducto);
    public  XMLGregorianCalendar getXmlGregorianDateFecha(Date fechaIn);
    public Nomina.Receptor getReceptor(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto);
    public void getPercepciones(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina);
    public void getDeducciones(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina);
    public void getIncapacidad(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina);
    public void getTipoPago(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina);
}
