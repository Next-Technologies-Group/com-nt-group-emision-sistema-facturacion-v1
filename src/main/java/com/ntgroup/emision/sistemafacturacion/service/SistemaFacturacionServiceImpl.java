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

import com.nexttech.dto.facto.util.enums.EnumTipoCfdi;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntgroup.emision.sistemafacturacion.dto.*;
import com.ntgroup.emision.sistemafacturacion.utils.Constantes;
import com.ntgroup.emision.sistemafacturacion.utils.DateUtil;
import com.ntgroup.emision.sistemafacturacion.utils.Utils;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import com.sun.xml.bind.marshaller.NamespacePrefixMapper;
import com.sun.xml.bind.v2.WellKnownNamespace;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.ssl.PKCS8Key;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
public class SistemaFacturacionServiceImpl implements SistemaFacturacionService {

        private static final String CFDI_VERSION = "4.0";
        private static final String ALGORITHM_SHA256 = "SHA256withRSA";
        private static final String MONEDA_MXN = "MXN";

        @Autowired
        CartaPorteService cartaPorteService;
        @Autowired
        CertificadoService certificadoService;
        @Autowired
        ComercioExteriorService comercioExteriorService;
        @Autowired
        LeyendasFiscalesService leyendasFiscalesService;
        @Autowired
        IneService ineService;
        @Autowired
        PagosService pagosService;
        @Autowired
        ConceptosService conceptosService;
        @Autowired
        ImpuestosService impuestosService;
        @Autowired
        ObjectMapper objectMapper;
        @Autowired
        NominaService nominaService;
        @Autowired
        DonatariasServices donatariasServices;
        @Autowired
    DetallistaService detallistaService;

