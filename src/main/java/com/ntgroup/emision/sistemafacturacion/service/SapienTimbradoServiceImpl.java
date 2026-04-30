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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.ntgroup.emision.sistemafacturacion.dto.CertificadoDTO;
import com.ntgroup.emision.sistemafacturacion.dto.DatosHotelPdfDto;
import com.ntgroup.emision.sistemafacturacion.dto.SistemaFacturacionRequest;
import com.ntgroup.emision.sistemafacturacion.dto.SapienErrorResponse;
import com.ntgroup.emision.sistemafacturacion.dto.SapienStampRequest;
import com.ntgroup.emision.sistemafacturacion.dto.SapienStampResponse;
import com.ntgroup.emision.sistemafacturacion.dto.SapienTimbradoResponse;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.log4j.Log4j2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Implementación del servicio de timbrado SAPIEN.
 *
 * <p>Flujo:
 * <ol>
 *   <li>Obtiene el XML firmado (Base64) a través de {@link SistemaFacturacionService}</li>
 *   <li>Decodifica el Base64 para obtener el XML sellado</li>
 *   <li>Envía el XML al endpoint de timbrado del PAC SAPIEN</li>
 *   <li>Genera el PDF con {@link PdfService}</li>
 *   <li>Devuelve {@link SapienTimbradoResponse} con XML timbrado + PDF en Base64</li>
 * </ol>
 */
@Service
@Log4j2
public class SapienTimbradoServiceImpl implements SapienTimbradoService {

    private static final Logger log = LoggerFactory.getLogger(SapienTimbradoServiceImpl.class);

    private static final String STAMP_PATH = "/cfdi33/stamp/json/v4/b64";
    private static final String TFD_NAMESPACE = "http://www.sat.gob.mx/TimbreFiscalDigital";
    private static final String TFD_LOCAL_NAME = "TimbreFiscalDigital";
    private static final String PAC_CODIGO_TIMBRE_PREVIO = "307";

    @Value("${api.sapien.url}")
    private String sapienUrl;

    @Value("${api.sapien.token}")
    private String sapienToken;

    private final SistemaFacturacionService sistemaFacturacionService;
    private final PdfService pdfService;
    private final HotelPdfService hotelPdfService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public SapienTimbradoServiceImpl(SistemaFacturacionService sistemaFacturacionService,
                                     PdfService pdfService,
                                     HotelPdfService hotelPdfService) {
        this(sistemaFacturacionService, pdfService, hotelPdfService, new RestTemplate());
    }

