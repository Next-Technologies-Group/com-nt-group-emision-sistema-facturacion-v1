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

import com.ntgroup.emision.sistemafacturacion.dto.Comprobante;
import com.ntgroup.emision.sistemafacturacion.dto.ImpuestosLocales;
import com.ntgroup.emision.sistemafacturacion.utils.Utils;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class ImpuestosServiceImpl implements ImpuestosService {

    private static final String VERSION = "1.0";
    private static final String FACTOR_EXENTO = "Exento";

    @Override
    public ImpuestosLocales getImpuestosLocales(CFDI.ImpuestosLocales impuestosLocalesDTO, String claveProducto) throws BusinessException {

        ImpuestosLocales impuestosLocales = new ImpuestosLocales();


        impuestosLocales.setVersion(VERSION);
        ImpuestosLocales.TrasladosLocales impuestoLocal = null;
        ImpuestosLocales.RetencionesLocales retencionLocal = null;

        if (impuestosLocalesDTO.getTrasladoLocales() != null
                && !impuestosLocalesDTO.getTrasladoLocales().isEmpty()) {

            for (CFDI.ImpuestosLocales.TrasladoLocal trasladoLocalDto : impuestosLocalesDTO.getTrasladoLocales()) {

                if (!validarImpuestosFederales(trasladoLocalDto.getImpuesto())) {

                    validarDatosImpuestos(trasladoLocalDto.getImpuesto(), trasladoLocalDto.getTasa(), trasladoLocalDto.getImporte(), claveProducto);
                    impuestoLocal = new ImpuestosLocales.TrasladosLocales();
                    impuestoLocal.setImpLocTrasladado(trasladoLocalDto.getImpuesto().trim().toUpperCase());
                    impuestoLocal.setImporte(trasladoLocalDto.getImporte().setScale(2, RoundingMode.DOWN));
                    impuestoLocal.setTasadeTraslado(trasladoLocalDto.getTasa().setScale(2, RoundingMode.DOWN));
                    impuestosLocales.getRetencionesLocalesAndTrasladosLocales().add(impuestoLocal);

                } else {
                    throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | Los impuestos locales no pueden contener un impuesto federal o un valor vacío");
                }
            }
        }

        if (impuestosLocalesDTO.getRetencionesLocales() != null
                && !impuestosLocalesDTO.getRetencionesLocales().isEmpty()) {

            for (CFDI.ImpuestosLocales.RetencionLocal retencionLocalDto : impuestosLocalesDTO.getRetencionesLocales()) {

                if (!validarImpuestosFederales(retencionLocalDto.getImpuesto())) {
                    validarDatosImpuestos(retencionLocalDto.getImpuesto(), retencionLocalDto.getTasa(), retencionLocalDto.getImporte(), claveProducto);
                    retencionLocal = new ImpuestosLocales.RetencionesLocales();
                    retencionLocal.setImpLocRetenido(retencionLocalDto.getImpuesto().trim().toUpperCase());
                    retencionLocal.setImporte(retencionLocalDto.getImporte().setScale(2, RoundingMode.DOWN));
                    retencionLocal.setTasadeRetencion(retencionLocalDto.getTasa().setScale(2, RoundingMode.DOWN));
                    impuestosLocales.getRetencionesLocalesAndTrasladosLocales().add(retencionLocal);

                } else {
                    throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | Las retenciones locales no pueden contener un impuesto federal o un valor vacio");
                }
            }

        }

        if (impuestosLocalesDTO.getTotalImpuestosRetenidos() != null && impuestosLocalesDTO.getTotalImpuestosRetenidos().compareTo(BigDecimal.ZERO) >= 0) {
            impuestosLocales.setTotaldeRetenciones(impuestosLocalesDTO.getTotalImpuestosRetenidos().setScale(2, RoundingMode.DOWN));
        } else {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El total de los impuestos retenidos locales es requerido");
        }

        if (impuestosLocalesDTO.getTotalImpuestosTrasladados() != null && impuestosLocalesDTO.getTotalImpuestosTrasladados().compareTo(BigDecimal.ZERO) >= 0) {
            impuestosLocales.setTotaldeTraslados(impuestosLocalesDTO.getTotalImpuestosTrasladados().setScale(2, RoundingMode.DOWN));
        } else {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El total de los impuestos traslados locales es requerido");
        }


        return impuestosLocales;
    }


    @Override
    public Comprobante.Impuestos getImpuestos(CFDI.Impuestos impuestosDTO, String claveProducto) throws BusinessException {

        Comprobante.Impuestos impuestos = new Comprobante.Impuestos();

        if (impuestosDTO.getTraslado() != null && !impuestosDTO.getTraslado().isEmpty()) {

            Comprobante.Impuestos.Traslados traslados = new Comprobante.Impuestos.Traslados();

            for (CFDI.Impuestos.Traslado trasladoDto : impuestosDTO.getTraslado()) {

                Comprobante.Impuestos.Traslados.Traslado traslado = new Comprobante.Impuestos.Traslados.Traslado();

                traslado.setTipoFactor(Optional.ofNullable(trasladoDto.getTipoFactor()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si aplica Impuestos, el valor TipoFactor es requerido y acorde al catálogo del SAT")));



                    traslado.setImpuesto(Optional.ofNullable(trasladoDto.getImpuesto()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si aplica Impuestos, el valor de la Calve de Impuesto es requerido y acorde al catalogo del SAT")));

                    traslado.setBase(Optional.ofNullable(trasladoDto.getBase()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si  aplica Impuestos, el valor Base es requerido y deberá ser mayor o igual a 0")));
                    traslado.setBase(traslado.getBase().setScale(2, RoundingMode.DOWN));


                if (!traslado.getTipoFactor().equals(FACTOR_EXENTO)) {
                    traslado.setTasaOCuota(Optional.ofNullable(trasladoDto.getTasaoCuota()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si  aplica Impuestos, el valor TasaOCuota es requerido y deberá ser mayor o igual a 0")));

                    traslado.setTasaOCuota(Utils.validateScaleTasaImpuestoFederal(traslado.getTasaOCuota()));

                    traslado.setImporte(Optional.ofNullable(trasladoDto.getImporte()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si  aplica Impuestos, el valor del Importe de un Impuesto es requerido y deberá ser mayor o igual a 0")));
                    traslado.setImporte(traslado.getImporte().setScale(2, RoundingMode.DOWN));
                }

                    traslados.getTraslado().add(traslado);


            }
            impuestos.setTraslados(traslados);

        }

        if (impuestosDTO.getRetenciones() != null && !impuestosDTO.getRetenciones().isEmpty()) {

            Comprobante.Impuestos.Retenciones retenciones = new Comprobante.Impuestos.Retenciones();

            for (CFDI.Impuestos.Retencion retencionDto : impuestosDTO.getRetenciones()) {

                Comprobante.Impuestos.Retenciones.Retencion retencion = new Comprobante.Impuestos.Retenciones.Retencion();

                retencion.setImpuesto(Optional.ofNullable(retencionDto.getImpuesto()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si retiene Impuestos, el valor Impuesto es requerido y acorde al catalogo del SAT")));

                retencion.setImporte(Optional.ofNullable(retencionDto.getImporte()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si retiene Impuestos, el valor Importe es requerido")));
                retencion.setImporte(retencion.getImporte().setScale(2, RoundingMode.DOWN));
                retenciones.getRetencion().add(retencion);

            }
            impuestos.setRetenciones(retenciones);

        }

        if (impuestosDTO.getTotalImpuestosRetenidos() != null && impuestosDTO.getTotalImpuestosRetenidos().compareTo(BigDecimal.ZERO) > 0) {
            impuestos.setTotalImpuestosRetenidos(impuestosDTO.getTotalImpuestosRetenidos().setScale(2, RoundingMode.DOWN));
        }

        //FIXME: Validar como sería el caso donde los impuestos son exentos
        /**
         * Debe existir el atributo TotalImpuestosTrasladados cuando existan conceptos con un
         * TipoFactor distinto a Exento. Anexo 20, pag. 82, campo Comprobante>Impuestos>Traslados>Traslado>importe
         */
        boolean variosTipoFactor = false;
        variosTipoFactor = impuestosDTO.getTraslado().stream()
                .anyMatch(trasladoDto -> !FACTOR_EXENTO.equals(trasladoDto.getTipoFactor()));

        if (impuestosDTO.getTotalImpuestosTrasladados() != null && variosTipoFactor) {
            impuestos.setTotalImpuestosTrasladados(impuestosDTO.getTotalImpuestosTrasladados().setScale(2, RoundingMode.DOWN));
        }

        return impuestos;

    }


    /**
     * Metodo para validar si un impuesto corresponde a un impuesto federal
     * (IVA, IEPS, ISR) NOTA: CAMBIAR ESTO POR UNA CONSULRTA DEL CATALOGO LAS
     * CONSTANTES TIENEN VALOR DE CATALOGO(CLAVE)
     *
     * @param impuesto
     * @return
     */
    private boolean validarImpuestosFederales(String impuesto) {

        if (impuesto != null) {

            return impuesto.trim().toUpperCase().equals("001")
                    || impuesto.trim().toUpperCase().equals("002")
                    || impuesto.trim().toUpperCase().equals("003");

        } else {
            return false;
        }
    }


    /**
     * Metodo para validar los datos de los impuestos
     *
     * @param impuesto
     * @param tasa
     * @param importe
     * @throws BusinessException
     */
    private void validarDatosImpuestos(String impuesto, BigDecimal tasa, BigDecimal importe, String claveProducto) throws BusinessException {

        if (impuesto == null || impuesto.trim().equals("")) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | La descripcion de los impuestos es requerida");
        }

        if (tasa == null || tasa.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | La tasa de los impuestos no puede ser menor a 0");
        }

        if (importe == null || importe.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | EL importe de los impuestos no puede ser menor a 0");
        }
    }


}