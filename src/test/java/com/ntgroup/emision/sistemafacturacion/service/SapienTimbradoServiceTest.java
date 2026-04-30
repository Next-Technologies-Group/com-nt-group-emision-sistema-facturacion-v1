package com.ntgroup.emision.sistemafacturacion.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntgroup.emision.sistemafacturacion.dto.CertificadoDTO;
import com.ntgroup.emision.sistemafacturacion.dto.SistemaFacturacionRequest;
import com.ntgroup.emision.sistemafacturacion.dto.SapienStampResponse;
import com.ntgroup.emision.sistemafacturacion.dto.SapienTimbradoResponse;
import com.ntgroup.emision.sistemafacturacion.service.HotelPdfService;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios y de integración del servicio SapienTimbradoService.
 *
 * <p>Los tests de validación de certificado son unitarios (MockitoExtension) y no requieren
 * conectividad. Los tests de integración con el PAC SAPIEN están marcados con @Disabled.
 */
@ExtendWith(MockitoExtension.class)
class SapienTimbradoServiceTest {

    @Mock
    private SistemaFacturacionService sistemaFacturacionService;

    @Mock
    private PdfService pdfService;

    @InjectMocks
    private SapienTimbradoServiceImpl sapienTimbradoService;

    private static final byte[] DUMMY_BYTES = new byte[]{0x01, 0x02};

    // ── Tests de validación de certificado (unitarios) ────────────────────────

