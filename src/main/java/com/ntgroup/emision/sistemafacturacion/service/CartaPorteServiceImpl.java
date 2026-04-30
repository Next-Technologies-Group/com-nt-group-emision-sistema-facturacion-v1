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

import com.ntgroup.emision.sistemafacturacion.dto.CartaPorte;
import com.ntgroup.emision.sistemafacturacion.dto.CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP;
import com.ntgroup.emision.sistemafacturacion.utils.DateUtil;
import com.ntgroup.emision.sistemafacturacion.utils.Utils;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.EnumRegimenAduanero;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Optional;

@Service
@Slf4j
public class CartaPorteServiceImpl implements CartaPorteService {

    private static final String VERSION = "3.1";


    @Override
    public CartaPorte getComplemento(CFDI.CartaPorte cartaPorteDTO, String claveProducto) throws BusinessException {

        CartaPorte cartaPorte = new CartaPorte();
        cartaPorte.setVersion(VERSION);

        if (cartaPorteDTO.getUbicaciones() == null || cartaPorteDTO.getUbicaciones().getUbicacion() == null || cartaPorteDTO.getUbicaciones().getUbicacion().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | Las Ubicaciones en el complemento de Carta Porte son requeridas");
        }
        cartaPorte.setUbicaciones(new CartaPorte.Ubicaciones());

        //ubicaciones
        for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Ubicaciones.Ubicacion ubicacionDto : cartaPorteDTO.getUbicaciones().getUbicacion()) {

            if (ubicacionDto != null) {
                CartaPorte.Ubicaciones.Ubicacion ubicacion = new CartaPorte.Ubicaciones.Ubicacion();
                if (ubicacionDto.getDomicilio() != null) {
                    ubicacion.setDomicilio(new CartaPorte.Ubicaciones.Ubicacion.Domicilio());
                    ubicacion.getDomicilio().setCalle(ubicacionDto.getDomicilio().getCalle() != null ? ubicacionDto.getDomicilio().getCalle().trim() : null);
                    ubicacion.getDomicilio().setNumeroExterior(ubicacionDto.getDomicilio().getNumeroExterior() != null ? ubicacionDto.getDomicilio().getNumeroExterior().trim() : null);
                    ubicacion.getDomicilio().setNumeroInterior(ubicacionDto.getDomicilio().getNumeroInterior() != null ? ubicacionDto.getDomicilio().getNumeroInterior().trim() : null);
                    ubicacion.getDomicilio().setColonia(ubicacionDto.getDomicilio().getColonia() != null ? ubicacionDto.getDomicilio().getColonia().trim() : null);
                    ubicacion.getDomicilio().setLocalidad(ubicacionDto.getDomicilio().getLocalidad() != null ? ubicacionDto.getDomicilio().getLocalidad().trim() : null);
                    ubicacion.getDomicilio().setReferencia(ubicacionDto.getDomicilio().getReferencia() != null ? ubicacionDto.getDomicilio().getReferencia().trim() : null);
                    ubicacion.getDomicilio().setMunicipio(ubicacionDto.getDomicilio().getMunicipio() != null ? ubicacionDto.getDomicilio().getMunicipio().trim() : null);
                    ubicacion.getDomicilio().setEstado(ubicacionDto.getDomicilio().getEstado() != null ? ubicacionDto.getDomicilio().getEstado().trim() : null);

                    ubicacion.getDomicilio().setPais(ubicacionDto.getDomicilio().getPais() != null ? ubicacionDto.getDomicilio().getPais().trim() : null);

                    ubicacion.getDomicilio().setCodigoPostal(ubicacionDto.getDomicilio().getCodigoPostal() != null ? ubicacionDto.getDomicilio().getCodigoPostal().trim() : null);

                }

                ubicacion.setTipoUbicacion(ubicacionDto.getTipoUbicacion() != null ? ubicacionDto.getTipoUbicacion().trim() : null);
                ubicacion.setIDUbicacion(ubicacionDto.getIdUbicacion() != null ? ubicacionDto.getIdUbicacion().trim() : null);
                ubicacion.setRFCRemitenteDestinatario(ubicacionDto.getRfcRemitenteDestinatario() != null ? ubicacionDto.getRfcRemitenteDestinatario().trim() : null);
                ubicacion.setNombreRemitenteDestinatario(ubicacionDto.getNombreRemitenteDestinatario() != null ? ubicacionDto.getNombreRemitenteDestinatario().trim() : null);
                ubicacion.setNumRegIdTrib(ubicacionDto.getNumRegIdTrib() != null ? ubicacionDto.getNumRegIdTrib().trim() : null);

                ubicacion.setResidenciaFiscal(ubicacionDto.getResidenciaFiscal() != null ? ubicacionDto.getResidenciaFiscal().trim() : null);

                ubicacion.setNumEstacion(ubicacionDto.getNumEstacion() != null ? ubicacionDto.getNumEstacion().trim() : null);
                ubicacion.setNombreEstacion(ubicacionDto.getNombreEstacion() != null ? ubicacionDto.getNombreEstacion().trim() : null);
                ubicacion.setNavegacionTrafico(ubicacionDto.getNavegacionTrafico() != null ? ubicacionDto.getNavegacionTrafico().trim() : null);
                ubicacion.setFechaHoraSalidaLlegada(ubicacionDto.getFechaHoraSalidaLlegada() != null ? generarFechaFormatoComprobante(ubicacionDto.getFechaHoraSalidaLlegada() , claveProducto) : null);
                ubicacion.setTipoEstacion(ubicacionDto.getTipoEstacion() != null ? ubicacionDto.getTipoEstacion().trim() : null);
                ubicacion.setDistanciaRecorrida(ubicacionDto.getDistanciaRecorrida() != null ? ubicacionDto.getDistanciaRecorrida() : null);

                cartaPorte.getUbicaciones().getUbicacion().add(ubicacion);
            }
        }

        if (cartaPorteDTO.getMercancias() == null || cartaPorteDTO.getMercancias().getMercancia() == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Las Mercancias en el complemento de Carta Porte son requeridas");
        }

        cartaPorte.setMercancias(new CartaPorte.Mercancias());
        CartaPorte.Mercancias.Mercancia mercancia = null;

