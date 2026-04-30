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

import com.ntgroup.emision.sistemafacturacion.dto.Donatarias;
import com.ntgroup.emision.sistemafacturacion.utils.Constantes;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Optional;

@Service
public class DonatariasServicesImpl implements DonatariasServices{
    private static final String VERSION = "1.1";

    @Override
    public Donatarias getComplemento(CFDI.Complementos.Donatarias donatariasDTO, String claveProducto) throws BusinessException {

        Donatarias donatarias = new Donatarias();
        if (donatariasDTO != null) {

            donatarias.setVersion(VERSION);
            donatarias.setNoAutorizacion(Optional.ofNullable(donatariasDTO.getNoAutorizacion()).filter(l -> !l.trim().isEmpty() && l.trim().length() <= 50)
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El no. autorización en el complemento donatarias es requerido y menor a 50 caracteres")).trim());
            donatarias.setFechaAutorizacion(generarFechaFormatoComprobante(
                    Optional.ofNullable(donatariasDTO.getFechaAutorizacion()).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | La fecha de autorización en el complemento donatarias es requerida")) , claveProducto));

            donatarias.setLeyenda(Optional.ofNullable(donatariasDTO.getLeyenda()).filter(l -> !l.trim().isEmpty() && l.trim().length() <= 700)
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | La leyenda en el complemento donatarias es requerida y menor a 700 caracteres")).trim());

        }
        return donatarias;
    }

    /**
     * Metodo para generar una fecha con el formato que llevan los campos del
     * comprobante
     *
     * @param date, Date con la fecha que se quiere convertir
     * @return fecha en formato XMLGregorianCalendar
     * @throws BusinessException
     */
    private XMLGregorianCalendar generarFechaFormatoComprobante(Date date, String claveProducto) throws BusinessException {
        try {
            GregorianCalendar gregorianCalendar = new GregorianCalendar();
            gregorianCalendar.setTime(date);
            XMLGregorianCalendar fechaXml = DatatypeFactory.newInstance().newXMLGregorianCalendar(gregorianCalendar);
            fechaXml.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
            fechaXml.setMillisecond(DatatypeConstants.FIELD_UNDEFINED);
            return fechaXml;
        } catch (Exception ex) {
            System.out.println(ex);
            throw new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | Ocurrio un error al tratar de generar el formato de fecha de algun campo del comprobante");
        }
    }
}