    @Test
    void timbrar_certificadoPropio_sinFileCer_lanzaBusinessException400()
            throws InvocationTargetException, IllegalAccessException {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setCertificadoPropio(true);
        CertificadoDTO cert = new CertificadoDTO();
        cert.setFileKey(DUMMY_BYTES);
        cert.setPassword("pass");
        cert.setNumero("00001");
        request.setCertificado(cert);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> sapienTimbradoService.timbrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("fileCer"));
    }

    @Test
    void timbrar_certificadoPropio_sinFileKey_lanzaBusinessException400()
            throws InvocationTargetException, IllegalAccessException {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setCertificadoPropio(true);
        CertificadoDTO cert = new CertificadoDTO();
        cert.setFileCer(DUMMY_BYTES);
        cert.setPassword("pass");
        cert.setNumero("00001");
        request.setCertificado(cert);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> sapienTimbradoService.timbrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("fileKey"));
    }

    @Test
    void timbrar_certificadoPropio_sinPassword_lanzaBusinessException400()
            throws InvocationTargetException, IllegalAccessException {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setCertificadoPropio(true);
        CertificadoDTO cert = new CertificadoDTO();
        cert.setFileCer(DUMMY_BYTES);
        cert.setFileKey(DUMMY_BYTES);
        cert.setNumero("00001");
        request.setCertificado(cert);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> sapienTimbradoService.timbrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("password"));
    }

    @Test
    void timbrar_certificadoPropio_sinNumero_lanzaBusinessException400()
            throws InvocationTargetException, IllegalAccessException {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setCertificadoPropio(true);
        CertificadoDTO cert = new CertificadoDTO();
        cert.setFileCer(DUMMY_BYTES);
        cert.setFileKey(DUMMY_BYTES);
        cert.setPassword("pass");
        request.setCertificado(cert);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> sapienTimbradoService.timbrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("numero"));
    }

    @Test
    void timbrar_sinCertificadoPropio_sinKeyName_lanzaBusinessException400()
            throws InvocationTargetException, IllegalAccessException {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setCertificadoPropio(false);
        // keyNameCertificado nulo

        BusinessException ex = assertThrows(BusinessException.class,
                () -> sapienTimbradoService.timbrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(ex.getMessage().contains("keyNameCertificado"));
    }

    @Test
    void timbrar_autodeteccion_activaCertificadoPropio_cuandoDatosCompletos()
            throws InvocationTargetException, IllegalAccessException {
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        // certificadoPropio no seteado (null)
        CertificadoDTO cert = new CertificadoDTO();
        cert.setFileCer(DUMMY_BYTES);
        cert.setFileKey(DUMMY_BYTES);
        cert.setPassword("pass");
        // numero falta → debe fallar con 400 para confirmar que autodetección sí activó el modo
        request.setCertificado(cert);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> sapienTimbradoService.timbrar(request));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        // Si llegó aquí con error de "numero" significa que la autodetección funcionó
        assertTrue(ex.getMessage().contains("numero"),
                "La autodetección debe haber activado modo certificadoPropio y validar 'numero'");
    }

    // ── Test de integración manual (requiere PAC) ────────────────────────────

    /**
     * Timbra un CFDI de ingreso usando los certificados EKU de prueba SAT.
     * Elimina @Disabled para ejecutar manualmente con conectividad al PAC.
     */
    @Disabled("Test de integración manual; requiere conectividad con PAC SAT")
    @Test
    void timbrarCfdiIngresoConCertificadosEKU() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            SistemaFacturacionRequest request = objectMapper.readValue(
                    new File("./src/test/resources/cfdi_eku_ingreso_v4.json"),
                    SistemaFacturacionRequest.class);

            SapienTimbradoResponse response = sapienTimbradoService.timbrar(request);

            assertNotNull(response, "La respuesta no debe ser nula");
            assertNotNull(response.getCfdiXml(), "El XML timbrado no debe ser nulo");
            assertFalse(response.getCfdiXml().isBlank(), "El XML timbrado no debe estar vacío");
            assertNotNull(response.getPdfBase64(), "El PDF en Base64 no debe ser nulo");
            assertFalse(response.getPdfBase64().isBlank(), "El PDF Base64 no debe estar vacío");
            assertNotNull(response.getNoCertificadoSAT(), "El número de certificado SAT no debe ser nulo");

            System.out.println("=== TIMBRADO EXITOSO ===");
            System.out.println("Status      : " + response.getStatus());
            System.out.println("NoCertSAT   : " + response.getNoCertificadoSAT());
            System.out.println("SelloSAT    : " + truncar(response.getSelloSAT(), 60));
            System.out.println("XML length  : " + (response.getCfdiXml() != null ? response.getCfdiXml().length() : 0));
            System.out.println("PDF length  : " + (response.getPdfBase64() != null ? response.getPdfBase64().length() : 0));

        } catch (IOException e) {
            fail("Error al leer el fixture JSON: " + e.getMessage());
        } catch (BusinessException e) {
            fail("BusinessException durante timbrado: " + e.getMessage());
        } catch (InvocationTargetException | IllegalAccessException e) {
            fail("Error de reflexión durante el timbrado: " + e.getMessage());
        }
    }

    @Test
    void timbrarConRequestNuloLanzaExcepcion() {
        assertThrows(Exception.class, () -> sapienTimbradoService.timbrar(null));
    }

    // ── Test de timbre previo (307) ───────────────────────────────────────────

    /**
     * Verifica que cuando el PAC devuelve HTTP 400 con código 307 (timbre previo),
     * el servicio extrae el XML ya timbrado del messageDetail, genera el PDF
     * y retorna una respuesta exitosa en lugar de propagar el error.
     */
    @Test
    void timbrar_cuandoTimbrePrevio307_retornaRespuestaExitosa() throws Exception {
        // XML mínimo válido que incluye tfd:TimbreFiscalDigital
        String uuid = "742160c8-39b5-42b6-938f-e66937bd1026";
        String selloSAT = "selloSAT_prueba_base64==";
        String noCertSAT = "30001000000500003456";
        String xmlConTimbre = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<cfdi:Comprobante xmlns:cfdi=\"http://www.sat.gob.mx/cfd/4\""
                + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
                + "<cfdi:Complemento>"
                + "<tfd:TimbreFiscalDigital"
                + " xmlns:tfd=\"http://www.sat.gob.mx/TimbreFiscalDigital\""
                + " Version=\"1.1\""
                + " UUID=\"" + uuid + "\""
                + " NoCertificadoSAT=\"" + noCertSAT + "\""
                + " SelloSAT=\"" + selloSAT + "\""
                + " xsi:schemaLocation=\"http://www.sat.gob.mx/TimbreFiscalDigital"
                + " http://www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/TimbreFiscalDigitalv11.xsd\"/>"
                + "</cfdi:Complemento>"
                + "</cfdi:Comprobante>";

        // Construir el body de error del PAC con código 307
        ObjectMapper om = new ObjectMapper();
        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("message", "307. El comprobante contiene un timbre previo.");
        errorMap.put("messageDetail", xmlConTimbre);
        errorMap.put("status", "error");
        String errorBody = om.writeValueAsString(errorMap);

        // Mock: sistemaFacturacionService devuelve un XML sellado en Base64 (no importa el contenido)
        String xmlSellado = "<cfdi:Comprobante xmlns:cfdi=\"http://www.sat.gob.mx/cfd/4\"/>";
        String xmlBase64 = Base64.getEncoder().encodeToString(xmlSellado.getBytes(StandardCharsets.UTF_8));
        when(sistemaFacturacionService.getComprobanteSAT40(any())).thenReturn(xmlBase64);

        // Mock: pdfService devuelve bytes de PDF mínimo
        when(pdfService.generarPdf(any())).thenReturn(new byte[]{0x25, 0x50, 0x44, 0x46}); // %PDF

        // Mock: RestTemplate lanza HttpClientErrorException 400 con body 307
        RestTemplate mockRestTemplate = mock(RestTemplate.class);
        when(mockRestTemplate.postForEntity(anyString(), any(), eq(SapienStampResponse.class)))
                .thenThrow(new HttpClientErrorException(
                        HttpStatus.BAD_REQUEST,
                        "Bad Request",
                        null,
                        errorBody.getBytes(StandardCharsets.UTF_8),
                        StandardCharsets.UTF_8));

        // Construir servicio con el RestTemplate controlado
        SapienTimbradoServiceImpl service = new SapienTimbradoServiceImpl(
                sistemaFacturacionService, pdfService, mock(HotelPdfService.class), mockRestTemplate);

        // Request con keyName (modo sin certificado propio)
        SistemaFacturacionRequest request = new SistemaFacturacionRequest();
        request.setKeyNameCertificado("test-key");

        // Ejecutar
        SapienTimbradoResponse response = service.timbrar(request);

        // Verificar que la respuesta es exitosa y contiene los datos del timbre previo
        assertNotNull(response, "La respuesta no debe ser nula");
        assertEquals("timbre_previo", response.getStatus());
        assertNotNull(response.getCfdiXml(), "El XML timbrado (Base64) no debe ser nulo");
        assertFalse(response.getCfdiXml().isBlank(), "El XML timbrado no debe estar vacío");
        assertEquals(noCertSAT, response.getNoCertificadoSAT(), "NoCertificadoSAT debe coincidir con el del TFD");
        assertEquals(selloSAT, response.getSelloSAT(), "SelloSAT debe coincidir con el del TFD");
        assertNotNull(response.getPdfBase64(), "El PDF en Base64 no debe ser nulo");
        assertFalse(response.getPdfBase64().isBlank(), "El PDF Base64 no debe estar vacío");

        // Verificar que el cfdiXml decodificado contiene el XML original
        String cfdiXmlDecodificado = new String(
                Base64.getDecoder().decode(response.getCfdiXml()), StandardCharsets.UTF_8);
        assertTrue(cfdiXmlDecodificado.contains(uuid), "El XML decodificado debe contener el UUID del timbre");
    }

    private String truncar(String s, int max) {
        if (s == null) return "null";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }
}

