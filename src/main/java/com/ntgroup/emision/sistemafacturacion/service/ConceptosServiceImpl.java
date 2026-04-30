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
import com.ntgroup.emision.sistemafacturacion.dto.InstEducativas;
import com.ntgroup.emision.sistemafacturacion.dto.TInformacionAduanera;
import com.ntgroup.emision.sistemafacturacion.dto.VentaVehiculos;
import com.ntgroup.emision.sistemafacturacion.dto.VentaVehiculos.Parte;
import com.ntgroup.emision.sistemafacturacion.utils.Constantes;
import com.ntgroup.emision.sistemafacturacion.utils.DateUtil;
import com.ntgroup.emision.sistemafacturacion.utils.Utils;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.VentaParte;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.xml.datatype.XMLGregorianCalendar;

@Service
public class ConceptosServiceImpl implements  ConceptosService {

    private static final String COMPLEMENTO_EDUCATIVO = "1.0";
    private static final String COMPLEMENTO_VENTA_VEHICULOS = "1.1";
    private static final String FACTOR_TASA = "Tasa";
    private static final String FACTOR_CUOTA = "Cuota";

    @Override
    public Comprobante.Conceptos getConceptos(CFDI cfdiDto, String claveProducto, List<String> xmlnsPrefix) throws BusinessException {
        Comprobante.Conceptos conceptos = new Comprobante.Conceptos();

        if (cfdiDto.getConceptos() != null && !cfdiDto.getConceptos().isEmpty()) {

            for (CFDI.Conceptos conceptoDto : cfdiDto.getConceptos()) {
                Comprobante.Conceptos.Concepto concepto = new Comprobante.Conceptos.Concepto();

                //Informacion Basica
                concepto = procesarInformacionBasicaConcepto(conceptoDto, concepto, claveProducto);
                //Impuestos
                concepto = procesarImpuestosConcepto(conceptoDto, concepto, claveProducto);

                //Cuenta a Terceros
                if (conceptoDto.getCuentaTerceros() != null) {
                    Comprobante.Conceptos.Concepto.ACuentaTerceros cuentaTerceros = new Comprobante.Conceptos.Concepto.ACuentaTerceros();
                    cuentaTerceros.setRfcACuentaTerceros(Optional.ofNullable(conceptoDto.getCuentaTerceros().getRfcACuentaTerceros()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La RFC a cuenta de terceros es requerido para el  comprobante")).trim());

                    cuentaTerceros.setNombreACuentaTerceros(Optional.ofNullable(conceptoDto.getCuentaTerceros().getNombreACuentaTerceros()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El nombre a cuenta de terceros es requerido para el  comprobante")).trim());

                    cuentaTerceros.setRegimenFiscalACuentaTerceros(Optional.ofNullable(conceptoDto.getCuentaTerceros().getRegimenFiscalACuentaTerceros()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El regimen fiscal a cuenta de terceros es requerido para el  comprobante")).trim());

                    cuentaTerceros.setDomicilioFiscalACuentaTerceros(Optional.ofNullable(conceptoDto.getCuentaTerceros().getDomicilioFiscalACuentaTerceros()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El domicilio fiscal a cuenta de terceros es requerido para el  comprobante")).trim());

                    concepto.setACuentaTerceros(cuentaTerceros);
                }

                //Información Aduanera
                if (conceptoDto.getInformacionAduanera() != null) {
                    for (CFDI.Conceptos.InformacionAduanera aduana : conceptoDto.getInformacionAduanera()) {
                        Comprobante.Conceptos.Concepto.InformacionAduanera informacionAduanera = new Comprobante.Conceptos.Concepto.InformacionAduanera();
                        informacionAduanera.setNumeroPedimento(Optional.ofNullable(aduana.getNumeroPedimento()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El número de pedimento enviado para Informacion Aduanera de un concepto no es valido")).trim());
                        concepto.getInformacionAduanera().add(informacionAduanera);
                    }
                }

                //Cuenta Predial
                if (conceptoDto.getCuentaPredial() != null) {
                    for (CFDI.Conceptos.CuentaPredial cuenta : conceptoDto.getCuentaPredial()) {
                        Comprobante.Conceptos.Concepto.CuentaPredial cuentaPredial = new Comprobante.Conceptos.Concepto.CuentaPredial();
                        cuentaPredial.setNumero(Optional.ofNullable(cuenta.getNumero()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El número cuenta predial es requerido.")).trim());
                        concepto.getCuentaPredial().add(cuentaPredial);
                    }
                }

                //Complementos
                 if (conceptoDto.getComplementosConcepto() != null) {

                     if (conceptoDto.getComplementosConcepto().getIedu() != null) {

                         if(concepto.getComplementoConcepto() == null) {
                             concepto.setComplementoConcepto(new Comprobante.Conceptos.Concepto.ComplementoConcepto());
                         }

                         InstEducativas edu = new InstEducativas();

                         edu.setVersion(COMPLEMENTO_EDUCATIVO);
                         edu.setNombreAlumno(Optional.ofNullable(conceptoDto.getComplementosConcepto().getIedu().getNombreAlumno().trim()).orElseThrow(
                                 () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Nombre del Alumno en el Complemento Iedu del Concepto es requerido")));
                         edu.setCURP(Optional.ofNullable(conceptoDto.getComplementosConcepto().getIedu().getCurp().trim().toUpperCase()).orElseThrow(
                                 () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La CURP del alumno en el Complemento Iedu del Concepto es requerida")));
                         edu.setNivelEducativo(Optional.ofNullable(conceptoDto.getComplementosConcepto().getIedu().getNivelEducativo().trim()).orElseThrow(
                                 () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Nivel Educativo en el Complemento Iedu del Concepto es requerido")));
                         edu.setAutRVOE(Optional.ofNullable(conceptoDto.getComplementosConcepto().getIedu().getAutRVOE().trim()).orElseThrow(
                                 () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Clave del Centro de Trabajo en el Complemento Iedu del Concepto es requerida")));
                         edu.setRfcPago(conceptoDto.getComplementosConcepto().getIedu().getRfcPago() != null  ? conceptoDto.getComplementosConcepto().getIedu().getRfcPago() : null);

                         concepto.getComplementoConcepto().setInstEducativas(edu);
                         xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_IEDU));
                     }
                     
						// ComplementosConcepto de ventaVehiculos
						if (conceptoDto.getComplementosConcepto().getVentaVehiculos() != null) {

							if (concepto.getComplementoConcepto() == null) {
								concepto.setComplementoConcepto(
										new Comprobante.Conceptos.Concepto.ComplementoConcepto());
							}

							VentaVehiculos venta = new VentaVehiculos();

							venta.setVersion(COMPLEMENTO_VENTA_VEHICULOS);
							venta.setClaveVehicular(Optional
									.ofNullable(conceptoDto.getComplementosConcepto().getVentaVehiculos()
											.getClaveVehicular())
									.map(String::trim).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
											"La clave vehicular en el Complemento VentasVehiculo del Concepto es requerida o no puede estar vacía")));

							venta.setNiv(Optional
									.ofNullable(conceptoDto.getComplementosConcepto().getVentaVehiculos().getNiv())
									.map(String::trim).orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
											"El NIV vehicular en el Complemento VentasVehiculo del Concepto es requerido")));

							concepto.getComplementoConcepto().setVentaVehiculos(venta);
							
							if (conceptoDto.getComplementosConcepto().getVentaVehiculos()
									.getInformacionAduanera() != null
									&& !conceptoDto.getComplementosConcepto().getVentaVehiculos()
											.getInformacionAduanera().isEmpty()) {
								
								validarCamposRequeridosInformacionAduanera(conceptoDto.getComplementosConcepto()
										.getVentaVehiculos().getInformacionAduanera());

								List<TInformacionAduanera> listInformacionAduanera = new ArrayList<TInformacionAduanera>();

								// Se agrega informacion aduanera
								for (com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.TInformacionAduanera informacion : conceptoDto
										.getComplementosConcepto().getVentaVehiculos().getInformacionAduanera()) {

									TInformacionAduanera tInformacionAduanera = new TInformacionAduanera();

									tInformacionAduanera.setAduana(informacion.getAduana());
									tInformacionAduanera.setNumero(informacion.getNumero());
									tInformacionAduanera
											.setFecha(DateUtil.getStringFormatYYYYMMDDFromDate(informacion.getFecha()));

									listInformacionAduanera.add(tInformacionAduanera);

								}																
								venta.getInformacionAduanera().addAll(listInformacionAduanera);
							}

							// Lista Partes
							if (conceptoDto.getComplementosConcepto().getVentaVehiculos().getParte() != null) {

								validarCamposRequeridosParte(
										conceptoDto.getComplementosConcepto().getVentaVehiculos().getParte());

								validarCamposRequeridosInformacionAduaneraPartes(
										conceptoDto.getComplementosConcepto().getVentaVehiculos().getParte());

								
								conceptoDto.getComplementosConcepto().getVentaVehiculos().getParte().stream()
										.forEach(parte -> {
											
											List<VentaVehiculos.Parte> listVentaPartes = new ArrayList<VentaVehiculos.Parte>();
											
											Parte ventaParte = new Parte();
											ventaParte.setCantidad(parte.getCantidad());
											ventaParte.setDescripcion(parte.getDescripcion());
											ventaParte.setImporte(parte.getImporte());
											ventaParte.setNoIdentificacion(parte.getNoIdentificacion());
											ventaParte.setUnidad(parte.getUnidad());
											ventaParte.setValorUnitario(parte.getValorUnitario());

											if (parte.getInformacionAduanera() != null
													&& !parte.getInformacionAduanera().isEmpty()) {

												// Se agrega informacion aduanera dentro del nodo de partes
												for (com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.TInformacionAduanera informacion : parte
														.getInformacionAduanera()) {

													TInformacionAduanera tInformacionAduanera = new TInformacionAduanera();

													tInformacionAduanera.setAduana(informacion.getAduana());
													tInformacionAduanera.setNumero(informacion.getNumero());
													tInformacionAduanera.setFecha(DateUtil
															.getStringFormatYYYYMMDDFromDate(informacion.getFecha()));

													ventaParte.getInformacionAduanera().add(tInformacionAduanera);

												}
											}

											listVentaPartes.add(ventaParte);
											venta.getParte().addAll(listVentaPartes);
										});
							}

							concepto.getComplementoConcepto().setVentaVehiculos(venta);
							xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_VENTAVEHICULOS));
						}
            }

                conceptos.getConcepto().add(concepto);
            }


        } else {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Los Conceptos son requeridos para formar el comprobante");
        }

        return conceptos;
    }

    private Comprobante.Conceptos.Concepto procesarInformacionBasicaConcepto(CFDI.Conceptos conceptoDto, Comprobante.Conceptos.Concepto concepto, String claveProducto) throws BusinessException {

        concepto.setClaveProdServ(Optional.ofNullable(conceptoDto.getClaveProdServ()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La clave de Producto es requerida para cada concepto del comprobante")).trim());

        concepto.setNoIdentificacion(conceptoDto.getNoIdentificacion() != null && !conceptoDto.getNoIdentificacion().trim().isEmpty() ? conceptoDto.getNoIdentificacion().trim() : null);

        concepto.setCantidad(Optional.ofNullable(conceptoDto.getCantidad()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La cantidad de cada concepto del comprobante es requerida y debe ser mayor a 0")));

        concepto.setClaveUnidad(Optional.ofNullable(conceptoDto.getClaveUnidad()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La clave de Unidad de Medida es requerida para cada concepto del comprobante")).trim());

        concepto.setUnidad(conceptoDto.getUnidad() != null && !conceptoDto.getUnidad().trim().isEmpty() ? conceptoDto.getUnidad().trim() : null);

        concepto.setDescripcion(Optional.ofNullable(conceptoDto.getDescripcion()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La descripción de cada concepto del comprobante es requerida")));

        concepto.setValorUnitario(Optional.ofNullable(conceptoDto.getValorUnitario()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Valor Unitario de cada concepto del comprobante es requerido y debe ser mayor a 0 para comprobantes de tipo I,E o N")));

        concepto.setImporte(Optional.ofNullable(conceptoDto.getImporte()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Importe de cada concepto del comprobante es requerido y debe ser mayor a 0 para comprobantes de tipo I,E o N")));

        if (conceptoDto.getDescuento() != null && conceptoDto.getDescuento().compareTo(BigDecimal.ZERO) > 0) {

            if (conceptoDto.getDescuento().scale() > conceptoDto.getImporte().scale()) {

                concepto.setImporte(concepto.getImporte().setScale(conceptoDto.getDescuento().scale()));

            } else if (conceptoDto.getImporte().scale() > conceptoDto.getDescuento().scale()) {

                conceptoDto.setDescuento(conceptoDto.getDescuento().setScale(conceptoDto.getImporte().scale()));

            }

            concepto.setDescuento(conceptoDto.getDescuento());

        }


        concepto.setObjetoImp(Optional.ofNullable(conceptoDto.getObjetoImp()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El campo objeto imp de cada concepto del comprobante es requerido")));
        return concepto;
    }

    private Comprobante.Conceptos.Concepto procesarImpuestosConcepto(CFDI.Conceptos conceptoDto, Comprobante.Conceptos.Concepto concepto, String claveProducto) throws BusinessException {

        Comprobante.Conceptos.Concepto.Impuestos impuestosConceptoComprobante;
        Comprobante.Conceptos.Concepto.Impuestos.Traslados trasladosComprobante;
        Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado trasladoComprobante;
        Comprobante.Conceptos.Concepto.Impuestos.Retenciones retencionesComprobante;
        Comprobante.Conceptos.Concepto.Impuestos.Retenciones.Retencion retencionComprobante;

        if (conceptoDto.getImpuestos() != null && ((conceptoDto.getImpuestos().getTraslados()!=null && !conceptoDto.getImpuestos().getTraslados().isEmpty()) ||
                (conceptoDto.getImpuestos().getRetenciones()!=null && !conceptoDto.getImpuestos().getRetenciones().isEmpty()))) {

            impuestosConceptoComprobante = new Comprobante.Conceptos.Concepto.Impuestos();

            //=================TRASLADOS=====================
            if (conceptoDto.getImpuestos().getTraslados() != null && !conceptoDto.getImpuestos().getTraslados().isEmpty()) {

                trasladosComprobante = new Comprobante.Conceptos.Concepto.Impuestos.Traslados();

                for (CFDI.Conceptos.Traslados traslado : conceptoDto.getImpuestos().getTraslados()) {

                    trasladoComprobante = new Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado();

                    trasladoComprobante.setBase(Optional.ofNullable(traslado.getBase()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto aplica Impuestos, el valor Base es requerido y deberá ser mayor o igual a 0")));

                    trasladoComprobante.setImpuesto(Optional.ofNullable(traslado.getImpuesto()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto aplica Impuestos, el valor Impuesto es requerido y acorde al catalogo del SAT")));

                    trasladoComprobante.setTipoFactor(Optional.ofNullable(traslado.getTipoFactor()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto aplica Impuestos, el valor TipoFactor es requerido y acorde al catálogo del SAT")));


                    if (trasladoComprobante.getTipoFactor().equals(FACTOR_TASA) || trasladoComprobante.getTipoFactor().equals(FACTOR_CUOTA)) {

                        if (traslado.getTasaoCuota() == null) {
                            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + "Si un concepto aplica Impuestos, el valor TasaOCuota es requerido cuando el TipoFactor es Tasa o Cuota y deberá ser correspondiente a las reglas de validación del catalogo TasaOCuota del SAT");
                        }

                        trasladoComprobante.setTasaOCuota(Utils.validateScaleTasaImpuestoFederal(traslado.getTasaoCuota()));
                        trasladoComprobante.setImporte(traslado.getImporte() != null ? traslado.getImporte() : null);

                    }

                    trasladosComprobante.getTraslado().add(trasladoComprobante);
                }

                impuestosConceptoComprobante.setTraslados(trasladosComprobante);
                concepto.setImpuestos(impuestosConceptoComprobante);
            }

            //================RETENCION==================
            if (conceptoDto.getImpuestos().getRetenciones() != null && !conceptoDto.getImpuestos().getRetenciones().isEmpty()) {

                retencionesComprobante = new Comprobante.Conceptos.Concepto.Impuestos.Retenciones();

                for (CFDI.Conceptos.Retenciones retencion : conceptoDto.getImpuestos().getRetenciones()) {

                    retencionComprobante = new Comprobante.Conceptos.Concepto.Impuestos.Retenciones.Retencion();

                    retencionComprobante.setBase(Optional.ofNullable(retencion.getBase()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto retiene Impuestos, el valor Base es requerido y deberá ser mayor a 0")));

                    retencionComprobante.setImpuesto(Optional.ofNullable(retencion.getImpuesto()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto retiene Impuestos, el valor Impuesto es requerido y acorde al catalogo del SAT")));

                    retencionComprobante.setTipoFactor(Optional.ofNullable(retencion.getTipoFactor()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto retiene Impuestos, el valor TipoFactor es requerido y acorde al catalogo del SAT")));


                    retencionComprobante.setTasaOCuota(Optional.ofNullable(retencion.getTasaoCuota()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto retiene Impuestos, el valor TasaOCuota es requerido y deberá ser correspondiente a las reglas de validación del catalogo TasaOCuota del SAT")));

                    if (retencionComprobante.getTipoFactor().equals(FACTOR_TASA) || retencionComprobante.getTipoFactor().equals(FACTOR_CUOTA)) {

                        retencionComprobante.setTasaOCuota(Utils.validateScaleTasaImpuestoFederal(retencionComprobante.getTasaOCuota()));
                    }

                    retencionComprobante.setImporte(Optional.ofNullable(retencion.getImporte()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Si un concepto retiene Impuestos, el valor Importe es requerido")));

                    retencionesComprobante.getRetencion().add(retencionComprobante);
                }

                impuestosConceptoComprobante.setRetenciones(retencionesComprobante);
                concepto.setImpuestos(impuestosConceptoComprobante);
            }
        }

        return concepto;
    }


    private Comprobante.Conceptos.Concepto procesarParteConcepto(CFDI.Conceptos conceptoDto, Comprobante.Conceptos.Concepto concepto, String claveProducto) throws BusinessException {

        if (conceptoDto.getImpuestos() != null) {
            concepto.setClaveProdServ(Optional.ofNullable(conceptoDto.getClaveProdServ()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La clave de Producto es requerida para cada concepto del comprobante")));

            concepto.setNoIdentificacion(conceptoDto.getNoIdentificacion() != null && !conceptoDto.getNoIdentificacion().trim().isEmpty() ? conceptoDto.getNoIdentificacion().trim() : null);

            concepto.setCantidad(Optional.ofNullable(conceptoDto.getCantidad()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La cantidad de cada concepto del comprobante es requerida y debe ser mayor a 0")));

            concepto.setClaveUnidad(Optional.ofNullable(conceptoDto.getClaveUnidad()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La clave de Unidad de Medida es requerida para cada concepto del comprobante")));

            concepto.setUnidad(conceptoDto.getUnidad() != null ? conceptoDto.getUnidad().trim() : null);

            concepto.setDescripcion(Optional.ofNullable(conceptoDto.getDescripcion()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La descripción de cada concepto del comprobante es requerida")));

            concepto.setValorUnitario(Optional.ofNullable(conceptoDto.getValorUnitario()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Valor Unitario de cada concepto del comprobante es requerido y debe ser mayor a 0 para comprobantes de tipo I,E o N")));

            concepto.setImporte(Optional.ofNullable(conceptoDto.getImporte()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Importe de cada concepto del comprobante es requerido y debe ser mayor a 0 para comprobantes de tipo I,E o N")));

            concepto.setDescuento(conceptoDto.getDescuento() != null ? conceptoDto.getDescuento() : null);

            concepto.setObjetoImp(Optional.ofNullable(conceptoDto.getObjetoImp()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El campo objeto imp de cada concepto del comprobante es requerido")));

        }
        return concepto;
    }
    
    
	/**
	 * Metodo que valida los campos requeridos de informacion aduanera que vienen
	 * dentro del nodo de ventaVehiculos y manda una exception en caso de venir
	 * nulos.
	 * 
	 * @param informacionAduanera que contiene los campos que se validan
	 * @throws BusinessException
	 */
	public void validarCamposRequeridosInformacionAduanera(
			List<com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.TInformacionAduanera> informacionAduanera)
			throws BusinessException {

		if (informacionAduanera != null && !informacionAduanera.isEmpty()) {
			for (com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.TInformacionAduanera informacion : informacionAduanera) {
				if (informacion.getNumero() == null) {
					throw new BusinessException(HttpStatus.CONFLICT,
							"El numero de informacion aduanera en complementos concepto dentro venta vehiculos es requerido.");
				}

				if (informacion.getFecha() == null) {
					throw new BusinessException(HttpStatus.CONFLICT,
							"La fecha de informacion aduanera en complementos concepto dentro de venta vehiculos es requerido.");
				}
			}
		}
	}

	/**
	 * Metodo que valida los campos requeridos de informacion aduanera y manda una
	 * exception en caso de venir nulos.
	 * 
	 * @param informacionAduanera que contiene los campos que se validan
	 * @throws BusinessException
	 */
	public void validarCamposRequeridosInformacionAduaneraPartes(
			List<com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.VentaParte> ventaParte)
			throws BusinessException {

		for (com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.VentaParte venta : ventaParte) {
			if (venta.getInformacionAduanera() != null && !venta.getInformacionAduanera().isEmpty()) {
				for (com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.TInformacionAduanera informacion : venta
						.getInformacionAduanera()) {
					if (informacion.getNumero() == null) {
						throw new BusinessException(HttpStatus.CONFLICT,
								"El numero de informacion aduanera del complemento concepto venta vehiculos dentro de partes es requerido.");
					}

					if (informacion.getFecha() == null) {
						throw new BusinessException(HttpStatus.CONFLICT,
								"La fecha de informacion aduanera del complemento concepto venta vehiculos dentro de partes es requerido.");
					}
				}
			}

		}
	}

	/**
	 * Metodo que valida los campos requeridos de parte de venta vehiculos, enviando
	 * una excepcion si alguno de los campos requeridos es nulo.
	 * 
	 * @param ventaParte en donde vienen los campos a validar
	 * @throws BusinessException
	 */
	public void validarCamposRequeridosParte(
			List<com.nexttech.dto.facto.util.dto.CFDI.Conceptos.ComplementosConcepto.VentaVehiculos.VentaParte> ventaParte)
			throws BusinessException {

		for (VentaParte parte : ventaParte) {

			if (parte.getCantidad() == null) {
				throw new BusinessException(HttpStatus.CONFLICT,
						"EL campo cantidad de parte en venta vehiculos es requerido.");
			}

			if (parte.getDescripcion() == null) {
				throw new BusinessException(HttpStatus.CONFLICT,
						"El campo descripcion de parte en venta vehiculos es requerido.");
			}
		}
	}



}
