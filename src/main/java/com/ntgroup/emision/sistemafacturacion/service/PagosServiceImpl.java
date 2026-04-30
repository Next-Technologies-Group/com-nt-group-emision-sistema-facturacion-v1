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

import com.ntgroup.emision.sistemafacturacion.dto.Pagos;
import com.ntgroup.emision.sistemafacturacion.utils.Constantes;
import com.ntgroup.emision.sistemafacturacion.utils.DateUtil;
import com.ntgroup.emision.sistemafacturacion.utils.Utils;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.dto.facto.util.dto.CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado;
import com.nexttech.dto.facto.util.dto.CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class PagosServiceImpl implements PagosService {
    private static final String COMPLEMENTO_PAGOS_VERSION = "2.0";

    private static final String[] propertiesRetencionesDRRequired = new String[]{"BaseDR", "ImpuestoDR", "TipoFactorDR",
            "TasaOCuotaDR", "ImporteDR"
    };
    private static final String[] propertiesTrasladosDRRequired = new String[]{"BaseDR", "ImpuestoDR", "TipoFactorDR"};
    private static final String[] propertiesTrasladosDROptional = new String[]{"TasaOCuotaDR", "ImporteDR"};

    private static final String[] propertiesImpuestosRetencionPRequired = new String[]{"ImpuestoP", "ImporteP"};

    private static final String[] propertiesImpuestosTrasladoPRequired = new String[]{"BaseP", "ImpuestoP", "TipoFactorP"};
    private static final String[] propertiesImpuestosTrasladoPOptional = new String[]{"TasaOCuotaP", "ImporteP"};

    /**
     * Método para obtener Complementos de Pago
     *
     * @param complementoPagoDTO
     * @param claveProducto
     * @return
     * @throws BusinessException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    @Override
    public Pagos getComplemento(CFDI.Complementos.ComplementoPago20 complementoPagoDTO, String claveProducto)
            throws BusinessException, InvocationTargetException, IllegalAccessException {

        Pagos complementoPagos = new Pagos();
        complementoPagos.setVersion(COMPLEMENTO_PAGOS_VERSION);
        Pagos.Totales totales = null;

        if (complementoPagoDTO.getTotales() != null && complementoPagoDTO.getTotales().getMontoTotalPagos() != null) {
            totales = new Pagos.Totales();
            totales.setMontoTotalPagos(complementoPagoDTO.getTotales().getMontoTotalPagos());

            if(complementoPagoDTO.getTotales().getTotalRetencionesIVA()!=null && complementoPagoDTO.getTotales().getTotalRetencionesIVA().compareTo(BigDecimal.ZERO) > 0){
                totales.setTotalRetencionesIVA(complementoPagoDTO.getTotales().getTotalRetencionesIVA());
            }

            if(complementoPagoDTO.getTotales().getTotalRetencionesISR()!=null && complementoPagoDTO.getTotales().getTotalRetencionesISR().compareTo(BigDecimal.ZERO) > 0){
                totales.setTotalRetencionesISR(complementoPagoDTO.getTotales().getTotalRetencionesISR());
            }

            if(complementoPagoDTO.getTotales().getTotalRetencionesIEPS()!=null && complementoPagoDTO.getTotales().getTotalRetencionesIEPS().compareTo(BigDecimal.ZERO) > 0){
                totales.setTotalRetencionesIEPS(complementoPagoDTO.getTotales().getTotalRetencionesIEPS());
            }

            if (complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA16() != null
                    && (complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA16().compareTo(BigDecimal.ZERO) != 0
                            || complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA16().scale() > 0)) {
                totales.setTotalTrasladosBaseIVA16(complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA16());
            }

            if (complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA16() != null
                    && (complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA16().compareTo(BigDecimal.ZERO) != 0
                            || complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA16().scale() > 0)) {
                totales.setTotalTrasladosImpuestoIVA16(
                        complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA16());
            }

            if (complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA8() != null
                    && (complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA8().compareTo(BigDecimal.ZERO) != 0
                            || complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA8().scale() > 0)) {
                totales.setTotalTrasladosBaseIVA8(complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA8());
            }

            if (complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA8() != null
                    && (complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA8().compareTo(BigDecimal.ZERO) != 0
                            || complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA8().scale() > 0)) {
                totales.setTotalTrasladosImpuestoIVA8(complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA8());
            }

            if (complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA0() != null
                    && (complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA0().compareTo(BigDecimal.ZERO) != 0
                            || complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA0().scale() > 0)) {
                totales.setTotalTrasladosBaseIVA0(complementoPagoDTO.getTotales().getTotalTrasladosBaseIVA0());
            }

			if (complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA0() != null
					&& (complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA0().compareTo(BigDecimal.ZERO) != 0
							|| complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA0().scale() > 0)) {
				totales.setTotalTrasladosImpuestoIVA0(complementoPagoDTO.getTotales().getTotalTrasladosImpuestoIVA0());
			}

            if(complementoPagoDTO.getTotales().getTotalTrasladosBaseIVAExento()!=null && complementoPagoDTO.getTotales().getTotalTrasladosBaseIVAExento().compareTo(BigDecimal.ZERO) > 0){
                totales.setTotalTrasladosBaseIVAExento(complementoPagoDTO.getTotales().getTotalTrasladosBaseIVAExento());
            }

            complementoPagos.setTotales(totales);

            if (complementoPagoDTO.getPago() != null) {
                Pagos.Pago pago = null;
                for (CFDI.Complementos.ComplementoPago20.Pago pagoDTO : complementoPagoDTO.getPago()) {
                    pago = new Pagos.Pago();
                    if (pagoDTO.getFechaPago() == null) {
                        throw new BusinessException(
                                HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo FechaPago es requerido"
                        );
                    } else {
                        pago.setFechaPago(DateUtil.dateToXMLFormat(pagoDTO.getFechaPago()));
                    }

                    pago.setFormaDePagoP(Optional.ofNullable(pagoDTO.getFormaDePagoP()).filter(x -> !x.trim().isEmpty())
                            .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo FormaDePagoP es requerido")).trim());

                    pago.setMonedaP(Optional.ofNullable(pagoDTO.getMonedaP()).filter(x -> !x.trim().isEmpty())
                            .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo MonedaP es requerido")).trim());

                    if(pagoDTO.getTipoCambioP()!=null && pagoDTO.getTipoCambioP().compareTo(BigDecimal.ZERO)>0){
                        pago.setTipoCambioP(pagoDTO.getTipoCambioP());
                    }

                    pago.setMonto(Optional.ofNullable(pagoDTO.getMonto()).filter(x -> x.compareTo(BigDecimal.ZERO)>0)
                            .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo Monto es requerido")));
                    pago.setMonto(pago.getMonto().setScale(2, RoundingMode.HALF_UP));

                    if(!Optional.ofNullable(pagoDTO.getNumOperacion()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setNumOperacion(pagoDTO.getNumOperacion().trim());
                    }

                    if(!Optional.ofNullable(pagoDTO.getRfcEmisorCtaOrd()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setRfcEmisorCtaOrd(pagoDTO.getRfcEmisorCtaOrd().trim());
                    }

                    if(!Optional.ofNullable(pagoDTO.getNomBancoOrdExt()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setNomBancoOrdExt(pagoDTO.getNomBancoOrdExt().trim());
                    }

                    if(!Optional.ofNullable(pagoDTO.getCtaOrdenante()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setCtaOrdenante(pagoDTO.getCtaOrdenante().trim());
                    }

                    if(!Optional.ofNullable(pagoDTO.getRfcEmisorCtaBen()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setRfcEmisorCtaBen(pagoDTO.getRfcEmisorCtaBen().trim());
                    }

                    if(!Optional.ofNullable(pagoDTO.getCtaBeneficiario()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setCtaBeneficiario(pagoDTO.getCtaBeneficiario().trim());
                    }

                    if(!Optional.ofNullable(pagoDTO.getTipoCadPago()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setTipoCadPago(pagoDTO.getTipoCadPago().trim());
                    }

                    if (pagoDTO.getCertPago() != null && !pagoDTO.getCertPago().trim().isEmpty()) {
                        pago.setCertPago(pagoDTO.getCertPago().getBytes());
                    }

                    if(!Optional.ofNullable(pagoDTO.getCadPago()).orElse(Strings.EMPTY).trim().isEmpty()){
                        pago.setCadPago(pagoDTO.getCadPago().trim());
                    }

                    if (pagoDTO.getSelloPago() != null && !pagoDTO.getSelloPago().trim().isEmpty()) {
                        pago.setSelloPago(pagoDTO.getSelloPago().getBytes());
                    }


                    if (Optional.ofNullable(pagoDTO.getDocumentoRelacionado()).orElse(Collections.emptyList()).isEmpty()) {
                        throw new BusinessException(
                                HttpStatus.BAD_REQUEST,
                                Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo DocumentoRelacionado es requerido"
                        );
                    }
                    List<Pagos.Pago.DoctoRelacionado> lstDoctoRelacionado = null;
                    lstDoctoRelacionado = setPagosDoctoRel(pagoDTO.getDocumentoRelacionado(), claveProducto);
                    for (Pagos.Pago.DoctoRelacionado p : lstDoctoRelacionado)
                        pago.getDoctoRelacionado().add(p);

                    if (pagoDTO.getImpuestosP() != null) {
                        Pagos.Pago.ImpuestosP impuestosP = null;
                        impuestosP = setPagoImpuestosP(pagoDTO.getImpuestosP(), claveProducto);
                        pago.setImpuestosP(impuestosP);
                    }
                    complementoPagos.getPago().add(pago);
                }
            } else
                throw new BusinessException(
                        HttpStatus.BAD_REQUEST,
                        Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo Pago es requerido"
                );
        } else
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo MontoTotalPagos es requerido"
            );

        return complementoPagos;
    }

    /**
     * Método para establecer valor de una propiedad
     *
     * @param obj
     * @param property
     * @param defaultValue
     * @return returnValue
     */
    public static <T> T getProperty(Object obj, String property, T defaultValue) {

        T returnValue = (T) getProperty(obj, property);
        if (returnValue == null || returnValue.toString().trim().isEmpty()) {
            returnValue = defaultValue;
        }

        return returnValue;
    }

    /**
     * Método para obtener el valor de una propiedad
     *
     * @param obj
     * @param property
     * @return returnValue
     */
    public static Object getProperty(Object obj, String property) {
        Object returnValue = null;

        try {
            String methodName = "get" + property.substring(0, 1).toUpperCase() + property.substring(1, property.length());
            Class classHandle = obj.getClass();
            Method method = classHandle.getMethod(methodName, null);
            returnValue = method.invoke(obj, null);
        } catch (Exception e) {
            // Do nothing, we'll return the default value
        }

        return returnValue;
    }

    /**
     * Método para establecer valor a las propiedades de complementos de Pago
     *
     * @param obj
     * @param property
     * @param value
     * @return returnValue
     */
    public static <T> Object setProperty(
            Object obj,
            String property,
            Object value,
            boolean required,
            String claveProducto
    ) throws BusinessException, InvocationTargetException, IllegalAccessException {
        Object returnValue = null;
        if (required && value == null)
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo " + property + " es requerido."
            );
        String methodName = "set" + property.substring(0, 1).toUpperCase() + property.substring(1, property.length());
        Class classHandle = obj.getClass();
        for (Method method : classHandle.getMethods()) {
            if (method.getName().matches(methodName)) {
                method.invoke(obj, value);
                returnValue = obj;
            }
        }
        return returnValue;
    }

    /**
     * Método para establecer ImpuestosDR del doctoRelacionado
     *
     * @param lstDoctoRelacionadoDto
     * @param claveProducto
     * @return
     * @throws BusinessException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public List<Pagos.Pago.DoctoRelacionado> setPagosDoctoRel(List<CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado> lstDoctoRelacionadoDto,
            String claveProducto) throws BusinessException, InvocationTargetException, IllegalAccessException {

        List<Pagos.Pago.DoctoRelacionado> lstDoctoRelacionado = new ArrayList<>();
        Pagos.Pago.DoctoRelacionado doctoRelacionado = null;
        for (CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado doctoRelDTO : lstDoctoRelacionadoDto) {
            doctoRelacionado = new Pagos.Pago.DoctoRelacionado();

            doctoRelacionado.setIdDocumento(Optional.ofNullable(doctoRelDTO.getIdDocumento()).filter(x -> !x.trim().isEmpty())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo IdDocumento es requerido")).trim());

            if(!Optional.ofNullable(doctoRelDTO.getSerie()).orElse(Strings.EMPTY).trim().isEmpty()){
                doctoRelacionado.setSerie(doctoRelDTO.getSerie().trim());
            }

            if(!Optional.ofNullable(doctoRelDTO.getFolio()).orElse(Strings.EMPTY).trim().isEmpty()){
                doctoRelacionado.setFolio(doctoRelDTO.getFolio().trim());
            }

            doctoRelacionado.setMonedaDR(Optional.ofNullable(doctoRelDTO.getMonedaDR()).filter(x -> !x.trim().isEmpty())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo MonedaDR es requerido")).trim());


            if (Optional.ofNullable(doctoRelDTO.getEquivalenciaDR()).orElse(BigDecimal.ZERO).compareTo(BigDecimal.ZERO)>0) {
                doctoRelacionado.setEquivalenciaDR(doctoRelDTO.getEquivalenciaDR());
            }

            doctoRelacionado.setNumParcialidad(BigInteger.valueOf(Optional.ofNullable(doctoRelDTO.getNumParcialidad())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo NumParcialidad es requerido"))));


            doctoRelacionado.setImpSaldoAnt(Optional.ofNullable(doctoRelDTO.getImpSaldoAnt()).filter(x -> x.compareTo(BigDecimal.ZERO)>0)
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo ImpSaldoAnt es requerido")));


            doctoRelacionado.setImpPagado(Optional.ofNullable(doctoRelDTO.getImpPagado()).filter(x -> x.compareTo(BigDecimal.ZERO)>0)
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo ImpPagado es requerido")));

            doctoRelacionado.setImpSaldoInsoluto(Optional.ofNullable(doctoRelDTO.getImpSaldoInsoluto()).filter(x -> x.compareTo(BigDecimal.ZERO)>=0)
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo ImpSaldoInsoluto es requerido")));

            doctoRelacionado.setObjetoImpDR(Optional.ofNullable(doctoRelDTO.getObjetoImpDR()).filter(x -> !x.trim().isEmpty())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, Constantes.NT_ERROR_PREFIX + claveProducto + " | El campo ObjetoImpDR es requerido")).trim());



            if (doctoRelDTO.getImpuestosDR() != null) {
                Pagos.Pago.DoctoRelacionado.ImpuestosDR impuestosDR = new Pagos.Pago.DoctoRelacionado.ImpuestosDR();
                if (doctoRelDTO.getImpuestosDR().getRetencionesDR() != null)
                    if (doctoRelDTO.getImpuestosDR().getRetencionesDR().getRetencionDR() != null && !doctoRelDTO.getImpuestosDR().getRetencionesDR().getRetencionDR().isEmpty()) {
                        Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR retencionesDR =
                                setPagoDoctoRelRetencionDR(
                                        doctoRelDTO.getImpuestosDR().getRetencionesDR().getRetencionDR(),
                                        claveProducto
                                );
                        impuestosDR.setRetencionesDR(retencionesDR);
                    }

                if (doctoRelDTO.getImpuestosDR().getTrasladosDR() != null)
                    if (doctoRelDTO.getImpuestosDR().getTrasladosDR().getTrasladoDR() != null && !doctoRelDTO.getImpuestosDR().getTrasladosDR().getTrasladoDR().isEmpty()) {
                        Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR trasladosDR = setPagoDoctoRelTraslados(
                                doctoRelDTO.getImpuestosDR().getTrasladosDR().getTrasladoDR(),
                                claveProducto
                        );
                        impuestosDR.setTrasladosDR(trasladosDR);
                    }


                doctoRelacionado.setImpuestosDR(impuestosDR);
            }
            lstDoctoRelacionado.add(doctoRelacionado);
        }
        return lstDoctoRelacionado;
    }

    /**
     * Método para establecer DoctoRelacionado
     *
     * @param retencionDRDto
     * @param claveProducto
     * @return
     * @throws BusinessException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR setPagoDoctoRelRetencionDR(
            List<DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR> retencionDRDto,
            String claveProducto
    ) throws BusinessException, InvocationTargetException, IllegalAccessException {
        Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR lstretencionDR = null;
        Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR retencionDR = null;
        if (retencionDRDto != null) {
            lstretencionDR = new Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR();
            for (DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR retencionesD : retencionDRDto) {
                retencionDR = new Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR();
                for (String propertyRequired : propertiesRetencionesDRRequired) {
                    if(propertyRequired.equals("TasaOCuotaDR")){
                        setProperty(retencionDR,propertyRequired,getProperty(retencionesD, propertyRequired, null),false,claveProducto);
                        System.out.println(retencionDR.getTasaOCuotaDR());
                        retencionDR.setTasaOCuotaDR(Utils.validateScaleTasaImpuestoFederal(retencionDR.getTasaOCuotaDR()));
                    }else {
                        setProperty(retencionDR, propertyRequired,getProperty(retencionesD, propertyRequired, null),true,claveProducto);
                    }

                }
                lstretencionDR.getRetencionDR().add(retencionDR);
            }
        }

        return lstretencionDR;
    }

    /**
     * Método para establecer TrasladosDR del ImpuestosDR
     *
     * @param lstTrasladosDRDto
     * @param claveProducto
     * @return
     * @throws BusinessException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR setPagoDoctoRelTraslados(
            List<DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR> lstTrasladosDRDto,
            String claveProducto) throws BusinessException, InvocationTargetException, IllegalAccessException {
        Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR lstTrasladoDR = null;
        Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR trasladoDR = null;

        lstTrasladoDR = new Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR();
        for (DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR traslado : lstTrasladosDRDto) {
            trasladoDR = new Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR();
            for (String propertyRequired : propertiesTrasladosDRRequired) {
                setProperty(
                        trasladoDR,
                        propertyRequired,
                        getProperty(traslado, propertyRequired, null),
                        true,
                        claveProducto
                );
            }
            for (String propertyOptional : propertiesTrasladosDROptional) {
                if(propertyOptional.equals("TasaOCuotaDR")){
                    setProperty(trasladoDR,propertyOptional,getProperty(traslado, propertyOptional, null),false,claveProducto);
                    trasladoDR.setTasaOCuotaDR(Utils.validateScaleTasaImpuestoFederal(trasladoDR.getTasaOCuotaDR()));
                }else {
                    setProperty(trasladoDR, propertyOptional, getProperty(traslado, propertyOptional, null), false, claveProducto);
                }
            }
            lstTrasladoDR.getTrasladoDR().add(trasladoDR);
        }
        return lstTrasladoDR;
    }

    /**
     * Método para establecer ImpuestosP
     *
     * @param impuestosPDto
     * @param claveProducto
     * @return
     * @throws BusinessException
     * @throws InvocationTargetException
     * @throws IllegalAccessException
     */
    public Pagos.Pago.ImpuestosP setPagoImpuestosP(
            CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP impuestosPDto,
            String claveProducto
    ) throws BusinessException, InvocationTargetException, IllegalAccessException {
        Pagos.Pago.ImpuestosP.RetencionesP retencionesP = null;
        Pagos.Pago.ImpuestosP.RetencionesP.RetencionP retencionP = null;
        Pagos.Pago.ImpuestosP.TrasladosP trasladosP = null;
        Pagos.Pago.ImpuestosP.TrasladosP.TrasladoP trasladoP;

        Pagos.Pago.ImpuestosP impuestosP = new Pagos.Pago.ImpuestosP();
        if (impuestosPDto.getRetencionesP() != null) {
            if (impuestosPDto.getRetencionesP().getRetencionP() != null && !impuestosPDto.getRetencionesP().getRetencionP().isEmpty()) {
                retencionesP = new Pagos.Pago.ImpuestosP.RetencionesP();

                for (ImpuestosP.RetencionesP.RetencionP r : impuestosPDto.getRetencionesP().getRetencionP()) {
                    retencionP = new Pagos.Pago.ImpuestosP.RetencionesP.RetencionP();
                    for (String propertyRequired : propertiesImpuestosRetencionPRequired) {
                        setProperty(
                                retencionP,
                                propertyRequired,
                                getProperty(r, propertyRequired, null),
                                true,
                                claveProducto
                        );
                    }
                    retencionesP.getRetencionP().add(retencionP);
                }
                impuestosP.setRetencionesP(retencionesP);
            }
        }

        if (impuestosPDto.getTrasladosP() != null) {
            if (impuestosPDto.getTrasladosP().getTrasladoP() != null && !impuestosPDto.getTrasladosP().getTrasladoP().isEmpty()) {
                trasladosP = new Pagos.Pago.ImpuestosP.TrasladosP();
                for (CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.TrasladosP.TrasladoP t : impuestosPDto.getTrasladosP().getTrasladoP()) {
                    trasladoP = new Pagos.Pago.ImpuestosP.TrasladosP.TrasladoP();
                    for (String propertyRequired : propertiesImpuestosTrasladoPRequired) {
                        setProperty(trasladoP,propertyRequired,getProperty(t, propertyRequired, null),true,claveProducto);
                    }
                    for (String propertyOptional : propertiesImpuestosTrasladoPOptional) {
                        if(propertyOptional.equals("TasaOCuotaP")){
                            setProperty(trasladoP,propertyOptional,getProperty(t, propertyOptional, null),false,claveProducto);
                            trasladoP.setTasaOCuotaP(Utils.validateScaleTasaImpuestoFederal(trasladoP.getTasaOCuotaP()));
                        }else {
                            setProperty(trasladoP, propertyOptional, getProperty(t, propertyOptional, null), false, claveProducto);
                        }
                    }
                    trasladosP.getTrasladoP().add(trasladoP);
                }
                impuestosP.setTrasladosP(trasladosP);
            }
        }

        return impuestosP;
    }
}
