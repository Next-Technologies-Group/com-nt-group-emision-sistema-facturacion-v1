package com.ntgroup.emision.sistemafacturacion.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntgroup.emision.sistemafacturacion.dto.CertificadoDTO;
import com.ntgroup.emision.sistemafacturacion.dto.SistemaFacturacionRequest;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas funcionales de SistemaFacturacionService.
 * <p>
 * Tier 1 — Pruebas offline (sin red): validan reglas de negocio y
 * generación de XML+Sello con certificado stub. CertificadoService se
 * mockea para evitar llamada HTTP al API de certificados.
 */
@SpringBootTest
@RunWith(SpringRunner.class)
class SistemaFacturacionServiceTest {

    @Autowired
    SistemaFacturacionService sistemaFacturacionService;

    @Autowired
    ObjectMapper objectMapper;

    /** Evita la llamada HTTP al API de certificados durante pruebas offline. */
    @MockBean
    CertificadoService certificadoService;

    // -----------------------------------------------------------------------
    // Pruebas de validación de entrada (sin necesidad de certificados reales)
    // -----------------------------------------------------------------------

    @Test
    void lanzaExcepcionSiCfdiDtoEsNulo() {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setCertificadoPropio(true);
        request.setCertificado(new CertificadoDTO());
        // cfdiDTO nulo → NullPointerException antes de cualquier validación de negocio
        assertThrows(Exception.class,
                () -> sistemaFacturacionService.getComprobanteSAT40(request));
    }

    @Test
    void lanzaExcepcionSiEmisorEsNulo() throws Exception {
        SistemaFacturacionRequest request = buildRequestBaseConCertStub();
        request.getCfdiDTO().setEmisor(null);
        assertThrows(BusinessException.class,
                () -> sistemaFacturacionService.getComprobanteSAT40(request));
    }

    @Test
    void lanzaExcepcionSiMonedaEsNula() throws Exception {
        SistemaFacturacionRequest request = buildRequestBaseConCertStub();
        request.getCfdiDTO().setMoneda(null);
        assertThrows(BusinessException.class,
                () -> sistemaFacturacionService.getComprobanteSAT40(request));
    }

    @Test
    void lanzaExcepcionSiMonedaEstaVacia() throws Exception {
        SistemaFacturacionRequest request = buildRequestBaseConCertStub();
        request.getCfdiDTO().setMoneda("   ");
        assertThrows(BusinessException.class,
                () -> sistemaFacturacionService.getComprobanteSAT40(request));
    }

    @Test
    void lanzaExcepcionSiReceptorEsNulo() throws Exception {
        SistemaFacturacionRequest request = buildRequestBaseConCertStub();
        request.getCfdiDTO().setReceptor(null);
        assertThrows(BusinessException.class,
                () -> sistemaFacturacionService.getComprobanteSAT40(request));
    }

    // -----------------------------------------------------------------------
    // Prueba de integración completa (requiere red y certificados EKU reales)
    // -----------------------------------------------------------------------

    /**
     * Valida el flujo completo: generación de XML CFDI 4.0, sellado digital con
     * certificados EKU de prueba y timbrado con PAC SAPIEN SW.com.mx.
     * <p>
     * Pre-requisito: conectividad con {@code http://services.test.sw.com.mx} y
     * certificados EKU disponibles en el API de certificados.
     * Para habilitar: configurar {@code api.sapien.token} y
     * {@code api.certificados.url} en application.properties o variables de entorno.
     */
    @Disabled("Test de integración manual; requiere conectividad con PAC SAT y API de certificados")
    @Test
    void generaXmlBase64ConCertificadoEkuYVerificaEstructura() throws Exception {
        SistemaFacturacionRequest request = objectMapper.readValue(
                new File("./src/test/resources/cfdi_eku_ingreso_v4.json"),
                SistemaFacturacionRequest.class);

        String xmlBase64 = sistemaFacturacionService.getComprobanteSAT40(request);

        assertNotNull(xmlBase64, "El resultado no debe ser nulo");
        assertFalse(xmlBase64.isBlank(), "El resultado no debe estar vacío");

        String xml = new String(Base64.getDecoder().decode(xmlBase64), StandardCharsets.UTF_8);
        assertTrue(xml.contains("Version=\"4.0\""),
                "El XML debe declarar Versión 4.0 del CFDI");
        assertTrue(xml.contains("Sello="),
                "El XML debe contener el Sello digital");
        assertTrue(xml.contains("NoCertificado="),
                "El XML debe contener el NoCertificado");
        assertTrue(xml.contains("EKU9003173C9"),
                "El XML debe contener el RFC del emisor EKU de prueba");
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Carga el fixture EKU como base y reemplaza el certificado con un stub offline
     * para que las validaciones de negocio se ejecuten sin llamadas HTTP.
     */
    private SistemaFacturacionRequest buildRequestBaseConCertStub() throws Exception {
        SistemaFacturacionRequest request = objectMapper.readValue(
                new File("./src/test/resources/cfdi_eku_ingreso_v4.json"),
                SistemaFacturacionRequest.class);
        request.setCertificadoPropio(true);
        CertificadoDTO certStub = new CertificadoDTO();
        certStub.setNumero("00000000000000000000");
        request.setCertificado(certStub);
        return request;
    }
}
