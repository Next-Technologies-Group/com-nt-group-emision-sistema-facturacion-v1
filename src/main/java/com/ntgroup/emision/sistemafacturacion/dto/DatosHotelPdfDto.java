package com.ntgroup.emision.sistemafacturacion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con los datos del hotel/sucursal necesarios para generar el PDF de factura.
 * Equivale a la información que en el sistema origen se obtenía de IdentificadorSucursal.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatosHotelPdfDto {

    /** Nombre del archivo de logo almacenado en el servicio de imágenes. */
    private String nombreLogo;

    /** Nombre del hotel o sucursal que aparece en el encabezado del PDF. */
    private String nombre;

    /** Calle de la dirección del hotel. */
    private String calle;

    /** Número interior del domicilio del hotel. */
    private String numeroInterior;

    /** Número exterior del domicilio del hotel. */
    private String numeroExterior;

    /** Colonia del domicilio del hotel. */
    private String colonia;

    /** Ciudad o delegación del domicilio del hotel. */
    private String ciudadDelegacion;

    /** Estado del domicilio del hotel. */
    private String estado;

    /** País del domicilio del hotel. */
    private String pais;

    /** Teléfono de contacto del hotel. */
    private String telefono;

    /** Correo electrónico de contacto del hotel. */
    private String email;
}
