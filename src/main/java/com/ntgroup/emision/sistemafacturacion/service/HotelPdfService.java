package com.ntgroup.emision.sistemafacturacion.service;

import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import com.ntgroup.emision.sistemafacturacion.dto.DatosHotelPdfDto;

import java.io.ByteArrayOutputStream;

/**
 * Servicio para generar el PDF de factura en los formatos de hotelería.
 * Equivale al PdfFacturaServiceImpl del proyecto de generación de PDF de posadas,
 * adaptado para usar el CFDI DTO del contexto de hospitalidad (sin dependencias de BD).
 */
public interface HotelPdfService {

    /**
     * Genera el PDF del comprobante fiscal digital en el formato de plantilla indicado.
     *
     * @param cfdi    CFDI con los datos del comprobante ya timbrado
     * @param datos   Datos del hotel/sucursal para encabezado y logo
     * @param formato Código de formato de plantilla (e.g. "10", "50", "80", etc.)
     * @return stream con los bytes del PDF generado
     * @throws BusinessException si ocurre un error en la generación del PDF
     */
    ByteArrayOutputStream generarPdf(CFDI cfdi, DatosHotelPdfDto datos, String formato) throws BusinessException;
}