    /**
     * Constructor package-private para pruebas unitarias: permite inyectar un RestTemplate controlado.
     */
    SapienTimbradoServiceImpl(SistemaFacturacionService sistemaFacturacionService,
                              PdfService pdfService,
                              HotelPdfService hotelPdfService,
                              RestTemplate restTemplate) {
        this.sistemaFacturacionService = sistemaFacturacionService;
        this.pdfService = pdfService;
        this.hotelPdfService = hotelPdfService;
        this.restTemplate = restTemplate;
    }
    @Override
    public SapienTimbradoResponse timbrar(SistemaFacturacionRequest request)
            throws BusinessException, InvocationTargetException, IllegalAccessException {

        // 0. Resolver y validar el modo de certificado antes de sellar
        resolverCertificado(request);

        // 1. Generar XML firmado (Base64)
        String xmlBase64 = sistemaFacturacionService.getComprobanteSAT40(request);

        // 2. Decodificar para obtener el XML sellado limpio
        String xmlSellado = new String(Base64.getDecoder().decode(xmlBase64));
        log.debug("XML sellado obtenido, longitud={}", xmlSellado.length());

        // 3. Timbrar con PAC SAPIEN
        SapienStampResponse stamped = enviarAlPac(xmlBase64);

        if (stamped == null || stamped.getData() == null) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY,
                    "El PAC SAPIEN devolvió una respuesta vacía o sin datos de timbrado.");
        }

        String cfdiXml = stamped.getData().getCfdi();
        if (cfdiXml == null || cfdiXml.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_GATEWAY,
                    "El PAC SAPIEN no retornó el XML timbrado. Status: " + stamped.getStatus());
        }
        // 4. Decodificar XML timbrado
        String cfdiXmlDecoded = new String(Base64.getDecoder().decode(cfdiXml), StandardCharsets.UTF_8);

        // 5. Construir respuesta base (sin PDF aún)
        SapienTimbradoResponse response = new SapienTimbradoResponse();
        response.setStatus(stamped.getStatus());
        response.setCfdiXml(cfdiXml);
        response.setCadenaOriginalSAT(stamped.getData().getCadenaOriginalSAT());
        response.setNoCertificadoSAT(stamped.getData().getNoCertificadoSAT());
        response.setSelloSAT(stamped.getData().getSelloSAT());

        // 6. Generar PDF: hotelero si se proporcionan datos del hotel; estándar en caso contrario.
        //    En ambos casos el resultado queda en pdfBase64.
        if (request.getDatosHotelPdf() != null) {
            String formatoPdf = request.getFormatoPdf() != null ? request.getFormatoPdf() : "00";
            String pdfBase64Resultado = null;
            try {
                CFDI cfdiParaPdf = request.getCfdiDTO();

                // Poblar el timbrado con los datos reales del PAC
                com.nexttech.dto.facto.util.dto.CFDI.Timbrado timbrado =
                        new com.nexttech.dto.facto.util.dto.CFDI.Timbrado();
                timbrado.setNumCertificadoSAT(stamped.getData().getNoCertificadoSAT());
                timbrado.setNumeroCertificado(
                        request.getCertificado() != null ? request.getCertificado().getNumero() : null);
                timbrado.setSelloSAT(stamped.getData().getSelloSAT());
                timbrado.setCadenaOriginal(stamped.getData().getCadenaOriginalSAT());
                timbrado.setFechaTimbrado(new java.util.Date());

                // Extraer UUID del XML timbrado
                java.util.regex.Matcher uuidMatcher =
                        java.util.regex.Pattern.compile("UUID=\"([^\"]+)\"")
                                .matcher(cfdiXmlDecoded);
                if (uuidMatcher.find()) {
                    timbrado.setUuid(uuidMatcher.group(1));
                }

                cfdiParaPdf.setTimbrado(timbrado);

                java.io.ByteArrayOutputStream hotelPdfStream = hotelPdfService.generarPdf(
                        cfdiParaPdf, request.getDatosHotelPdf(), formatoPdf);
                if (hotelPdfStream != null) {
                    pdfBase64Resultado = Base64.getEncoder().encodeToString(hotelPdfStream.toByteArray());
                }
            } catch (Exception e) {
                log.error("Error al generar PDF de hotel, se usara PDF estandar como fallback: {}", e.getMessage());
            }
            if (pdfBase64Resultado != null) {
                response.setPdfBase64(pdfBase64Resultado);
            } else {
                // Fallback al PDF estándar si el hotelero falló
                byte[] pdfBytes = pdfService.generarPdf(cfdiXmlDecoded);
                response.setPdfBase64(Base64.getEncoder().encodeToString(pdfBytes));
            }
        } else {
            // Sin datos de hotel: PDF estándar
            byte[] pdfBytes = pdfService.generarPdf(cfdiXmlDecoded);
            response.setPdfBase64(Base64.getEncoder().encodeToString(pdfBytes));
        }

        log.info("CFDI timbrado correctamente. NoCertSAT={}", stamped.getData().getNoCertificadoSAT());
        return response;
    }

    /**
     * Determina el modo de sellado y valida que el request sea coherente.
     *
     * <p>Lógica de autodetección:
     * <ul>
     *   <li>Si {@code certificado.fileCer}, {@code fileCer} y {@code password} son no nulos → se
     *       activa el modo certificado propio automáticamente.</li>
     *   <li>Si {@code certificadoPropio == true}: los campos {@code fileCer}, {@code fileKey},
     *       {@code password} y {@code numero} son obligatorios.</li>
     *   <li>Si {@code certificadoPropio} es {@code false/null}: {@code keyNameCertificado} es
     *       obligatorio.</li>
     * </ul>
     */
    private void resolverCertificado(SistemaFacturacionRequest request) throws BusinessException {
        CertificadoDTO cert = request.getCertificado();

        // Autodetección: si llegan los bytes del certificado, activar modo propio
        if (cert != null
                && cert.getFileCer() != null
                && cert.getFileKey() != null
                && cert.getPassword() != null && !cert.getPassword().isBlank()) {
            request.setCertificadoPropio(true);
            log.info("Se usará el certificado del request para sellar el XML, núm. de certificado [{}]", cert.getNumero());
        }

        if (Boolean.TRUE.equals(request.getCertificadoPropio())) {
            if (cert == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "NT | Modo certificado propio: el campo 'certificado' es requerido.");
            }
            if (cert.getFileCer() == null || cert.getFileCer().length == 0) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "NT | Modo certificado propio: 'certificado.fileCer' es requerido (Base64 del archivo .cer).");
            }
            if (cert.getFileKey() == null || cert.getFileKey().length == 0) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "NT | Modo certificado propio: 'certificado.fileKey' es requerido (Base64 del archivo .key).");
            }
            if (cert.getPassword() == null || cert.getPassword().isBlank()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "NT | Modo certificado propio: 'certificado.password' es requerido.");
            }
            if (cert.getNumero() == null || cert.getNumero().isBlank()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "NT | Modo certificado propio: 'certificado.numero' es requerido (número de serie del certificado).");
            }
        } else {
            if (request.getKeyNameCertificado() == null || request.getKeyNameCertificado().isBlank()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "NT | Debe proveer 'keyNameCertificado' o los datos completos del certificado propio (fileCer, fileKey, password, numero).");
            }
        }
    }

    private SapienStampResponse enviarAlPac(String xmlBase64) {
        String endpoint = sapienUrl + STAMP_PATH;
        log.debug("Enviando solicitud de timbrado a {}", endpoint);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        log.info("Token Sapien: {}", sapienToken);
        headers.setBearerAuth(sapienToken);

        SapienStampRequest body = new SapienStampRequest(xmlBase64);
        HttpEntity<SapienStampRequest> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<SapienStampResponse> resp =
                    restTemplate.postForEntity(endpoint, entity, SapienStampResponse.class);
            return resp.getBody();
        } catch (HttpClientErrorException e) {
            String responseBody = e.getResponseBodyAsString();
            try {
                SapienErrorResponse errorResponse = objectMapper.readValue(responseBody, SapienErrorResponse.class);
                if (errorResponse.getMessage() != null
                        && errorResponse.getMessage().contains(PAC_CODIGO_TIMBRE_PREVIO)
                        && errorResponse.getMessageDetail() != null
                        && !errorResponse.getMessageDetail().isBlank()) {
                    log.warn("Timbre previo (307) detectado por el PAC. Extrayendo XML timbrado para continuar el flujo.");
                    return construirRespuestaDesdeTimbrePrevio(errorResponse.getMessageDetail());
                }
            } catch (IOException parseEx) {
                log.warn("No se pudo parsear el cuerpo de error del PAC SAPIEN como JSON: {}", parseEx.getMessage());
            }
            log.error("Error 4xx al timbrar con PAC SAPIEN: status={}, body={}",
                    e.getStatusCode(), responseBody);
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "Error al timbrar con PAC SAPIEN: " + responseBody);
        } catch (HttpServerErrorException e) {
            log.error("Error 5xx del PAC SAPIEN: status={}, body={}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            throw new BusinessException(HttpStatus.BAD_GATEWAY,
                    "El PAC SAPIEN no está disponible en este momento. Reintente más tarde.");
        }
    }

    /**
     * Construye una {@link SapienStampResponse} a partir de un XML que ya contiene
     * {@code tfd:TimbreFiscalDigital} (escenario de timbre previo, código 307 del PAC).
     *
     * @param xmlConTimbre XML completo con sello SAT incluido (string plano, no Base64)
     * @return respuesta simulada con status {@code "timbre_previo"} y el XML en Base64
     */
    private SapienStampResponse construirRespuestaDesdeTimbrePrevio(String xmlConTimbre) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(
                    new ByteArrayInputStream(xmlConTimbre.getBytes(StandardCharsets.UTF_8)));

            NodeList tfdList = doc.getElementsByTagNameNS(TFD_NAMESPACE, TFD_LOCAL_NAME);
            if (tfdList.getLength() == 0) {
                throw new BusinessException(HttpStatus.BAD_REQUEST,
                        "Timbre previo (307): no se encontró el nodo TimbreFiscalDigital en el XML devuelto por el PAC.");
            }

            Element tfd = (Element) tfdList.item(0);
            String uuid = tfd.getAttribute("UUID");
            String selloSAT = tfd.getAttribute("SelloSAT");
            String noCertificadoSAT = tfd.getAttribute("NoCertificadoSAT");

            log.warn("Timbre previo detectado para UUID: {}", uuid);

            SapienStampResponse.SapienStampData data = new SapienStampResponse.SapienStampData();
            data.setCfdi(Base64.getEncoder().encodeToString(xmlConTimbre.getBytes(StandardCharsets.UTF_8)));
            data.setSelloSAT(selloSAT);
            data.setNoCertificadoSAT(noCertificadoSAT);
            // cadenaOriginalSAT no disponible en el XML de timbre previo

            SapienStampResponse response = new SapienStampResponse();
            response.setStatus("timbre_previo");
            response.setData(data);
            return response;

        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            log.error("Error al procesar el XML de timbre previo del PAC: {}", e.getMessage());
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "No se pudo procesar el XML de timbre previo devuelto por el PAC SAPIEN.");
        }
    }
}
