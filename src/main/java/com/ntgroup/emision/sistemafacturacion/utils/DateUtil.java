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

import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Clase donde tendremos los metodos necesarios para el manejo de fechas
 */
public class DateUtil {

    final private static ThreadLocal<DatatypeFactory> dataTypeFactory = new ThreadLocal<>(){
        @Override
        protected DatatypeFactory initialValue() {
            return DatatypeFactory.newDefaultInstance();
        }
    };

    private static final ThreadLocal<DateFormat> getDateFormatYYYYMMDDTHHMMSS = new ThreadLocal<DateFormat>() {
        @Override
        protected DateFormat initialValue() {
            return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
        }
    };

    public static XMLGregorianCalendar dateToXMLFormat(Date date){

        GregorianCalendar gregorianCalendar = new GregorianCalendar();
        gregorianCalendar.setTimeZone(TimeZone.getTimeZone("America/Mexico_City"));
        gregorianCalendar.setTime(date);
        XMLGregorianCalendar xmlDate = dataTypeFactory.get().newXMLGregorianCalendar(gregorianCalendar);
        xmlDate.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
        xmlDate.setMillisecond(DatatypeConstants.FIELD_UNDEFINED);
        return xmlDate;

    }

    public static XMLGregorianCalendar dateToxmlCalendar(Date date) {
        String FORMATER = "yyyy-MM-dd";
        DateFormat format = new SimpleDateFormat(FORMATER);
        XMLGregorianCalendar gDateFormatted1 = dataTypeFactory.get().newXMLGregorianCalendar(format.format(date));
        return gDateFormatted1;
    }

    public static String getStringFormatYYYYMMDDTHHMMSSFromDate(Date date) {
        return getDateFormatYYYYMMDDTHHMMSS.get().format(date);
    }
    
    private static final ThreadLocal<DateFormat> getDateFormatYYYYMMDD = new ThreadLocal<DateFormat>() {
        @Override
        protected DateFormat initialValue() {
            return new SimpleDateFormat("yyyy-MM-dd");
        }
    };
    
    public static String getStringFormatYYYYMMDDFromDate(Date date) {
        return getDateFormatYYYYMMDD.get().format(date);
    }

}