        for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Mercancia mercanciaDto : cartaPorteDTO.getMercancias().getMercancia()) {

            if (mercanciaDto != null) {
                mercancia = new CartaPorte.Mercancias.Mercancia();

                // if (mercanciaDto.getPedimentos() != null && !mercanciaDto.getPedimentos().isEmpty()) {

                //     CartaPorte.Mercancias.Mercancia.Pedimentos pedimento = null;
                //     for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Mercancia.Pedimentos pedimentoDto : mercanciaDto.getPedimentos()) {

                //         if (pedimentoDto != null) {
                //             pedimento = new CartaPorte.Mercancias.Mercancia.Pedimentos();
                //             pedimento.setPedimento(pedimentoDto.getPedimento().trim());
                //             mercancia.getPedimentos().add(pedimento);
                //         }
                //     }
                // }
                
                if (mercanciaDto.getDocumentacionAduanera() != null && !mercanciaDto.getDocumentacionAduanera().isEmpty()) {

                    CartaPorte.Mercancias.Mercancia.DocumentacionAduanera documentacionAduanera = null;
                    for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Mercancia.DocumentacionAduanera documentacionAduaneraDto : mercanciaDto.getDocumentacionAduanera()) {

                        if (documentacionAduaneraDto != null) {
                            documentacionAduanera = new CartaPorte.Mercancias.Mercancia.DocumentacionAduanera();
                             documentacionAduanera.setTipoDocumento(Optional.ofNullable(documentacionAduaneraDto.getTipoDocumento()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El tipo de documento en Documentación Aduanera de una mercancia del complemento de carta porte es requerido")).trim());

                            documentacionAduanera.setNumPedimento(documentacionAduaneraDto.getNumPedimento() != null ? documentacionAduaneraDto.getNumPedimento().trim() : null);
                            documentacionAduanera.setIdentDocAduanero(documentacionAduaneraDto.getIdentDocAduanero() != null ? documentacionAduaneraDto.getIdentDocAduanero().trim() : null);
                            documentacionAduanera.setRFCImpo(documentacionAduaneraDto.getRfcImpo() != null ? documentacionAduaneraDto.getRfcImpo().trim() : null);
                            
                            mercancia.getDocumentacionAduanera().add(documentacionAduanera);
                        }
                    }
                }

                if (mercanciaDto.getGuiasIdentificacion() != null && !mercanciaDto.getGuiasIdentificacion().isEmpty()) {

                    CartaPorte.Mercancias.Mercancia.GuiasIdentificacion guiasIdentificacion = null;
                    for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Mercancia.GuiasIdentificacion guiasIdentificacionDto : mercanciaDto.getGuiasIdentificacion()) {
                        if (guiasIdentificacionDto != null) {
                            guiasIdentificacion = new CartaPorte.Mercancias.Mercancia.GuiasIdentificacion();
                            guiasIdentificacion.setNumeroGuiaIdentificacion(Optional.ofNullable(guiasIdentificacionDto.getNumeroGuiaIdentificacion()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El número de guía en Guias Identificación de una mercancia del complemento de carta porte es requerido")).trim());

                            guiasIdentificacion.setDescripGuiaIdentificacion(Optional.ofNullable(guiasIdentificacionDto.getDescripGuiaIdentificacion()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La descripción en Guias Identificación de una mercancia del complemento de carta porte es requerido")).trim());

                            guiasIdentificacion.setPesoGuiaIdentificacion(Optional.ofNullable(guiasIdentificacionDto.getPesoGuiaIdentificacion()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El peso de guía en Guias Identificación de una mercancia del complemento de carta porte es requerido")));

                            mercancia.getGuiasIdentificacion().add(guiasIdentificacion);
                        }
                    }
                }

                if (mercanciaDto.getCantidadTransporta() != null && !mercanciaDto.getCantidadTransporta().isEmpty()) {

                    CartaPorte.Mercancias.Mercancia.CantidadTransporta cantidadTransporta = null;

                    for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Mercancia.CantidadTransporta cantidadTransportaDto : mercanciaDto.getCantidadTransporta()) {
                        if (cantidadTransportaDto != null) {
                            cantidadTransporta = new CartaPorte.Mercancias.Mercancia.CantidadTransporta();

                            cantidadTransporta.setCantidad(Optional.ofNullable(cantidadTransportaDto.getCantidad()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La cantidad en Cantidad Transporta de una mercancia del complemento de carta porte es requerido")));

                            cantidadTransporta.setIDOrigen(Optional.ofNullable(cantidadTransportaDto.getIdOrigen()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Id origen en Cantidad Transporta de una mercancia del complemento de carta porte es requerido")).trim());

                            cantidadTransporta.setIDDestino(Optional.ofNullable(cantidadTransportaDto.getIdDestino()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Id destino en Cantidad Transporta de una mercancia del complemento de carta porte es requerido")).trim());

                            cantidadTransporta.setCvesTransporte(cantidadTransportaDto.getCvesTransporte() != null ? cantidadTransportaDto.getCvesTransporte().trim() : null);

                            mercancia.getCantidadTransporta().add(cantidadTransporta);
                        }
                    }

                }

                if (mercanciaDto.getDetalleMercancia() != null) {

                    mercancia.setDetalleMercancia(new CartaPorte.Mercancias.Mercancia.DetalleMercancia());

                    mercancia.getDetalleMercancia().setUnidadPesoMerc(Optional.ofNullable(mercanciaDto.getDetalleMercancia().getUnidadPesoMerc()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La unidad de peso en Detalle Mercancia de una mercancia del complemento de carta porte es requerido")).trim());

                    mercancia.getDetalleMercancia().setPesoBruto(Optional.ofNullable(mercanciaDto.getDetalleMercancia().getPesoBruto()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El peso bruto en Detalle Mercancia de una mercancia del complemento de carta porte es requerido")));

                    mercancia.getDetalleMercancia().setPesoNeto(Optional.ofNullable(mercanciaDto.getDetalleMercancia().getPesoNeto()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El peso neto en Detalle Mercancia de una mercancia del complemento de carta porte es requerido")));

                    mercancia.getDetalleMercancia().setPesoTara(Optional.ofNullable(mercanciaDto.getDetalleMercancia().getPesoTara()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El peso tara en Detalle Mercancia de una mercancia del complemento de carta porte es requerido")));

                    mercancia.getDetalleMercancia().setNumPiezas(Optional.ofNullable(mercanciaDto.getDetalleMercancia().getNumPiezas()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El numero de piezas en Detalle Mercancia de una mercancia del complemento de carta porte es requerido")));
                }

                mercancia.setBienesTransp(Optional.ofNullable(mercanciaDto.getBienesTransp()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Los bienesTransp en Mercancia del complemento de carta porte es requerido")).trim());

                mercancia.setClaveSTCC(mercanciaDto.getClaveSTCC() != null ? mercanciaDto.getClaveSTCC().trim() : null);

                mercancia.setDescripcion(Optional.ofNullable(mercanciaDto.getDescripcion()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La descripcion en Mercancia del complemento de carta porte es requerido")).trim());

                mercancia.setCantidad(Optional.ofNullable(mercanciaDto.getCantidad()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La cantidad en Mercancia del complemento de carta porte es requerido")));

                mercancia.setClaveUnidad(Optional.ofNullable(mercanciaDto.getClaveUnidad()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La clave unidad en Mercancia del complemento de carta porte es requerido")).trim());

                mercancia.setUnidad(mercanciaDto.getUnidad() != null ? mercanciaDto.getUnidad().trim() : null);

                mercancia.setDimensiones(mercanciaDto.getDimensiones() != null ? mercanciaDto.getDimensiones().trim() : null);

                mercancia.setMaterialPeligroso(mercanciaDto.getMaterialPeligroso() != null ? mercanciaDto.getMaterialPeligroso().trim() : null);

                mercancia.setCveMaterialPeligroso(mercanciaDto.getCveMaterialPeligroso() != null ? mercanciaDto.getCveMaterialPeligroso().trim() : null);

                mercancia.setEmbalaje(mercanciaDto.getEmbalaje() != null ? mercanciaDto.getEmbalaje().trim() : null);

                mercancia.setDescripEmbalaje(mercanciaDto.getDescripEmbalaje() != null ? mercanciaDto.getDescripEmbalaje().trim() : null);

                mercancia.setSectorCOFEPRIS(mercanciaDto.getSectorCOFEPRIS() != null ? mercanciaDto.getSectorCOFEPRIS().trim() : null);
                mercancia.setNombreIngredienteActivo(mercanciaDto.getNombreIngredienteActivo() != null ? mercanciaDto.getNombreIngredienteActivo().trim() : null);
                mercancia.setNomQuimico(mercanciaDto.getNomQuimico() != null ? mercanciaDto.getNomQuimico().trim() : null);
                mercancia.setDenominacionGenericaProd(mercanciaDto.getDenominacionGenericaProd() != null ? mercanciaDto.getDenominacionGenericaProd().trim() : null);
                mercancia.setDenominacionDistintivaProd(mercanciaDto.getDenominacionDistintivaProd() != null ? mercanciaDto.getDenominacionDistintivaProd().trim() : null);
                mercancia.setFabricante(mercanciaDto.getFabricante() != null ? mercanciaDto.getFabricante().trim() : null);
                mercancia.setFechaCaducidad(mercanciaDto.getFechaCaducidad() != null ? DateUtil.dateToxmlCalendar(mercanciaDto.getFechaCaducidad()) : null);
                mercancia.setLoteMedicamento(mercanciaDto.getLoteMedicamento() != null ? mercanciaDto.getLoteMedicamento().trim() : null);
                mercancia.setFormaFarmaceutica(mercanciaDto.getFormaFarmaceutica() != null ? mercanciaDto.getFormaFarmaceutica().trim() : null);
                mercancia.setCondicionesEspTransp(mercanciaDto.getCondicionesEspTransp() != null ? mercanciaDto.getCondicionesEspTransp().trim() : null);
                mercancia.setRegistroSanitarioFolioAutorizacion(mercanciaDto.getRegistroSanitarioFolioAutorizacion() != null ? mercanciaDto.getRegistroSanitarioFolioAutorizacion().trim() : null);
                mercancia.setPermisoImportacion(mercanciaDto.getPermisoImportacion() != null ? mercanciaDto.getPermisoImportacion().trim() : null);
                mercancia.setFolioImpoVUCEM(mercanciaDto.getFolioImpoVUCEM() != null ? mercanciaDto.getFolioImpoVUCEM().trim() : null);
                mercancia.setNumCAS(mercanciaDto.getNumCAS() != null ? mercanciaDto.getNumCAS().trim() : null);
                mercancia.setRazonSocialEmpImp(mercanciaDto.getRazonSocialEmpImp() != null ? mercanciaDto.getRazonSocialEmpImp().trim() : null);
                mercancia.setNumRegSanPlagCOFEPRIS(mercanciaDto.getNumRegSanPlagCOFEPRIS() != null ? mercanciaDto.getNumRegSanPlagCOFEPRIS().trim() : null);
                mercancia.setDatosFabricante(mercanciaDto.getDatosFabricante() != null ? mercanciaDto.getDatosFabricante().trim() : null);
                mercancia.setDatosFormulador(mercanciaDto.getDatosFormulador() != null ? mercanciaDto.getDatosFormulador().trim() : null);
                mercancia.setDatosMaquilador(mercanciaDto.getDatosMaquilador() != null ? mercanciaDto.getDatosMaquilador().trim() : null);
                mercancia.setUsoAutorizado(mercanciaDto.getUsoAutorizado() != null ? mercanciaDto.getUsoAutorizado().trim() : null);
                

                mercancia.setPesoEnKg(Optional.ofNullable(mercanciaDto.getPesoEnKg()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El peso en Kg en Mercancia del complemento de carta porte es requerido")));

                mercancia.setValorMercancia(mercanciaDto.getValorMercancia());

                if (mercanciaDto.getMoneda() != null) {

                    mercancia.setMoneda(mercanciaDto.getMoneda());

                }

                mercancia.setFraccionArancelaria(mercanciaDto.getFraccionArancelaria() != null ? mercanciaDto.getFraccionArancelaria().trim() : null);
                mercancia.setUUIDComercioExt(mercanciaDto.getUuidComercioExt() != null ? mercanciaDto.getUuidComercioExt().trim() : null);
                mercancia.setTipoMateria(mercanciaDto.getTipoMateria() != null ? mercanciaDto.getTipoMateria().trim() : null);
                mercancia.setDescripcionMateria(mercanciaDto.getDescripcionMateria() != null ? mercanciaDto.getDescripcionMateria().trim() : null);
                cartaPorte.getMercancias().getMercancia().add(mercancia);
            }
        }



        if (cartaPorteDTO.getMercancias().getAutotransporte() != null) {

            cartaPorte.getMercancias().setAutotransporte(new CartaPorte.Mercancias.Autotransporte());

            if (cartaPorteDTO.getMercancias().getAutotransporte().getIdentificacionVehicular() == null) {

                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Identificación Vehicular en Autotransporte del Complemento de Carta Porte es requerida");
            }

     
            cartaPorte.getMercancias().getAutotransporte().setIdentificacionVehicular(new CartaPorte.Mercancias.Autotransporte.IdentificacionVehicular());
            try {
                cartaPorte.getMercancias().getAutotransporte().getIdentificacionVehicular()
                        .setConfigVehicular(Optional.ofNullable(cartaPorteDTO.getMercancias().getAutotransporte().getIdentificacionVehicular().getConfigVehicular()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Config Vehicular en Identificación Vehicular en Autotransporte del Complemento de Carta Porte es requerida")).trim());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Config Vehicular en Identificación Vehicular en Autotransporte del Complemento de Carta Port [" + cartaPorteDTO.getMercancias().getAutotransporte().getIdentificacionVehicular().getConfigVehicular() + "] no se encuentra en el catalogo c_ConfigAutotransporte");
            }
            cartaPorte.getMercancias().getAutotransporte().getIdentificacionVehicular()
                    .setPlacaVM(Optional.ofNullable(cartaPorteDTO.getMercancias().getAutotransporte().getIdentificacionVehicular().getPlacaVM()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Placa en Identificación Vehicular en Autotransporte del Complemento de Carta Porte es requerida")).trim());
            
            cartaPorte.getMercancias().getAutotransporte().getIdentificacionVehicular()
                    .setAnioModeloVM(cartaPorteDTO.getMercancias().getAutotransporte().getIdentificacionVehicular().getAnioModeloVM());
        
            cartaPorte.getMercancias().getAutotransporte().getIdentificacionVehicular()
                    .setPesoBrutoVehicular(cartaPorteDTO.getMercancias().getAutotransporte().getIdentificacionVehicular().getPesoBrutoVehicular());

            if (cartaPorteDTO.getMercancias().getAutotransporte().getSeguros() == null) {

                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La información de Seguros en Autotransporte del Complemento de Carta Porte es requerida");
            }




            com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Autotransporte.Seguros segurosDto = cartaPorteDTO.getMercancias().getAutotransporte().getSeguros();
            cartaPorte.getMercancias().getAutotransporte().setSeguros(new CartaPorte.Mercancias.Autotransporte.Seguros());
            cartaPorte.getMercancias().getAutotransporte().getSeguros().setAseguraRespCivil(Optional.ofNullable(segurosDto.getAseguraRespCivil()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La AseguraRespCivil de Seguros en Autotransporte del Complemento de Carta Porte es requerida")).trim());

            cartaPorte.getMercancias().getAutotransporte().getSeguros().setPolizaRespCivil(Optional.ofNullable(segurosDto.getPolizaRespCivil()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La PolizaRespCivil de Seguros en Autotransporte del Complemento de Carta Porte es requerida")).trim());

            cartaPorte.getMercancias().getAutotransporte().getSeguros().setAseguraMedAmbiente(segurosDto.getAseguraMedAmbiente() != null ? segurosDto.getAseguraMedAmbiente().trim() : null);
            cartaPorte.getMercancias().getAutotransporte().getSeguros().setPolizaMedAmbiente(segurosDto.getPolizaMedAmbiente() != null ? segurosDto.getPolizaMedAmbiente().trim() : null);
            cartaPorte.getMercancias().getAutotransporte().getSeguros().setAseguraCarga(segurosDto.getAseguraCarga() != null ? segurosDto.getAseguraCarga().trim() : null);
            cartaPorte.getMercancias().getAutotransporte().getSeguros().setPolizaCarga(segurosDto.getPolizaCarga() != null ? segurosDto.getPolizaCarga().trim() : null);
            cartaPorte.getMercancias().getAutotransporte().getSeguros().setPrimaSeguro(segurosDto.getPrimaSeguro());

            if (cartaPorteDTO.getMercancias().getAutotransporte().getRemolques() != null && cartaPorteDTO.getMercancias().getAutotransporte().getRemolques().getRemolque() != null
                    && !cartaPorteDTO.getMercancias().getAutotransporte().getRemolques().getRemolque().isEmpty()) {

                cartaPorte.getMercancias().getAutotransporte().setRemolques(new CartaPorte.Mercancias.Autotransporte.Remolques());

                CartaPorte.Mercancias.Autotransporte.Remolques.Remolque remolque = null;
                for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.Autotransporte.Remolques.Remolque remolqueDto : cartaPorteDTO.getMercancias().getAutotransporte().getRemolques().getRemolque()) {

                    if (remolqueDto != null) {

                        remolque = new CartaPorte.Mercancias.Autotransporte.Remolques.Remolque();
                        try {
                            remolque.setSubTipoRem(Optional.ofNullable(remolqueDto.getSubTipoRem()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Sub Tipo de Remolque en Autotransporte del Complemento de Carta Porte es requerida")).trim());
                        } catch (IllegalArgumentException e) {
                            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Sub Tipo de Remolque en Autotransporte del Complemento de Carta Porte [" + cartaPorteDTO.getMercancias().getAutotransporte().getPermSCT() + "] no se encuentra en el catalogo c_SubTipoRem");
                        }
                        remolque.setPlaca(Optional.ofNullable(remolqueDto.getPlaca()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Placa de Remolque en Autotransporte del Complemento de Carta Porte es requerida")).trim());
                        cartaPorte.getMercancias().getAutotransporte().getRemolques().getRemolque().add(remolque);
                    }
                }

            }

            try {
                cartaPorte.getMercancias().getAutotransporte().setPermSCT(Optional.ofNullable(cartaPorteDTO.getMercancias().getAutotransporte().getPermSCT()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El PermSCT en Autotransporte del Complemento de Carta Porte es requerida")).trim());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El PermSCT en Autotransporte del Complemento de Carta Porte [" + cartaPorteDTO.getMercancias().getAutotransporte().getPermSCT() + "] no se encuentra en el catalogo c_TipoPermiso");
            }
            cartaPorte.getMercancias().getAutotransporte().setNumPermisoSCT(Optional.ofNullable(cartaPorteDTO.getMercancias().getAutotransporte().getNumPermisoSCT()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Num Permiso SCT en Autotransporte del Complemento de Carta Porte es requerida")).trim());

        }




        if (cartaPorteDTO.getMercancias().getTransporteMaritimo() != null) {

            cartaPorte.getMercancias().setTransporteMaritimo(new CartaPorte.Mercancias.TransporteMaritimo());

            com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteMaritimo transporteMaritimoDto = cartaPorteDTO.getMercancias().getTransporteMaritimo();

            if (transporteMaritimoDto.getContenedor() == null || transporteMaritimoDto.getContenedor().isEmpty()) {

                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La información de Contenedor en Transporte Maritimo del Complemento de Carta Porte es requerida");

            }

            CartaPorte.Mercancias.TransporteMaritimo.Contenedor contenedor = null;
            for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteMaritimo.Contenedor contenedorDto : transporteMaritimoDto.getContenedor()) {

                if (contenedorDto != null) {
                    contenedor = new CartaPorte.Mercancias.TransporteMaritimo.Contenedor();
                    contenedor.setMatriculaContenedor(contenedorDto.getMatriculaContenedor() != null ? contenedorDto.getMatriculaContenedor().trim() : null);

                    try {
                        contenedor.setTipoContenedor(Optional.ofNullable(contenedorDto.getTipoContenedor()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de un Contenedor en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());
                    } catch (IllegalArgumentException e) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de un Contenedor en Transporte Maritimo [" + contenedorDto.getTipoContenedor() + "] no se encuentra en el catalogo c_ContenedorMaritimo");
                    }
                    contenedor.setNumPrecinto(contenedorDto.getNumPrecinto() != null ? contenedorDto.getNumPrecinto().trim() : null);
                    contenedor.setIdCCPRelacionado(contenedorDto.getIdCCPRelacionado() != null ? contenedorDto.getIdCCPRelacionado().trim() : null);
                    contenedor.setPlacaVMCCP(contenedorDto.getPlacaVMCCP() != null ? contenedorDto.getPlacaVMCCP().trim() : null);
                    contenedor.setFechaCertificacionCCP(contenedorDto.getFechaCertificacionCCP() != null ?  DateUtil.dateToXMLFormat(contenedorDto.getFechaCertificacionCCP()) : null);
                    
                    //com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteMaritimo.RemolquesCCP remolquesCCPDto = cartaPorteDTO.getMercancias().getTransporteMaritimo().getRemolquesCCP();

                    if (contenedorDto.getRemolquesCCP() != null && contenedorDto.getRemolquesCCP().getRemolqueCCP() != null) {
                        // Initialize a new RemolquesCCP object
                        CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP remolquesCCP = new CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP();
                        
                        
                                     // Iterate over each remolqueDto
                        for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteMaritimo.RemolquesCCP.RemolqueCCP remolqueDto : contenedorDto.getRemolquesCCP().getRemolqueCCP()) {
                            // Create a new RemolqueCCP object
                            CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP.RemolqueCCP remolqueCCP = new CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP.RemolqueCCP();
                            
                            // Set SubTipoRemCCP with validation
                            remolqueCCP.setSubTipoRemCCP(Optional.ofNullable(remolqueDto.getSubTipoRemCCP())
                                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Sub Tipo de Remolque CCP en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());
                            
                            // Set PlacaCCP with validation
                            remolqueCCP.setPlacaCCP(Optional.ofNullable(remolqueDto.getPlacaCCP())
                                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Placa de Remolque CCP en Transporte Maritimo del Complemento de Carta Porte es requerida")).trim());
                            
                            // Add remolqueCCP to remolquesCCP collection
                            remolquesCCP.getRemolqueCCP().add(remolqueCCP);
                        }
                        
                        // Set remolquesCCP to contenedor
                        contenedor.setRemolquesCCP(remolquesCCP);
                    }


                    
                    cartaPorte.getMercancias().getTransporteMaritimo().getContenedor().add(contenedor);

                }
            }

            try {
                cartaPorte.getMercancias().getTransporteMaritimo().setPermSCT(transporteMaritimoDto.getPermSCT() != null && !transporteMaritimoDto.getPermSCT().trim().isEmpty()
                        ? transporteMaritimoDto.getPermSCT().trim() : null);
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El permisoSCT en Transporte Maritimo [" + transporteMaritimoDto.getPermSCT().trim() + "] no se encuentra en el catalogo c_TipoPermiso");
            }
            cartaPorte.getMercancias().getTransporteMaritimo().setNumPermisoSCT(transporteMaritimoDto.getNumPermisoSCT() != null && !transporteMaritimoDto.getNumPermisoSCT().trim().isEmpty()
                    ? transporteMaritimoDto.getNumPermisoSCT().trim() : null);

            cartaPorte.getMercancias().getTransporteMaritimo().setNombreAseg(transporteMaritimoDto.getNombreAseg() != null && !transporteMaritimoDto.getNombreAseg().trim().isEmpty()
                    ? transporteMaritimoDto.getNombreAseg().trim() : null);

            cartaPorte.getMercancias().getTransporteMaritimo().setNumPolizaSeguro(transporteMaritimoDto.getNumPolizaSeguro() != null && !transporteMaritimoDto.getNumPolizaSeguro().trim().isEmpty()
                    ? transporteMaritimoDto.getNumPolizaSeguro().trim() : null);
            try {
                cartaPorte.getMercancias().getTransporteMaritimo().setTipoEmbarcacion(Optional.ofNullable(transporteMaritimoDto.getTipoEmbarcacion()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de un Embarcacion en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de un Embarcacion en Transporte Maritimo del Complemento de Carta Porte [" + transporteMaritimoDto.getTipoEmbarcacion() + "] no se encuentra en el catalogo c_ConfigMaritima");
            }
            cartaPorte.getMercancias().getTransporteMaritimo().setMatricula(Optional.ofNullable(transporteMaritimoDto.getMatricula()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Matricula en Transporte Maritimo del Complemento de Carta Porte es requerida")).trim());

            cartaPorte.getMercancias().getTransporteMaritimo().setNumeroOMI(Optional.ofNullable(transporteMaritimoDto.getNumeroOMI()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Numero OMI en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteMaritimo().setAnioEmbarcacion(transporteMaritimoDto.getAnioEmbarcacion());

            cartaPorte.getMercancias().getTransporteMaritimo().setNombreEmbarc(transporteMaritimoDto.getNombreEmbarc() != null && !transporteMaritimoDto.getNombreEmbarc().trim().isEmpty()
                    ? transporteMaritimoDto.getNombreEmbarc().trim() : null);

            try {
                cartaPorte.getMercancias().getTransporteMaritimo().setNacionalidadEmbarc(Optional.ofNullable(transporteMaritimoDto.getNacionalidadEmbarc()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Nacionalidad Embarcacion en Transporte Maritimo del Complemento de Carta Porte es requerida")).trim());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Nacionalidad Embarcacion en Transporte Maritimo del Complemento de Carta Porte [" + transporteMaritimoDto.getNacionalidadEmbarc() + "] no se encuentra en el catalogo c_Pais");
            }
            cartaPorte.getMercancias().getTransporteMaritimo().setUnidadesDeArqBruto(Optional.ofNullable(transporteMaritimoDto.getUnidadesDeArqBruto()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " Las Unidades de Arq Bruto en Transporte Maritimo del Complemento de Carta Porte es requerida")));

            try {
                cartaPorte.getMercancias().getTransporteMaritimo().setTipoCarga(Optional.ofNullable(transporteMaritimoDto.getTipoCarga()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo Carga en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo Carga en Transporte Maritimo del Complemento de Carta Porte [" + transporteMaritimoDto.getTipoCarga() + "] no se encuentra en el catalogo c_ClaveTipoCarga");
            }
        //     cartaPorte.getMercancias().getTransporteMaritimo().setNumCertITC(Optional.ofNullable(transporteMaritimoDto.getNumCertITC()).orElseThrow(
        //             () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Num Cert ITC en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteMaritimo().setEslora(transporteMaritimoDto.getEslora());

            cartaPorte.getMercancias().getTransporteMaritimo().setManga(transporteMaritimoDto.getManga());

            cartaPorte.getMercancias().getTransporteMaritimo().setCalado(transporteMaritimoDto.getCalado());

            cartaPorte.getMercancias().getTransporteMaritimo().setPuntal(transporteMaritimoDto.getPuntal());

            cartaPorte.getMercancias().getTransporteMaritimo().setLineaNaviera(transporteMaritimoDto.getLineaNaviera() != null && !transporteMaritimoDto.getLineaNaviera().trim().isEmpty()
                    ? transporteMaritimoDto.getLineaNaviera().trim() : null);

            cartaPorte.getMercancias().getTransporteMaritimo().setNombreAgenteNaviero(Optional.ofNullable(transporteMaritimoDto.getNombreAgenteNaviero()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Nombre Agente Naviero en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());

            try {
                cartaPorte.getMercancias().getTransporteMaritimo().setNumAutorizacionNaviero(Optional.ofNullable(transporteMaritimoDto.getNumAutorizacionNaviero()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Num Autorizacion Naviero en Transporte Maritimo del Complemento de Carta Porte es requerido")).trim());
            } catch (IllegalArgumentException e) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Num Autorizacion Naviero en Transporte Maritimo del Complemento de Carta Porte[" + transporteMaritimoDto.getNumAutorizacionNaviero() + "] no se encuentra en el catalogo c_NumAutorizacionNaviero");
            }
            cartaPorte.getMercancias().getTransporteMaritimo().setNumViaje(transporteMaritimoDto.getNumViaje() != null && !transporteMaritimoDto.getNumViaje().trim().isEmpty()
                    ? transporteMaritimoDto.getNumViaje().trim() : null);

            cartaPorte.getMercancias().getTransporteMaritimo().setNumConocEmbarc(transporteMaritimoDto.getNumConocEmbarc() != null && !transporteMaritimoDto.getNumConocEmbarc().trim().isEmpty()
                    ? transporteMaritimoDto.getNumConocEmbarc().trim() : null);
            
        cartaPorte.getMercancias().getTransporteMaritimo().setPermisoTempNavegacion(transporteMaritimoDto.getPermisoTempNavegacion() != null && !transporteMaritimoDto.getPermisoTempNavegacion().trim().isEmpty()
                    ? transporteMaritimoDto.getPermisoTempNavegacion().trim() : null);


            
            
            

                
        }
        



        if (cartaPorteDTO.getMercancias().getTransporteAereo() != null) {

            cartaPorte.getMercancias().setTransporteAereo(new CartaPorte.Mercancias.TransporteAereo());

            com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteAereo transporteAereoDto = cartaPorteDTO.getMercancias().getTransporteAereo();


                cartaPorte.getMercancias().getTransporteAereo().setPermSCT(Optional.ofNullable(transporteAereoDto.getPermSCT()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Permiso SCT en Transporte Aereo de Mercancias del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteAereo().setNumPermisoSCT(Optional.ofNullable(transporteAereoDto.getNumPermisoSCT()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Num Permiso SCT en Transporte Aereo de Mercancias del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteAereo().setMatriculaAeronave(transporteAereoDto.getMatriculaAeronave() != null && !transporteAereoDto.getMatriculaAeronave().trim().isEmpty()
                    ? transporteAereoDto.getMatriculaAeronave().trim() : null);

            cartaPorte.getMercancias().getTransporteAereo().setNombreAseg(transporteAereoDto.getNombreAseg() != null && !transporteAereoDto.getNombreAseg().trim().isEmpty()
                    ? transporteAereoDto.getNombreAseg().trim() : null);

            cartaPorte.getMercancias().getTransporteAereo().setNumPolizaSeguro(transporteAereoDto.getNumPolizaSeguro() != null && !transporteAereoDto.getNumPolizaSeguro().trim().isEmpty()
                    ? transporteAereoDto.getNumPolizaSeguro().trim() : null);

            cartaPorte.getMercancias().getTransporteAereo().setNumeroGuia(Optional.ofNullable(transporteAereoDto.getNumeroGuia()).orElseThrow(
                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Num Guia en Transporte Aereo de Mercancias del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteAereo().setLugarContrato(transporteAereoDto.getLugarContrato() != null && !transporteAereoDto.getLugarContrato().trim().isEmpty()
                    ? transporteAereoDto.getLugarContrato().trim() : null);


                cartaPorte.getMercancias().getTransporteAereo().setCodigoTransportista(Optional.ofNullable(transporteAereoDto.getCodigoTransportista()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Codigo Transportista en Transporte Aereo de Mercancias del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteAereo().setRFCEmbarcador(transporteAereoDto.getRfcEmbarcador() != null && !transporteAereoDto.getRfcEmbarcador().trim().isEmpty()
                    ? transporteAereoDto.getRfcEmbarcador().trim() : null);

            cartaPorte.getMercancias().getTransporteAereo().setNumRegIdTribEmbarc(transporteAereoDto.getNumRegIdTribEmbarc() != null && !transporteAereoDto.getNumRegIdTribEmbarc().trim().isEmpty()
                    ? transporteAereoDto.getNumRegIdTribEmbarc().trim() : null);


                cartaPorte.getMercancias().getTransporteAereo().setResidenciaFiscalEmbarc(transporteAereoDto.getResidenciaFiscalEmbarc() != null
                        && !transporteAereoDto.getResidenciaFiscalEmbarc().trim().isEmpty() ? transporteAereoDto.getResidenciaFiscalEmbarc() : null);

            cartaPorte.getMercancias().getTransporteAereo().setNombreEmbarcador(transporteAereoDto.getNombreEmbarcador() != null && !transporteAereoDto.getNombreEmbarcador().trim().isEmpty()
                    ? transporteAereoDto.getNombreEmbarcador().trim() : null);

        }




        if (cartaPorteDTO.getMercancias().getTransporteFerroviario() != null) {

            cartaPorte.getMercancias().setTransporteFerroviario(new CartaPorte.Mercancias.TransporteFerroviario());
            com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteFerroviario transporteFerroviarioDto = cartaPorteDTO.getMercancias().getTransporteFerroviario();

            if (transporteFerroviarioDto.getDerechosDePaso() != null && !transporteFerroviarioDto.getDerechosDePaso().isEmpty()) {

                CartaPorte.Mercancias.TransporteFerroviario.DerechosDePaso derechosDePaso = null;
                for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteFerroviario.DerechosDePaso derechosDePasoDto : transporteFerroviarioDto.getDerechosDePaso()) {

                    if (derechosDePasoDto != null) {
                        derechosDePaso = new CartaPorte.Mercancias.TransporteFerroviario.DerechosDePaso();

                            derechosDePaso.setTipoDerechoDePaso(Optional.ofNullable(derechosDePasoDto.getTipoDerechoDePaso()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo Derecho de Paso en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());


                        derechosDePaso.setKilometrajePagado(Optional.ofNullable(derechosDePasoDto.getKilometrajePagado()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Kilometraje Pagado en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")));

                        cartaPorte.getMercancias().getTransporteFerroviario().getDerechosDePaso().add(derechosDePaso);
                    }
                }
            }

            if (transporteFerroviarioDto.getCarro() == null || !transporteFerroviarioDto.getCarro().isEmpty()) {

                CartaPorte.Mercancias.TransporteFerroviario.Carro carro = null;
                for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteFerroviario.Carro carroDto : transporteFerroviarioDto.getCarro()) {

                    if (carroDto != null) {
                        carro = new CartaPorte.Mercancias.TransporteFerroviario.Carro();

                        if (carroDto.getContenedor() != null && !carroDto.getContenedor().isEmpty()) {

                            CartaPorte.Mercancias.TransporteFerroviario.Carro.Contenedor contenedor = null;

                            for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.Mercancias.TransporteFerroviario.Contenedor contenedorDto : carroDto.getContenedor()) {

                                if (contenedorDto != null) {
                                    contenedor = new CartaPorte.Mercancias.TransporteFerroviario.Carro.Contenedor();


                                        contenedor.setTipoContenedor(Optional.ofNullable(contenedorDto.getTipoContenedor()).orElseThrow(
                                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de Contenedor  en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());


                                    contenedor.setPesoContenedorVacio(Optional.ofNullable(contenedorDto.getPesoContenedorVacio()).orElseThrow(
                                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Peso contenedor Vacio en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")));

                                    contenedor.setPesoNetoMercancia(Optional.ofNullable(contenedorDto.getPesoNetoMercancia()).orElseThrow(
                                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Peso Neto mercancia en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")));
                                    
                                    
                                    

                                    carro.getContenedor().add(contenedor);

                                }
                            }

                        }


                            carro.setTipoCarro(Optional.ofNullable(carroDto.getTipoCarro()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo Carro en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());


                        carro.setMatriculaCarro(Optional.ofNullable(carroDto.getMatriculaCarro()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Matricula Carro en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());

                        carro.setGuiaCarro(Optional.ofNullable(carroDto.getGuiaCarro()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Guia Carro en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());

                        carro.setToneladasNetasCarro(Optional.ofNullable(carroDto.getToneladasNetasCarro()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Toneladas Carro en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")));

                        cartaPorte.getMercancias().getTransporteFerroviario().getCarro().add(carro);

                    }
                }

            }


                cartaPorte.getMercancias().getTransporteFerroviario().setTipoDeServicio(Optional.ofNullable(transporteFerroviarioDto.getTipoDeServicio()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de Servicio en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());


                cartaPorte.getMercancias().getTransporteFerroviario().setTipoDeTrafico(Optional.ofNullable(transporteFerroviarioDto.getTipoDeTrafico()).orElseThrow(
                        () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo de Trafico en Transporte Ferroviario de Mercancias del Complemento de Carta Porte es requerido")).trim());

            cartaPorte.getMercancias().getTransporteFerroviario().setNombreAseg(transporteFerroviarioDto.getNombreAseg() != null && !transporteFerroviarioDto.getNombreAseg().trim().isEmpty()
                    ? transporteFerroviarioDto.getNombreAseg().trim() : null);

            cartaPorte.getMercancias().getTransporteFerroviario().setNumPolizaSeguro(transporteFerroviarioDto.getNumPolizaSeguro() != null && !transporteFerroviarioDto.getNumPolizaSeguro().trim().isEmpty()
                    ? transporteFerroviarioDto.getNumPolizaSeguro().trim() : null);

        }



       


        cartaPorte.getMercancias().setPesoBrutoTotal(Optional.ofNullable(cartaPorteDTO.getMercancias().getPesoBrutoTotal()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Peso Bruto Total en Mercancias del complemento de carta porte es requerido")));

        cartaPorte.getMercancias().setUnidadPeso(Optional.ofNullable(cartaPorteDTO.getMercancias().getUnidadPeso()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Unidad de Peso en Mercancias del complemento de carta porte es requerido")));

        cartaPorte.getMercancias().setPesoNetoTotal(cartaPorteDTO.getMercancias().getPesoNetoTotal());

        cartaPorte.getMercancias().setNumTotalMercancias(Optional.ofNullable(cartaPorteDTO.getMercancias().getNumTotalMercancias()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Numero Total de Mercancias en Mercancias del complemento de carta porte es requerido")));

        cartaPorte.getMercancias().setCargoPorTasacion(cartaPorteDTO.getMercancias().getCargoPorTasacion());
        
        cartaPorte.getMercancias().setLogisticaInversaRecoleccionDevolucion(cartaPorteDTO.getMercancias().getLogisticaInversaRecoleccionDevolucion() != null && !cartaPorteDTO.getMercancias().getLogisticaInversaRecoleccionDevolucion().trim().isEmpty() ? cartaPorteDTO.getMercancias().getLogisticaInversaRecoleccionDevolucion() : null);

        



        if (cartaPorteDTO.getFiguraTransporte() != null && cartaPorteDTO.getFiguraTransporte().getTiposFigura() != null
                && !cartaPorteDTO.getFiguraTransporte().getTiposFigura().isEmpty()) {

            cartaPorte.setFiguraTransporte(new CartaPorte.FiguraTransporte());
            CartaPorte.FiguraTransporte.TiposFigura tiposFigura = null;
            for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.FiguraTransporte.TiposFigura tiposFiguraDto : cartaPorteDTO.getFiguraTransporte().getTiposFigura()) {

                if (tiposFiguraDto != null) {

                    tiposFigura = new CartaPorte.FiguraTransporte.TiposFigura();
                    if (tiposFiguraDto.getPartesTransporte() != null && tiposFiguraDto.getPartesTransporte() != null && !tiposFiguraDto.getPartesTransporte().isEmpty()) {

                        CartaPorte.FiguraTransporte.TiposFigura.PartesTransporte partesTransporte = null;
                        for (com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.FiguraTransporte.PartesTransporte partesTransporteDto : tiposFiguraDto.getPartesTransporte()) {

                            if (partesTransporteDto != null) {
                                partesTransporte = new CartaPorte.FiguraTransporte.TiposFigura.PartesTransporte();


                                    partesTransporte.setParteTransporte(Optional.ofNullable(partesTransporteDto.getParteTransporte()).orElseThrow(
                                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Parte Transporte en Tipos Figura del Complemento de Carta Porte es requerido")).trim());


                                tiposFigura.getPartesTransporte().add(partesTransporte);
                            }
                        }
                    }

                    if (tiposFiguraDto.getDomicilio() != null) {

                        tiposFigura.setDomicilio(new CartaPorte.FiguraTransporte.TiposFigura.Domicilio());

                        tiposFigura.getDomicilio().setCalle(tiposFiguraDto.getDomicilio().getCalle() != null && !tiposFiguraDto.getDomicilio().getCalle().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getCalle().trim() : null);

                        tiposFigura.getDomicilio().setNumeroExterior(tiposFiguraDto.getDomicilio().getNumeroExterior() != null && !tiposFiguraDto.getDomicilio().getNumeroExterior().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getNumeroExterior().trim() : null);

                        tiposFigura.getDomicilio().setNumeroInterior(tiposFiguraDto.getDomicilio().getNumeroInterior() != null && !tiposFiguraDto.getDomicilio().getNumeroInterior().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getNumeroInterior().trim() : null);

                        tiposFigura.getDomicilio().setColonia(tiposFiguraDto.getDomicilio().getColonia() != null && !tiposFiguraDto.getDomicilio().getColonia().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getColonia().trim() : null);

                        tiposFigura.getDomicilio().setLocalidad(tiposFiguraDto.getDomicilio().getLocalidad() != null && !tiposFiguraDto.getDomicilio().getLocalidad().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getLocalidad().trim() : null);

                        tiposFigura.getDomicilio().setReferencia(tiposFiguraDto.getDomicilio().getReferencia() != null && !tiposFiguraDto.getDomicilio().getReferencia().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getReferencia().trim() : null);

                        tiposFigura.getDomicilio().setMunicipio(tiposFiguraDto.getDomicilio().getMunicipio() != null && !tiposFiguraDto.getDomicilio().getMunicipio().trim().isEmpty()
                                ? tiposFiguraDto.getDomicilio().getMunicipio().trim() : null);

                        tiposFigura.getDomicilio().setEstado(Optional.ofNullable(tiposFiguraDto.getDomicilio().getEstado()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Estado del Domicilio en un Tipos Figura del complemento de carta porte es requerido")).trim());


                            tiposFigura.getDomicilio().setPais(Optional.ofNullable(tiposFiguraDto.getDomicilio().getPais()).orElseThrow(
                                    () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Pais del Domicilio en un Tipos Figura del complemento de carta porte es requerido")).trim());


                        tiposFigura.getDomicilio().setCodigoPostal(Optional.ofNullable(tiposFiguraDto.getDomicilio().getCodigoPostal()).orElseThrow(
                                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El C.P en un Tipos Figura del complemento de carta porte es requerido")).trim());

                    }

                    tiposFigura.setTipoFigura(Optional.ofNullable(tiposFiguraDto.getTipoFigura()).orElseThrow(
                            () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El Tipo Figura en un Tipos Figura del complemento de carta porte es requerido")).trim());

                    tiposFigura.setRFCFigura(tiposFiguraDto.getRfcFigura() != null && !tiposFiguraDto.getRfcFigura().trim().isEmpty()
                            ? tiposFiguraDto.getRfcFigura().trim() : null);

                    tiposFigura.setNumLicencia(tiposFiguraDto.getNumLicencia() != null && !tiposFiguraDto.getNumLicencia().trim().isEmpty()
                            ? tiposFiguraDto.getNumLicencia().trim() : null);

                    tiposFigura.setNombreFigura(tiposFiguraDto.getNombreFigura() != null && !tiposFiguraDto.getNombreFigura().trim().isEmpty()
                            ? tiposFiguraDto.getNombreFigura().trim() : null);

                    tiposFigura.setNumRegIdTribFigura(tiposFiguraDto.getNumRegIdTribFigura() != null && !tiposFiguraDto.getNumRegIdTribFigura().trim().isEmpty()
                            ? tiposFiguraDto.getNumRegIdTribFigura().trim() : null);



                        tiposFigura.setResidenciaFiscalFigura(tiposFiguraDto.getResidenciaFiscalFigura() != null && !tiposFiguraDto.getResidenciaFiscalFigura().trim().isEmpty()
                                ? tiposFiguraDto.getResidenciaFiscalFigura() : null);


                    cartaPorte.getFiguraTransporte().getTiposFigura().add(tiposFigura);

                }

            }

        }

                
        cartaPorte.setIdCCP(Optional.ofNullable(cartaPorteDTO.getIdCCP()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El IdCCP del complemento de carta porte es requerido")).trim());

        cartaPorte.setTranspInternac(Optional.ofNullable(cartaPorteDTO.getTranspInternac()).orElseThrow(
                () -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " El TranspInternac del complemento de carta porte es requerido")).trim());

        cartaPorte.setEntradaSalidaMerc(cartaPorteDTO.getEntradaSalidaMerc() != null && !cartaPorteDTO.getEntradaSalidaMerc().trim().isEmpty() ? cartaPorteDTO.getEntradaSalidaMerc() : null);


        cartaPorte.setPaisOrigenDestino(cartaPorteDTO.getEntradaSalidaMerc() != null && !cartaPorteDTO.getEntradaSalidaMerc().trim().isEmpty() ? cartaPorteDTO.getPaisOrigenDestino() : null);


        cartaPorte.setViaEntradaSalida(cartaPorteDTO.getViaEntradaSalida() != null && !cartaPorteDTO.getViaEntradaSalida().trim().isEmpty() ? cartaPorteDTO.getViaEntradaSalida() : null);

        cartaPorte.setTotalDistRec(cartaPorteDTO.getTotalDistRec());

        //cartaPorte.setRegimenAduanero(cartaPorteDTO.getRegimenAduanero() != null && !cartaPorteDTO.getRegimenAduanero().toString().trim().isEmpty() ? cartaPorteDTO.getRegimenAduanero().toString() : null);
       
        if (cartaPorteDTO.getRegimenAduaneros() != null 
        	    && cartaPorteDTO.getRegimenAduaneros().getRegimenAduaneroCCP() != null
        	    && !cartaPorteDTO.getRegimenAduaneros().getRegimenAduaneroCCP().isEmpty() 
        	    && !cartaPorteDTO.getRegimenAduaneros().toString().trim().isEmpty()) 
        
        {
            cartaPorte.setRegimenesAduaneros(new CartaPorte.RegimenesAduaneros());

            // Obteniendo la instancia de RegimenAduaneros desde cartaPorteDTO
            com.nexttech.dto.facto.util.dto.CFDI.CartaPorte.RegimenAduaneros regimenAduanerosDto = cartaPorteDTO.getRegimenAduaneros();

            // Iterar sobre la lista de regimenAduanerosCCP dentro del objeto RegimenAduaneros
            if (regimenAduanerosDto.getRegimenAduaneroCCP() != null && !regimenAduanerosDto.getRegimenAduaneroCCP().toArray().toString().trim().isEmpty()) {
                for (EnumRegimenAduanero regDto : regimenAduanerosDto.getRegimenAduaneroCCP()) {
                    if (regDto != null) {
                        CartaPorte.RegimenesAduaneros.RegimenAduaneroCCP readuanas = new CartaPorte.RegimenesAduaneros.RegimenAduaneroCCP();
                        String regimenAduanero = regDto.name(); // Assuming EnumRegimenAduanero has a name() method to get the string value
                        
                        if (regimenAduanero == null || regimenAduanero.trim().isEmpty()) {
                            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " La Parte Transporte en Tipos Figura del Complemento de Carta Porte es requerido");
                        }
                        
                        readuanas.setRegimenAduanero(regimenAduanero.trim());                    
                       cartaPorte.getRegimenesAduaneros().getRegimenAduaneroCCP().add(readuanas);
                    }
                }
            }
        } 
        
        
        cartaPorte.setRegistroISTMO(cartaPorteDTO.getRegistroISTMO() != null && !cartaPorteDTO.getRegistroISTMO().trim().isEmpty() ? cartaPorteDTO.getRegistroISTMO() : null);

        cartaPorte.setUbicacionPoloOrigen(cartaPorteDTO.getUbicacionPoloOrigen() != null && !cartaPorteDTO.getUbicacionPoloOrigen().trim().isEmpty() ? cartaPorteDTO.getUbicacionPoloOrigen() : null);

        cartaPorte.setUbicacionPoloDestino(cartaPorteDTO.getUbicacionPoloDestino() != null && !cartaPorteDTO.getUbicacionPoloDestino().trim().isEmpty() ? cartaPorteDTO.getUbicacionPoloDestino() : null);



        return cartaPorte;
    }

    /**
     * Metodo para generar una fecha con el formato que llevan los campos del
     * comprobante
     *
     * @param date, Date con la fecha que se quiere convertir
     * @return fecha en formato XMLGregorianCalendar
     * @throws BusinessException
     */
    private XMLGregorianCalendar generarFechaFormatoComprobante(Date date , String claveProducto) throws BusinessException {
        try {
            GregorianCalendar gregorianCalendar = new GregorianCalendar();
            gregorianCalendar.setTime(date);
            XMLGregorianCalendar fechaXml = DatatypeFactory.newInstance().newXMLGregorianCalendar(gregorianCalendar);
            fechaXml.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
            fechaXml.setMillisecond(DatatypeConstants.FIELD_UNDEFINED);
            return fechaXml;
        } catch (Exception ex) {
            System.out.println(ex);
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " |Ocurrio un error al tratar de generar el formato de fecha de algun campo del comprobante");
        }
    }
}