        public String getComprobanteSAT40(SistemaFacturacionRequest sistemaFacturacionRequest)
                        throws BusinessException, InvocationTargetException, IllegalAccessException {

                try {

                        log.info("Procesando Request [{}]", objectMapper.writeValueAsString(sistemaFacturacionRequest));
                } catch (Exception ex) {
                }
                CFDI cfdiDTO = sistemaFacturacionRequest.getCfdiDTO();
                CertificadoDTO certificadoDTO = null;
                if (sistemaFacturacionRequest.getCertificadoPropio() != null && sistemaFacturacionRequest.getCertificadoPropio()) {

                        certificadoDTO = sistemaFacturacionRequest.getCertificado();
                } else {
                        certificadoDTO = certificadoService
                                        .getCertificadoByKeyName(sistemaFacturacionRequest.getKeyNameCertificado());
                }
                Comprobante comprobante = new Comprobante();

                String[] xmlnsTypes = { Constantes.XMLNS_IMPLOCAL, Constantes.XMLNS_INE, Constantes.XMLNS_PAGO20,
                                Constantes.XMLNS_IEDU, Constantes.XMLNS_DONAT, Constantes.XMLNS_VENTAVEHICULOS,
                                Constantes.XMLNS_CCE20, Constantes.XMLNS_CARTAPORTE31, Constantes.XMLNS_LEYENDASFISC,
                                Constantes.XMLNS_NOMINA12, Constantes.XMLNS_DETALLISTA };
                List<String> xmlnsPrefix = Arrays.stream(xmlnsTypes).map(xmlns -> Utils.getXMLSPrefixByType(xmlns))
                                .collect(Collectors.toList());

                comprobante.setEmisor(getEmisor(cfdiDTO.getEmisor(), sistemaFacturacionRequest.getClaveProducto()));
                comprobante.setReceptor(getReceptor(cfdiDTO.getReceptor(), sistemaFacturacionRequest.getClaveProducto()));
                setHeaderComprobante(cfdiDTO, comprobante, sistemaFacturacionRequest.getClaveProducto(), certificadoDTO);

                if (cfdiDTO.getInformacionGlobal() != null) {
                        comprobante.setInformacionGlobal(
                                        getInformacionGlobal(cfdiDTO.getInformacionGlobal(),
                                                        sistemaFacturacionRequest.getClaveProducto()));
                }

                if (cfdiDTO.getCfdiRelacionados() != null && !cfdiDTO.getCfdiRelacionados().isEmpty()) {
                        comprobante.getCfdiRelacionados()
                                        .addAll(getCfdisRelacionados(cfdiDTO.getCfdiRelacionados(),
                                                        sistemaFacturacionRequest.getClaveProducto()));
                }

                if (cfdiDTO.getImpuestosLocales() != null
                                && (cfdiDTO.getImpuestosLocales().getRetencionesLocales() != null
                                                && !cfdiDTO.getImpuestosLocales().getRetencionesLocales().isEmpty()
                                                || cfdiDTO.getImpuestosLocales().getTrasladoLocales() != null
                                                                && !cfdiDTO.getImpuestosLocales().getTrasladoLocales()
                                                                                .isEmpty())) {
                        if (comprobante.getComplemento() == null) {
                                comprobante.setComplemento(new Comprobante.Complemento());
                        }
                        comprobante.getComplemento().getImpuestosLocales().add(impuestosService
                                        .getImpuestosLocales(cfdiDTO.getImpuestosLocales(),
                                                        sistemaFacturacionRequest.getClaveProducto()));
                        xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_IMPLOCAL));
                }

                if (cfdiDTO.getComplementos() != null) {

                        if (comprobante.getComplemento() == null) {
                                comprobante.setComplemento(new Comprobante.Complemento());
                        }

                        if (cfdiDTO.getComplementos().getDonatarias() != null) {

                                comprobante.getComplemento().setDonatarias(donatariasServices.getComplemento(
                                                cfdiDTO.getComplementos().getDonatarias(),
                                                sistemaFacturacionRequest.getClaveProducto()));
                                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_DONAT));

                        }

                        if (cfdiDTO.getComplementos().getCartaPorte() != null) {
                                comprobante.getComplemento().setCartaPorte(cartaPorteService.getComplemento(
                                                cfdiDTO.getComplementos().getCartaPorte(),
                                                sistemaFacturacionRequest.getClaveProducto()));
                                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_CARTAPORTE31));
                        }
                        if (cfdiDTO.getComplementos().getComercioExterior() != null) {
                                comprobante.getComplemento().setComercioExterior(comercioExteriorService.getComplemento(
                                                cfdiDTO.getComplementos().getComercioExterior(),
                                                sistemaFacturacionRequest.getClaveProducto()));
                                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_CCE20));
                        }

                        if (cfdiDTO.getComplementos().getIne() != null) {
                                comprobante.getComplemento()
                                                .setINE(ineService.getComplemento(cfdiDTO.getComplementos().getIne(),
                                                                sistemaFacturacionRequest.getClaveProducto()));
                                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_INE));
                        }

                        if (cfdiDTO.getComplementos().getLeyendasFiscales() != null) {
                                comprobante.getComplemento().setLeyendasFiscales(leyendasFiscalesService.getComplemento(
                                                cfdiDTO.getComplementos().getLeyendasFiscales(),
                                                sistemaFacturacionRequest.getClaveProducto()));
                                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_LEYENDASFISC));
                        }

                        if (cfdiDTO.getComplementos().getNomina() != null) {
                                comprobante.getComplemento().setNomina(nominaService.getComplementoNomina(
                                                cfdiDTO.getComplementos().getNomina(),
                                                sistemaFacturacionRequest.getClaveProducto()));
                                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_NOMINA12));
                        }

                        // Add complemento pagos
                        if (cfdiDTO.getComplementos().getComplementoPago20() != null) {
                                comprobante.getComplemento().setPagos(
                                                pagosService.getComplemento(
                                                                cfdiDTO.getComplementos().getComplementoPago20(),
                                                                sistemaFacturacionRequest.getClaveProducto()));
                            xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_PAGO20));
            }
            
			/*
			 * Complemento Detallista
			 */
			if (cfdiDTO.getComplementos().getDetallista() != null) {
                comprobante.getComplemento().setDetallista(detallistaService.getComplemento(
                        cfdiDTO.getComplementos().getDetallista(), sistemaFacturacionRequest.getClaveProducto()));
                xmlnsPrefix.remove(Utils.getXMLSPrefixByType(Constantes.XMLNS_DETALLISTA));
            }
                }

                if (Arrays.asList(EnumTipoCfdi.FACTURA, EnumTipoCfdi.NOTA_CREDITO, EnumTipoCfdi.DONATIVO)
                                .contains(cfdiDTO.getTipoCfdi())) {

                        if (cfdiDTO.getConceptos() == null || cfdiDTO.getConceptos().isEmpty()) {
                                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | "
                                                + sistemaFacturacionRequest.getClaveProducto()
                                                + " | La información de los conceptos es requerida con el tipo de CFDI "
                                                + cfdiDTO.getTipoCfdi());
                        }

                }

                if (cfdiDTO.getConceptos() != null) {
                        comprobante.setConceptos(
                                        conceptosService.getConceptos(cfdiDTO, sistemaFacturacionRequest.getClaveProducto(),
                                                        xmlnsPrefix));
                }

                if (cfdiDTO.getImpuestos() != null
                                && (cfdiDTO.getImpuestos().getTraslado() != null
                                                && !cfdiDTO.getImpuestos().getTraslado().isEmpty()
                                                || cfdiDTO.getImpuestos().getRetenciones() != null
                                                                && !cfdiDTO.getImpuestos().getRetenciones()
                                                                                .isEmpty())) {
                        comprobante.setImpuestos(impuestosService.getImpuestos(cfdiDTO.getImpuestos(),
                                        sistemaFacturacionRequest.getClaveProducto()));
                }

                comprobante.setSello(
                                getSelloDigital(comprobante, certificadoDTO, sistemaFacturacionRequest.getClaveProducto()));

                return Base64.getEncoder().encodeToString(getUsePrefixByComprobante(
                                generarXMLComprobante(comprobante, sistemaFacturacionRequest.getClaveProducto()),
                                xmlnsPrefix));

        }

        private byte[] getUsePrefixByComprobante(byte[] byteArrayComprobante, List<String> xmlnsPrefix) {

                try {
                        Document document = DocumentBuilderFactory.newDefaultInstance().newDocumentBuilder()
                                        .parse(new ByteArrayInputStream(byteArrayComprobante));

                        Element rootElement = document.getDocumentElement();
                        NamedNodeMap attributes = rootElement.getAttributes();

                        xmlnsPrefix.forEach(x -> {
                                if (attributes.getNamedItem(x) != null) {
                                        attributes.removeNamedItem(x);
                                }
                        });

                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                        TransformerFactory factory = TransformerFactory.newInstance();
                        Transformer transformer = factory.newTransformer();
                        DOMSource source = new DOMSource(document);
                        StreamResult result = new StreamResult(outputStream);
                        transformer.transform(source, result);
                        return outputStream.toByteArray();

                } catch (Exception e) {
                        log.error("Ocurrio un error al tratar de modificar los name space utilizados por el comprobante ",
                                        e);
                }

                return byteArrayComprobante;

        }

        private void setHeaderComprobante(CFDI cfdiDTO, Comprobante comprobante, String claveProducto,
                        CertificadoDTO certificadoDTO) throws BusinessException {

                comprobante.setVersion(CFDI_VERSION);
                String moneda = Optional.ofNullable(cfdiDTO.getMoneda())
                                .filter(m -> !m.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | "
                                                + claveProducto + " | La información de la Moneda es requerida"))
                                .trim();
                // NOTA: Los valores monetarios deben enviarse con máximo 2 decimales en el CFDI JSON.
                comprobante.setMoneda(moneda);

                comprobante.setFecha(Optional.ofNullable(cfdiDTO.getFecha()).map(DateUtil::dateToXMLFormat)
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | "
                                                + claveProducto + " | La información de la Fecha es requerida")));

                comprobante.setSerie(
                                cfdiDTO.getSerie() != null && !cfdiDTO.getSerie().trim().isEmpty()
                                                ? cfdiDTO.getSerie().trim()
                                                : null);
                comprobante.setFolio(
                                cfdiDTO.getFolio() != null && !cfdiDTO.getFolio().trim().isEmpty()
                                                ? cfdiDTO.getFolio().trim()
                                                : null);
                comprobante.setFormaPago(cfdiDTO.getFormaPago() != null && !cfdiDTO.getFormaPago().trim().isEmpty()
                                ? cfdiDTO.getFormaPago().trim()
                                : null);
                comprobante.setMetodoPago(cfdiDTO.getMetodoPago() != null && !cfdiDTO.getMetodoPago().trim().isEmpty()
                                ? cfdiDTO.getMetodoPago().trim()
                                : null);
                comprobante.setCondicionesDePago(
                                cfdiDTO.getCondicionesDePago() != null
                                                && !cfdiDTO.getCondicionesDePago().trim().isEmpty()
                                                                ? cfdiDTO.getCondicionesDePago().trim()
                                                                : null);

                comprobante.setTipoDeComprobante(Utils.getTipoComprobante(Optional.ofNullable(cfdiDTO.getTipoCfdi())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | "
                                                + claveProducto + " | El Tipo de CFDI es requerido")))
                                .value());

                comprobante.setExportacion(Optional.ofNullable(cfdiDTO.getExportacion())
                                .filter(e -> !e.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | "
                                                + claveProducto + " | La información de Exportación es requerida")));

                comprobante.setLugarExpedicion(Optional.ofNullable(cfdiDTO.getLugarExpedicion())
                                .filter(e -> !e.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "NT | "
                                                + claveProducto
                                                + " | La información del Lugar de Expedición es requerida")));

                comprobante.setConfirmacion(
                                cfdiDTO.getConfirmacion() != null && !cfdiDTO.getConfirmacion().trim().isEmpty()
                                                ? cfdiDTO.getConfirmacion().trim()
                                                : null);
                comprobante
                                .setTipoCambio(cfdiDTO.getTipoCambio() != null
                                                && cfdiDTO.getTipoCambio().compareTo(BigDecimal.ZERO) > 0
                                                && !cfdiDTO.getMoneda().equals(MONEDA_MXN) ? cfdiDTO.getTipoCambio()
                                                                : null);

                if (comprobante.getTipoDeComprobante().equals(CTipoDeComprobante.I.value())
                                || comprobante.getTipoDeComprobante().equals(CTipoDeComprobante.E.value())
                                || comprobante.getTipoDeComprobante().equals(CTipoDeComprobante.N.value())) {

                        comprobante.setSubTotal(Optional.ofNullable(cfdiDTO.getSubTotal())
                                        .map(s -> s.setScale(2, RoundingMode.DOWN))
                                        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                        "El Subtotal es requerido")));

                        comprobante.setTotal(Optional.ofNullable(cfdiDTO.getTotal())
                                        .map(s -> s.setScale(2, RoundingMode.DOWN))
                                        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                        "El Total es requerido")));

                        if (cfdiDTO.getDescuento() != null && cfdiDTO.getDescuento().compareTo(BigDecimal.ZERO) > 0) {
                                comprobante.setDescuento(
                                                cfdiDTO.getDescuento().setScale(2,
                                                                RoundingMode.DOWN));
                        }

                } else {

                        comprobante.setSubTotal(BigDecimal.ZERO);
                        comprobante.setTotal(BigDecimal.ZERO);
                }

                comprobante.setNoCertificado(certificadoDTO.getNumero());
                comprobante.setCertificado(certificadoService.createCertificadoToBase64(certificadoDTO.getFileCer()));
        }

        private Comprobante.Emisor getEmisor(CFDI.Emisor emisorDTO, String claveProducto) throws BusinessException {

                if (emisorDTO == null) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST,
                                        "NT | " + claveProducto + " | La información del Emisor es requerida");
                }

                Comprobante.Emisor emisor = new Comprobante.Emisor();
                emisor.setRfc(Optional.ofNullable(emisorDTO.getRfc())
                                .filter(e -> !e.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información del RFC Emisor es requerida",
                                                "Emisor enviado " + emisorDTO.toString())));

                emisor.setNombre(Optional.ofNullable(emisorDTO.getNombre())
                                .filter(e -> !e.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información del Nombre Emisor es requerida",
                                                "Emisor enviado " + emisorDTO.toString())));

                emisor.setRegimenFiscal(Optional.ofNullable(emisorDTO.getRegimenFiscal())
                                .filter(e -> !e.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información del Regimen Fiscal Emisor es requerida",
                                                "Emisor enviado " + emisorDTO.toString())));

                emisor.setFacAtrAdquirente(
                                !Optional.ofNullable(emisorDTO.getFacAtrAdquirente()).orElse(Strings.EMPTY).trim()
                                                .isEmpty()
                                                                ? emisorDTO.getFacAtrAdquirente()
                                                                : null);

                return emisor;

        }

        private List<Comprobante.CfdiRelacionados> getCfdisRelacionados(List<CFDI.Relacionados> cfdiRelacionadosDTO,
                        String claveProducto) throws BusinessException {

                List<Comprobante.CfdiRelacionados> cfdiRelacionados = new ArrayList<>();
                Comprobante.CfdiRelacionados relacionado = null;
                for (CFDI.Relacionados relacionadoDTO : cfdiRelacionadosDTO) {

                        relacionado = new Comprobante.CfdiRelacionados();
                        relacionado.setTipoRelacion(
                                        Optional.ofNullable(relacionadoDTO.getTipoRelacion())
                                                        .filter(s -> !s.trim().isEmpty())
                                                        .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                                        "NT | " + claveProducto
                                                                                        + " | La información del Tipo de Relación en CFDIs Relacionado es requerida")));

                        if (relacionadoDTO.getUuid() == null || relacionadoDTO.getUuid().isEmpty()) {
                                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
                                                + " | La información del Tipo de Relación en CFDIs Relacionado es requerida");
                        }

                        for (String uuid : relacionadoDTO.getUuid()) {

                                Comprobante.CfdiRelacionados.CfdiRelacionado uuidRelacionado = new Comprobante.CfdiRelacionados.CfdiRelacionado();
                                uuidRelacionado.setUUID(uuid);
                                relacionado.getCfdiRelacionado().add(uuidRelacionado);
                        }

                        cfdiRelacionados.add(relacionado);
                }

                return cfdiRelacionados;
        }

        private Comprobante.Receptor getReceptor(CFDI.Receptor receptorDTO, String claveProducto)
                        throws BusinessException {

                if (receptorDTO == null) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST,
                                        "NT | " + claveProducto + " | Las información del Receptor es requerida");
                }

                Comprobante.Receptor receptor = new Comprobante.Receptor();

                receptor.setRfc(Optional.ofNullable(receptorDTO.getRfc())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información RFC del Receptor es requerida",
                                                "Receptor enviado " + receptorDTO.toString()))
                                .trim());

                receptor.setNombre(Optional.ofNullable(receptorDTO.getNombre())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información Nombre del Receptor es requerida",
                                                "Receptor enviado " + receptorDTO.toString()))
                                .trim());

                receptor.setDomicilioFiscalReceptor(Optional.ofNullable(receptorDTO.getDomicilioFiscal())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información Domicilio Fiscal del Receptor es requerida",
                                                "Receptor enviado " + receptorDTO.toString()))
                                .trim());

                receptor.setRegimenFiscalReceptor(Optional.ofNullable(receptorDTO.getRegimenFiscal())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información Regimen Fiscal del Receptor es requerida",
                                                "Receptor enviado " + receptorDTO.toString()))
                                .trim());

                receptor.setUsoCFDI(Optional.ofNullable(receptorDTO.getUsoCFDI())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información Uso de CFDI del Receptor es requerida",
                                                "Receptor enviado " + receptorDTO.toString()))
                                .trim());

                String residenciaFiscal = Optional.ofNullable(receptorDTO.getResidenciaFiscal()).orElse(Strings.EMPTY)
                                .trim();
                receptor.setResidenciaFiscal(!residenciaFiscal.isEmpty() ? residenciaFiscal : null);

                String numRegIdTrib = Optional.ofNullable(receptorDTO.getNumRegIdTrib()).orElse(Strings.EMPTY).trim();
                receptor.setNumRegIdTrib(!numRegIdTrib.isEmpty() ? numRegIdTrib : null);

                return receptor;

        }

        private Comprobante.InformacionGlobal getInformacionGlobal(CFDI.InformacionGlobal informacionGlobalDTO,
                        String claveProducto) throws BusinessException {

                Comprobante.InformacionGlobal informacionGlobal = new Comprobante.InformacionGlobal();
                informacionGlobal.setAño((short) informacionGlobalDTO.getAnio());
                informacionGlobal.setMeses(Optional.ofNullable(informacionGlobalDTO.getMeses())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información Meses de la Información Global es requerida",
                                                "Información Global enviada " + informacionGlobalDTO.toString())));

                informacionGlobal.setPeriodicidad(Optional.ofNullable(informacionGlobalDTO.getPeriodicidad())
                                .filter(r -> !r.trim().isEmpty())
                                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                                                "NT | " + claveProducto
                                                                + " | La información Periodicidad de la Información Global es requerida",
                                                "Información Global enviada " + informacionGlobalDTO.toString())));

                return informacionGlobal;
        }

        private String getSelloDigital(Comprobante comprobante, CertificadoDTO certificadoDTO, String claveProducto)
                        throws BusinessException {

                try {

                        InputStream keyCertificado = keyCertificado = new ByteArrayInputStream(
                                        certificadoDTO.getFileKey());
                        PKCS8Key pkcs8Key = new PKCS8Key(keyCertificado, certificadoDTO.getPassword().toCharArray());
                        PrivateKey privateKey = pkcs8Key.getPrivateKey();
                        Signature firma = Signature.getInstance(ALGORITHM_SHA256);
                        firma.initSign(privateKey);

                        String cadenaOriginal = getCadenaOriginal(comprobante, claveProducto);
                        log.info("Cadena Original Resultante [{}]", cadenaOriginal);
                        firma.update(cadenaOriginal.getBytes(StandardCharsets.UTF_8));

                        return Base64.getEncoder().encodeToString(firma.sign());

                } catch (GeneralSecurityException | IOException | TransformerException ex) {

                        throw new BusinessException(HttpStatus.CONFLICT,
                                        "NT | " + claveProducto + " Ocurrio un error al generar el sello digital ",
                                        ex.toString());
                }
        }

        private String getCadenaOriginal(Comprobante comprobante, String claveProducto)
                        throws TransformerException, BusinessException {

                StreamSource streamSource = new StreamSource(
                                getClass().getClassLoader().getResourceAsStream("xslt/cfdi40/cadenaoriginal.xslt"));
                Transformer transformer = TransformerFactory.newInstance().newTransformer(streamSource);

                StringWriter outWriter = new StringWriter();
                StreamResult result = new StreamResult(outWriter);
                StreamSource streamComprobante = new StreamSource(
                                new ByteArrayInputStream(generarXMLComprobante(comprobante, claveProducto)));
                transformer.transform(streamComprobante, result);
                StringBuffer buffer = outWriter.getBuffer();
                return buffer.toString().trim();

        }

        public byte[] generarXMLComprobante(Comprobante comprobante, String claveProducto) throws BusinessException {

                try {

                        Marshaller marshaller;
                        JAXBContext jaxBContext = JAXBContext.newInstance(Comprobante.class);
                        marshaller = jaxBContext.createMarshaller();
                        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

                        final boolean impuestoLocales = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getImpuestosLocales() != null
                                        && !comprobante.getComplemento().getImpuestosLocales().isEmpty();
                        final boolean complIne = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getINE() != null;
                        final boolean complPago = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getPagos() != null;
                        final boolean complDetallista = comprobante.getComplemento() != null 
                                        && comprobante.getComplemento().getDetallista() != null;
                        final boolean complDonatarias = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getDonatarias() != null;
                        final boolean complComercioExterior = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getComercioExterior() != null;

                        final boolean complCartaPorte = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getCartaPorte() != null;
                        final boolean leyendasFiscales = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getLeyendasFiscales() != null;

                        final boolean complIedu = comprobante.getConceptos() != null
                                        && !comprobante.getConceptos().getConcepto().stream()
                                                        .filter(c -> c.getComplementoConcepto() != null
                                                                        && c.getComplementoConcepto()
                                                                                        .getInstEducativas() != null)
                                                        .collect(Collectors.toList()).isEmpty();
                        final boolean complVentaVehiculos = comprobante.getConceptos() != null
                                        && !comprobante.getConceptos().getConcepto().stream()
                                                        .filter(c -> c.getComplementoConcepto() != null
                                                                        && c.getComplementoConcepto()
                                                                                        .getVentaVehiculos() != null)
                                                        .collect(Collectors.toList()).isEmpty();
                        final boolean complNomina = comprobante.getComplemento() != null
                                        && comprobante.getComplemento().getNomina() != null;

                        marshaller.setProperty("com.sun.xml.bind.namespacePrefixMapper", new NamespacePrefixMapper() {

                                @Override
                                public String[] getPreDeclaredNamespaceUris() {
                                        return new String[] { WellKnownNamespace.XML_SCHEMA_INSTANCE };
                                }

                                @Override
                                public String getPreferredPrefix(String nameSpaceUri, String suggestion,
                                                boolean requiredPrefix) {
                                        switch (nameSpaceUri.trim()) {
                                                case WellKnownNamespace.XML_SCHEMA_INSTANCE:
                                                        return "xsi";
                                                case WellKnownNamespace.XML_MIME_URI:
                                                        return "xmime";
                                                case "http://www.sat.gob.mx/implocal":
                                                        return Constantes.XMLNS_IMPLOCAL;
                                                case "http://www.sat.gob.mx/cfd/4":
                                                        return "cfdi";
                                                case "http://www.sat.gob.mx/ine":
                                                        return Constantes.XMLNS_INE;
                                                case "http://www.sat.gob.mx/Pagos20":
                                                        return Constantes.XMLNS_PAGO20;
                                                case "http://www.sat.gob.mx/iedu":
                                                        return Constantes.XMLNS_IEDU;
                                                case "http://www.sat.gob.mx/detallista":
                                                        return Constantes.XMLNS_DETALLISTA;
                                                case "http://www.sat.gob.mx/donat":
                                                        return Constantes.XMLNS_DONAT;
                                                case "http://www.sat.gob.mx/ComercioExterior20":
                                                        return Constantes.XMLNS_CCE20;
                                                case "http://www.sat.gob.mx/CartaPorte31":
                                                        return Constantes.XMLNS_CARTAPORTE31;
                                                case "http://www.sat.gob.mx/leyendasFiscales":
                                                        return Constantes.XMLNS_LEYENDASFISC;
                                                case "http://www.sat.gob.mx/nomina12":
                                                        return Constantes.XMLNS_NOMINA12;
                                                case "http://www.sat.gob.mx/ventavehiculos":
                                                        return Constantes.XMLNS_VENTAVEHICULOS;
                                                default:
                                                        break;
                                        }
                                        return suggestion;
                                }
                        });

                        StringBuilder schemeLocation = new StringBuilder()
                                        .append("http://www.sat.gob.mx/cfd/4 http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd ");

                        if (comprobante.getComplemento() != null) {

                                if (impuestoLocales) {
                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/implocal http://www.sat.gob.mx/sitio_internet/cfd/implocal/implocal.xsd ");
                                }

                                if (complIne) {

                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/ine http://www.sat.gob.mx/sitio_internet/cfd/ine/ine11.xsd ");
                                }

                                if (complPago) {

                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/Pagos20 http://www.sat.gob.mx/sitio_internet/cfd/Pagos/Pagos20.xsd ");
                                }

                                if (complDetallista) {                                
                                    schemeLocation.append("http://www.sat.gob.mx/detallista http://www.sat.gob.mx/sitio_internet/cfd/detallista/detallista.xsd ");
                                 }

                                if (complDonatarias) {

                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/donat http://www.sat.gob.mx/sitio_internet/cfd/donat/donat11.xsd ");
                                }

                                if (complComercioExterior) {

                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/ComercioExterior20 http://www.sat.gob.mx/sitio_internet/cfd/ComercioExterior20/ComercioExterior20.xsd");
                                }

                                if (complCartaPorte) {

                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/CartaPorte31 http://www.sat.gob.mx/sitio_internet/cfd/CartaPorte/CartaPorte31.xsd");
                                }

                                if (leyendasFiscales) {

                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/leyendasFiscales http://www.sat.gob.mx/sitio_internet/cfd/leyendasFiscales/leyendasFisc.xsd ");

                                }
                                if (complNomina) {
                                        schemeLocation.append(
                                                        "http://www.sat.gob.mx/nomina12 http://www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xsd");
                                }

                        }

                        if (complIedu) {

                                schemeLocation
                                                .append("http://www.sat.gob.mx/iedu http://www.sat.gob.mx/sitio_internet/cfd/iedu/iedu.xsd ");
                        }

                        if (complVentaVehiculos) {

                                schemeLocation.append(
                                                "http://www.sat.gob.mx/ventavehiculos http://www.sat.gob.mx/sitio_internet/cfd/ventavehiculos/ventavehiculos11.xsd");
                        }

                        marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, schemeLocation.toString());

                        marshaller.marshal(comprobante, outputStream);
                        return outputStream.toByteArray();
                } catch (JAXBException ex) {

                        throw new BusinessException(HttpStatus.CONFLICT,
                                        "NT | " + claveProducto + " Ocurrió un error al general el XML SAT ",
                                        "Ocurrio un error al general el XML del SAT agregando los name space "
                                                        + ex.toString());

                }

        }

}
