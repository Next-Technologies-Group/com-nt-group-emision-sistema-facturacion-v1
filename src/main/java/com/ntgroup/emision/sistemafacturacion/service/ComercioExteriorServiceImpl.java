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

import com.ntgroup.emision.sistemafacturacion.dto.ComercioExterior;
import com.ntgroup.emision.sistemafacturacion.dto.ComercioExterior.Destinatario;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
@Slf4j

public class ComercioExteriorServiceImpl implements  ComercioExteriorService {

    private static final String COMERCIO_EXTERIOR_VERSION = "2.0";
    private static final String EMPTY_VALUE = "";

    @Override
    public ComercioExterior getComplemento(CFDI.Complementos.ComercioExterior comercioExteriorDto,String claveProducto) throws BusinessException {

        ComercioExterior comercioExterior = new ComercioExterior();
        comercioExterior.setVersion(COMERCIO_EXTERIOR_VERSION);
        comercioExterior.setMotivoTraslado(!Optional.ofNullable(comercioExteriorDto.getMotivoTraslado())
                .orElse(EMPTY_VALUE).isEmpty() ? comercioExteriorDto.getMotivoTraslado() : null);

        if (!Optional.ofNullable(comercioExteriorDto.getClaveDePedimento())
                .orElse(EMPTY_VALUE).isEmpty()) {
            comercioExterior.setClaveDePedimento(Optional.ofNullable(comercioExteriorDto.getClaveDePedimento())
                    .filter(c -> !c.trim().isEmpty()).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo clave de pedimento en el complemento de comercio "
                            + "exterior no esta dentro del catálogo Clave de Pedimento del SAT")));
        }

        if (comercioExteriorDto.getCertificadoOrigen() == null) {
            throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo certificado origen en el complemento de comercio "
                    + "exterior es requerido");
        }
        else {
            comercioExterior.setCertificadoOrigen(comercioExteriorDto.getCertificadoOrigen());
        }

        if (!Optional.ofNullable(comercioExteriorDto.getNumCertificadoOrigen())
                .orElse(EMPTY_VALUE).isEmpty()) {

            comercioExterior.setNumCertificadoOrigen(Optional.ofNullable(comercioExteriorDto.getNumCertificadoOrigen())
                    .filter(c -> c.length() >= 6 && c.length() <= 40).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo num. certificado de origen del complemento de comercio exterior "
                            + "debe ser mayor o igual a 6 y menor o igual a 40 caracteres ")));
        }

        if (!Optional.ofNullable(comercioExteriorDto.getNumExportadorConfiable())
                .orElse(EMPTY_VALUE).isEmpty()) {

            comercioExterior.setNumeroExportadorConfiable(Optional.ofNullable(comercioExteriorDto.getNumExportadorConfiable())
                    .filter(c -> c.length() >= 1 && c.length() <= 50).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo num. exportador confiable del complemento de comercio exterior "
                            + "debe ser mayor o igual a 1 y menor o igual a 50 caracteres ")));
        }

        if (!Optional.ofNullable(comercioExteriorDto.getIncoterm())
                .orElse(EMPTY_VALUE).isEmpty()) {
            comercioExterior.setIncoterm(Optional.ofNullable(comercioExteriorDto.getIncoterm())
                    .filter(c -> !c.trim().isEmpty()).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo incoterm en el complemento de comercio "
                            + "exterior no esta dentro del catálogo INCOTERM del SAT")));
        }

        if (!Optional.ofNullable(comercioExteriorDto.getObservaciones())
                .orElse(EMPTY_VALUE).isEmpty()) {

            comercioExterior.setObservaciones(Optional.ofNullable(comercioExteriorDto.getObservaciones())
                    .filter(c -> c.length() >= 1 && c.length() <= 300).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " |El campo observaciones del complemento de comercio exterior "
                            + "debe ser mayor o igual a 1 y menor o igual a 300 caracteres ")));
        }

        if (comercioExteriorDto.getTipoCambioUSD() == null) {
            throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo tipo cambio USD en el complemento de comercio "
                    + "exterior es requerido");
        }
        else {
            if (comercioExteriorDto.getTipoCambioUSD().compareTo(BigDecimal.ZERO) < 0){
                throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo tipo cambio USD en el complemento de comercio "
                        + "debe ser mayor que 0");
            }
            else {
                comercioExterior.setTipoCambioUSD(comercioExteriorDto.getTipoCambioUSD());
            }
        }

        if (comercioExteriorDto.getTotalUSD() == null) {
            throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo total USD en el complemento de comercio "
                    + "es requerido");
        }
        else {
            if (comercioExteriorDto.getTotalUSD().compareTo(BigDecimal.ZERO) < 0)
            {
                throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo total USD en el complemento de comercio "
                        + "debe ser mayor que 0");
            }
            else {
                comercioExterior.setTotalUSD(comercioExteriorDto.getTotalUSD().setScale(2, RoundingMode.DOWN));
            }
        }

        if (comercioExteriorDto.getEmisor() != null) {

            comercioExterior.setEmisor(new ComercioExterior.Emisor());

            if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getCurp())
                    .orElse(EMPTY_VALUE).isEmpty()) {
                comercioExterior.getEmisor().setCurp(Optional.of(comercioExteriorDto.getEmisor().getCurp())
                        .filter(c -> !c.trim().isEmpty()).orElseThrow(() ->new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo CURP del emisor en el complemento de comercio exterior no cumple con el patron establecido")));
            }

            if (comercioExteriorDto.getEmisor().getDomicilio() != null) {

                comercioExterior.getEmisor().setDomicilio(new ComercioExterior.Emisor.Domicilio());

                comercioExterior.getEmisor().getDomicilio().setCalle(Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getCalle())
                        .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 100)
                        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo calle del domicilio del emisor en el complemento de comercio exterior es requerido y mayor o igual a 1 y menor o igual a 100 caracteres ")));

                if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getNumeroExterior())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getEmisor().getDomicilio().setNumeroExterior(Optional.of(comercioExteriorDto.getEmisor().getDomicilio().getNumeroExterior().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 55).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo numero exterior del domicilio del emisor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 55 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getNumeroInterior())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getEmisor().getDomicilio().setNumeroInterior(Optional.of(comercioExteriorDto.getEmisor().getDomicilio().getNumeroInterior().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 55).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo numero interior del domicilio del emisor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 55 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getColonia())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getEmisor().getDomicilio().setColonia(comercioExteriorDto.getEmisor().getDomicilio().getColonia().trim());
                }

                if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getLocalidad())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getEmisor().getDomicilio().setLocalidad(comercioExteriorDto.getEmisor().getDomicilio().getLocalidad().trim());
                }

                if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getReferencia())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getEmisor().getDomicilio().setReferencia(Optional.of(comercioExteriorDto.getEmisor().getDomicilio().getReferencia().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 250).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo referencia del domicilio del emisor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 250 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getMunicipio())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getEmisor().getDomicilio().setMunicipio(comercioExteriorDto.getEmisor().getDomicilio().getMunicipio().trim());
                }

                comercioExterior.getEmisor().getDomicilio().setEstado(Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getEstado())
                        .orElseThrow(()-> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo estado del domicilio del emisor en el complemento de comercio "
                                + "exterior es requerido y su valor deberá ser del catálogo Estado del SAT")));


                comercioExterior.getEmisor().getDomicilio().setPais(Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getPais())
                        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo país del domicilio del emisor en el complemento de comercio "
                                + "exterior es requerido y su valor deberá ser del catálogo País del SAT")));

                comercioExterior.getEmisor().getDomicilio().setCodigoPostal(Optional.ofNullable(comercioExteriorDto.getEmisor().getDomicilio().getCodigoPostal())
                        .filter(c -> !c.trim().isEmpty()).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo código postal del domicilio del emisor en el complemento de comercio "
                                + "exterior es requerido y su valor deberá ser del catálogo Código Postal del SAT")));

            }
        }

        if (comercioExteriorDto.getPropietario() != null && !comercioExteriorDto.getPropietario().isEmpty()) {

            ComercioExterior.Propietario propietario = null;

             for (CFDI.Complementos.ComercioExterior.Propietario p : comercioExteriorDto.getPropietario()) {

                 propietario = new ComercioExterior.Propietario();
                 propietario.setNumRegIdTrib(Optional.ofNullable(p.getNumRegIdTrib()).filter(x ->  x.trim().length() >= 6 && x.trim().length() <= 40)
                        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo num. regimen tributario del propietario en el complemento de comercio exterior es requerido y mayor o igual a 6 y menos o igual a 40 caracteres")));

                 propietario.setResidenciaFiscal(Optional.ofNullable(p.getResidenciaFiscal())
                         .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo residencia fiscal del domicilio del propietario en el complemento de comercio exterior es requerido y acorde al catálogo País del SAT")));

                 comercioExterior.getPropietario().add(propietario);
             }

        }

        if (comercioExteriorDto.getReceptor() != null) {

            comercioExterior.setReceptor(new ComercioExterior.Receptor());

            if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getNumRedIdTrib())
                    .orElse(EMPTY_VALUE).isEmpty()) {

                comercioExterior.getReceptor().setNumRegIdTrib(Optional.of(comercioExteriorDto.getReceptor().getNumRedIdTrib().trim())
                        .filter(c -> c.length() >= 6 && c.length() <= 40).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo num. regimen tributario del receptor en el complemento de comercio "
                                + "exterior debe ser mayor o igual a 6 y menor o igual a 40 caracteres")));
            }

            if (comercioExteriorDto.getReceptor().getDomicilio() != null) {

                comercioExterior.getReceptor().setDomicilio(new ComercioExterior.Receptor.Domicilio());

                comercioExterior.getReceptor().getDomicilio().setCalle(Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getCalle())
                        .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 100)
                        .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo calle del domicilio del receptor en el complemento de comercio exterior es requerido y mayor o igual a 1 y menor o igual a 100 caracteres ")));

                if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getNumeroExterior())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getReceptor().getDomicilio().setNumeroExterior(Optional.of(comercioExteriorDto.getReceptor().getDomicilio().getNumeroExterior().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 55).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo numero exterior del domicilio del receptor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 55 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getNumeroInterior())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getReceptor().getDomicilio().setNumeroInterior(Optional.of(comercioExteriorDto.getReceptor().getDomicilio().getNumeroInterior().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 55).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo numero interior del domicilio del receptor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 55 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getColonia())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    //Este será texto libre y catalogo al mismo tiempo dependiendo de la clave de pais
                    comercioExterior.getReceptor().getDomicilio().setColonia(Optional.of(comercioExteriorDto.getReceptor().getDomicilio().getColonia().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 120).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo colonia del domicilio del receptor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 120 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getLocalidad())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    //Este será texto libre y catalogo al mismo tiempo dependiendo de la clave de pais
                    comercioExterior.getReceptor().getDomicilio().setLocalidad(Optional.of(comercioExteriorDto.getReceptor().getDomicilio().getLocalidad().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 120).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo localidad del domicilio del receptor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 120 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getReferencia())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    comercioExterior.getReceptor().getDomicilio().setReferencia(Optional.of(comercioExteriorDto.getReceptor().getDomicilio().getReferencia().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 250).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo referencia del domicilio del receptor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 250 caracteres ")));
                }

                if (!Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getMunicipio())
                        .orElse(EMPTY_VALUE).isEmpty()) {
                    comercioExterior.getReceptor().getDomicilio().setMunicipio(Optional.of(comercioExteriorDto.getReceptor().getDomicilio().getMunicipio().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 120).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo municipio del domicilio del receptor en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 120 caracteres ")));
                }

                comercioExterior.getReceptor().getDomicilio().setEstado(Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getEstado())
                        .filter(c -> c.length() >= 1 && c.length() <= 30).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo estado del domicilio del receptor en el complemento de comercio "
                                + "exterior debe ser mayor o igual a 1 y menor o igual a 30 caracteres ")));


                comercioExterior.getReceptor().getDomicilio().setPais(Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getPais())
                        .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo país del domicilio del receptor en el complemento de comercio "
                                + "exterior es requerido y su valor deberá ser del catálogo País del SAT")));

                comercioExterior.getReceptor().getDomicilio().setCodigoPostal(Optional.ofNullable(comercioExteriorDto.getReceptor().getDomicilio().getCodigoPostal())
                        .filter(c -> c.length() >= 1 && c.length() <= 12).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo código postal del domicilio del receptor en el complemento de comercio "
                                + "exterior debe ser mayor o igual a 1 y menor o igual a 12 caracteres ")));
            }

        }

        if (comercioExteriorDto.getDestinatario() != null && !comercioExteriorDto.getDestinatario().isEmpty()) {

            Destinatario destinatario = null;
            for (CFDI.Complementos.ComercioExterior.Destinatario destinatarioDto : comercioExteriorDto.getDestinatario()) {

                destinatario = new Destinatario();

                if (!Optional.ofNullable(destinatarioDto.getNumRedIdTrib())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    destinatario.setNumRegIdTrib(Optional.ofNullable(destinatarioDto.getNumRedIdTrib())
                            .filter(c -> c.length() >= 6 && c.length() <= 40).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo num. regimen tributario de un destinatario en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 6 y menor o igual a 40 caracteres")));
                }

                if (!Optional.ofNullable(destinatarioDto.getNombre())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    destinatario.setNombre(Optional.of(destinatarioDto.getNombre().trim())
                            .filter(c -> c.length() >= 1 && c.length() <= 300).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo nombre de un destinatario en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 300 caracteres")));
                }

                if (destinatarioDto.getDomicilio() == null || destinatarioDto.getDomicilio().isEmpty()) {

                    throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | Es requerido un domicilio de un destinatario en el complemento de comercio "
                            + "exterior debe ser mayor o igual a 1 y menor o igual a 300 caracteres");

                }

                ComercioExterior.Destinatario.Domicilio domicilio = null;
                for (CFDI.Complementos.ComercioExterior.Domicilio domicilioDto : destinatarioDto.getDomicilio()) {

                    domicilio = new ComercioExterior.Destinatario.Domicilio();

                    domicilio.setCalle(Optional.ofNullable(domicilioDto.getCalle())
                            .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 100)
                            .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo calle en un domicilio de un destinatario en el complemento de comercio exterior es requerido y mayor o igual a 1 y menor o igual a 100 caracteres ")));

                    if (!Optional.ofNullable(domicilioDto.getNumeroExterior())
                            .orElse(EMPTY_VALUE).isEmpty()) {

                        domicilio.setNumeroExterior(Optional.of(domicilioDto.getNumeroExterior().trim())
                                .filter(c -> c.length() >= 1 && c.length() <= 55).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo número exterior en un domicilio de un destinatario en el complemento de comercio "
                                        + "exterior debe ser mayor o igual a 1 y menor o igual a 55 caracteres ")));
                    }

                    if (!Optional.ofNullable(domicilioDto.getNumeroInterior())
                            .orElse(EMPTY_VALUE).isEmpty()) {

                        domicilio.setNumeroInterior(Optional.of(domicilioDto.getNumeroInterior().trim())
                                .filter(c -> c.length() >= 1 && c.length() <= 55).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo número interior en un domicilio de un destinatario en el complemento de comercio "
                                        + "exterior debe ser mayor o igual a 1 y menor o igual a 55 caracteres ")));
                    }

                    if (!Optional.ofNullable(domicilioDto.getColonia())
                            .orElse(EMPTY_VALUE).isEmpty()) {
                        domicilio.setColonia(Optional.of(domicilioDto.getColonia().trim())
                                .filter(c -> c.length() >= 1 && c.length() <= 120).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo colonia en un domicilio de un destinatario en el complemento de comercio "
                                        + "exterior debe ser mayor o igual a 1 y menor o igual a 120 caracteres ")));
                    }

                    if (!Optional.ofNullable(domicilioDto.getLocalidad())
                            .orElse(EMPTY_VALUE).isEmpty()) {
                        domicilio.setLocalidad(Optional.of(domicilioDto.getLocalidad().trim())
                                .filter(c -> c.length() >= 1 && c.length() <= 120).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo localidad en un domicilio de un destinatario en el complemento de comercio "
                                        + "exterior debe ser mayor o igual a 1 y menor o igual a 120 caracteres ")));
                    }

                    if (!Optional.ofNullable(domicilioDto.getReferencia())
                            .orElse(EMPTY_VALUE).isEmpty()) {
                        domicilio.setReferencia(Optional.of(domicilioDto.getReferencia().trim())
                                .filter(c -> c.length() >= 1 && c.length() <= 250).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo referencia en un domicilio de un destinatario en el complemento de comercio "
                                        + "exterior debe ser mayor o igual a 1 y menor o igual a 250 caracteres ")));
                    }

                    if (!Optional.ofNullable(domicilioDto.getMunicipio())
                            .orElse(EMPTY_VALUE).isEmpty()) {
                        domicilio.setMunicipio(Optional.of(domicilioDto.getMunicipio().trim())
                                .filter(c -> c.length() >= 1 && c.length() <= 120).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo municipio en un domicilio de un destinatario en el complemento de comercio "
                                        + "exterior debe ser mayor o igual a 1 y menor o igual a 120 caracteres ")));
                    }
                    domicilio.setEstado(Optional.ofNullable(domicilioDto.getEstado())
                            .filter(c -> c.length() >= 1 && c.length() <= 30).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo estado en un domicilio de un destinatario en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 30 caracteres ")));

                    domicilio.setPais(Optional.ofNullable(domicilioDto.getPais())
                            .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo país en un domicilio de un destinatario en el complemento de comercio "
                                    + "exterior es requerido y su valor deberá ser del catálogo País del SAT")));
                    domicilio.setCodigoPostal(Optional.ofNullable(domicilioDto.getCodigoPostal())
                            .filter(c -> c.length() >= 1 && c.length() <= 12).orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo código postal en un domicilio de un destinatario en el complemento de comercio "
                                    + "exterior debe ser mayor o igual a 1 y menor o igual a 12 caracteres ")));

                    destinatario.getDomicilio().add(domicilio);
                }

                comercioExterior.getDestinatario().add(destinatario);

            }

        }

        if (comercioExteriorDto.getMercancias() == null){
            throw new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | Las mercancías son requeridos en el complemento de comercio exterior");
        }
        else {
            if (comercioExteriorDto.getMercancias().getMercancia().isEmpty()){
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | Al menos una mercancía en el complemento de comercio "
                            + "exterior es requerida");
            }
        }

        if (comercioExteriorDto.getMercancias() != null && comercioExteriorDto.getMercancias().getMercancia() != null) {

            comercioExterior.setMercancias(new ComercioExterior.Mercancias());
            ComercioExterior.Mercancias.Mercancia mercancia = null;
            for (CFDI.Complementos.ComercioExterior.Mercancias.Mercancia mercanciaDto : comercioExteriorDto.getMercancias().getMercancia()) {

                mercancia = new ComercioExterior.Mercancias.Mercancia();

                mercancia.setNoIdentificacion(Optional.ofNullable(mercanciaDto.getNoIdentificacion())
                        .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 100)
                        .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo no. de indentificacion de una mercancia en el complemento de comercio exterior es requerido y mayor o igual a 1 y menor o igual a 100 caracteres ")));

                if (!Optional.ofNullable(mercanciaDto.getFraccionArancelaria())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    mercancia.setFraccionArancelaria(mercanciaDto.getFraccionArancelaria().trim());
                }

                mercancia.setCantidadAduana(mercanciaDto.getCantidadAduana() != null
                        && mercanciaDto.getCantidadAduana().compareTo(BigDecimal.ZERO) > 0 ? mercanciaDto.getCantidadAduana() : null);

                if (!Optional.ofNullable(mercanciaDto.getUnidadAduana())
                        .orElse(EMPTY_VALUE).isEmpty()) {

                    mercancia.setUnidadAduana(mercanciaDto.getUnidadAduana().trim());
                }

                mercancia.setValorUnitarioAduana(mercanciaDto.getValorUnitarioAduana() != null ? mercanciaDto.getValorUnitarioAduana() : null);

                mercancia.setValorDolares(Optional.ofNullable(mercanciaDto.getValorDolares())
                        .filter(c -> c.compareTo(BigDecimal.ZERO) >= 0)
                        .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo valor dolares de una mercancia en el complemento de comercio exterior es requerido y mayor o igual a 0.00")));

                if (mercanciaDto.getDescripcionesEspecificas() != null && !mercanciaDto.getDescripcionesEspecificas().isEmpty()) {

                    ComercioExterior.Mercancias.Mercancia.DescripcionesEspecificas descripcionEspecifica = null;
                    for (CFDI.Complementos.ComercioExterior.Mercancias.Mercancia.DescripcionesEspecificas descripcionEspecificaDto : mercanciaDto.getDescripcionesEspecificas()) {

                        descripcionEspecifica = new ComercioExterior.Mercancias.Mercancia.DescripcionesEspecificas();

                        descripcionEspecifica.setMarca(Optional.ofNullable(descripcionEspecificaDto.getMarca())
                                .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 35)
                                .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo marca en una descripcion especifica de una mercancia en el complemento de comercio exterior debe ser mayor o igual a 1 y menor o igual a 35 caracteres ")));

                        if (!Optional.ofNullable(descripcionEspecificaDto.getModelo())
                                .orElse(EMPTY_VALUE).isEmpty()) {

                            descripcionEspecifica.setModelo(Optional.ofNullable(descripcionEspecificaDto.getModelo())
                                    .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 80)
                                    .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo modelo en una descripcion especifica de una mercancia en el complemento de comercio exterior debe ser mayor o igual a 1 y menor o igual a 80 caracteres ")));

                        }

                        if (!Optional.ofNullable(descripcionEspecificaDto.getSubModelo())
                                .orElse(EMPTY_VALUE).isEmpty()) {

                            descripcionEspecifica.setSubModelo(Optional.ofNullable(descripcionEspecificaDto.getSubModelo())
                                    .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 50)
                                    .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo sub modelo en una descripcion especifica de una mercancia en el complemento de comercio exterior debe ser mayor o igual a 1 y menor o igual a 50 caracteres ")));

                        }

                        if (!Optional.ofNullable(descripcionEspecificaDto.getNumeroSerie())
                                .orElse(EMPTY_VALUE).isEmpty()) {

                            descripcionEspecifica.setNumeroSerie(Optional.ofNullable(descripcionEspecificaDto.getNumeroSerie())
                                    .filter(c -> !c.trim().isEmpty() && c.length() >= 1 && c.length() <= 40)
                                    .orElseThrow(() -> new  BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El campo num. serie en una descripcion especifica de una mercancia en el complemento de comercio exterior debe ser mayor o igual a 1 y menor o igual a 40 caracteres ")));

                        }

                        mercancia.getDescripcionesEspecificas().add(descripcionEspecifica);
                    }
                }

                comercioExterior.getMercancias().getMercancia().add(mercancia);

            }

        }

        return comercioExterior;
    }


}
