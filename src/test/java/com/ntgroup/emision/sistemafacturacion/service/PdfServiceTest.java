package com.ntgroup.emision.sistemafacturacion.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para PdfServiceImpl.
 * Verifica que la generación del PDF funcione correctamente con XML CFDI timbrado de muestra.
 */
class PdfServiceTest {

    private PdfService pdfService;

    @BeforeEach
    void setUp() {
        pdfService = new PdfServiceImpl();
    }

    /**
     * Verifica que se genera un PDF con bytes no vacíos a partir de un XML CFDI timbrado mínimo.
     */
    @Test
    void generarPdfDesdeXmlCfdiMinimo() {
        String cfdiXml = buildCfdiXmlMinimo();

        byte[] pdf = pdfService.generarPdf(cfdiXml);

        assertNotNull(pdf, "El arreglo de bytes del PDF no debe ser nulo");
        assertTrue(pdf.length > 0, "El PDF debe contener bytes");
        // Verificar cabecera PDF (%PDF-)
        assertEquals('%', (char) pdf[0]);
        assertEquals('P', (char) pdf[1]);
        assertEquals('D', (char) pdf[2]);
        assertEquals('F', (char) pdf[3]);
        System.out.println("PDF generado correctamente, tamaño: " + pdf.length + " bytes");
    }

    /**
     * Verifica que se genera el PDF incluso si el XML no tiene TimbreFiscalDigital.
     */
    @Test
    void generarPdfSinTimbre() {
        String cfdiXml = buildCfdiXmlSinTimbre();

        byte[] pdf = pdfService.generarPdf(cfdiXml);

        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    /**
     * Verifica que se lanza RuntimeException cuando el XML es inválido.
     */
    @Test
    void generarPdfConXmlInvalidoLanzaExcepcion() {
        assertThrows(RuntimeException.class, () -> pdfService.generarPdf("XML-INVALIDO-NO-PARSEABLE<<<"));
    }

    // ── builders de XML de prueba ─────────────────────────────────────────────

    private String buildCfdiXmlMinimo() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<cfdi:Comprobante xmlns:cfdi=\"http://www.sat.gob.mx/cfd/4\""
                + "  xmlns:tfd=\"http://www.sat.gob.mx/TimbreFiscalDigital\""
                + "  Version=\"4.0\""
                + "  Serie=\"A\" Folio=\"1\""
                + "  Fecha=\"2024-01-15T10:30:00\""
                + "  FormaPago=\"03\""
                + "  SubTotal=\"10000.00\""
                + "  Descuento=\"0.00\""
                + "  Moneda=\"MXN\""
                + "  Total=\"11600.00\""
                + "  TipoDeComprobante=\"I\""
                + "  Exportacion=\"01\""
                + "  MetodoPago=\"PUE\""
                + "  LugarExpedicion=\"64000\""
                + "  NoCertificado=\"00001000000504465028\""
                + "  Sello=\"SELLO-FICTICIO-DE-PRUEBA\">"
                + "  <cfdi:Emisor Rfc=\"EKU9003173C9\" Nombre=\"EMPRESA PRUEBAS EKU SA DE CV\" RegimenFiscal=\"601\"/>"
                + "  <cfdi:Receptor Rfc=\"URE180429TM6\" Nombre=\"RECEPTOR DE PRUEBA\""
                + "    DomicilioFiscalReceptor=\"65000\" RegimenFiscalReceptor=\"601\" UsoCFDI=\"G03\"/>"
                + "  <cfdi:Conceptos>"
                + "    <cfdi:Concepto ClaveProdServ=\"90111500\" Cantidad=\"1\" ClaveUnidad=\"H87\""
                + "      Descripcion=\"Servicio de hospedaje\" ValorUnitario=\"10000.00\" Importe=\"10000.00\""
                + "      Descuento=\"0.00\" ObjetoImp=\"02\">"
                + "      <cfdi:Impuestos>"
                + "        <cfdi:Traslados>"
                + "          <cfdi:Traslado Base=\"10000.00\" Impuesto=\"002\" TipoFactor=\"Tasa\""
                + "            TasaOCuota=\"0.160000\" Importe=\"1600.00\"/>"
                + "        </cfdi:Traslados>"
                + "      </cfdi:Impuestos>"
                + "    </cfdi:Concepto>"
                + "  </cfdi:Conceptos>"
                + "  <cfdi:Impuestos TotalImpuestosTrasladados=\"1600.00\">"
                + "    <cfdi:Traslados>"
                + "      <cfdi:Traslado Base=\"10000.00\" Impuesto=\"002\" TipoFactor=\"Tasa\""
                + "        TasaOCuota=\"0.160000\" Importe=\"1600.00\"/>"
                + "    </cfdi:Traslados>"
                + "  </cfdi:Impuestos>"
                + "  <cfdi:Complemento>"
                + "    <tfd:TimbreFiscalDigital"
                + "      xmlns:tfd=\"http://www.sat.gob.mx/TimbreFiscalDigital\""
                + "      Version=\"1.1\""
                + "      UUID=\"AAAAAAAA-BBBB-CCCC-DDDD-EEEEEEEEEEEE\""
                + "      FechaTimbrado=\"2024-01-15T10:35:00\""
                + "      RfcProvCertif=\"SAT970701NN3\""
                + "      NoCertificadoSAT=\"00001000000504465028\""
                + "      SelloCFD=\"SELLO-CFD-FICTICIO\""
                + "      SelloSAT=\"SELLO-SAT-FICTICIO\"/>"
                + "  </cfdi:Complemento>"
                + "</cfdi:Comprobante>";
    }

    private String buildCfdiXmlSinTimbre() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<cfdi:Comprobante xmlns:cfdi=\"http://www.sat.gob.mx/cfd/4\""
                + "  Version=\"4.0\" Serie=\"B\" Folio=\"2\""
                + "  Fecha=\"2024-01-15T10:30:00\""
                + "  SubTotal=\"5000.00\" Moneda=\"MXN\" Total=\"5800.00\""
                + "  TipoDeComprobante=\"I\" Exportacion=\"01\""
                + "  LugarExpedicion=\"64000\">"
                + "  <cfdi:Emisor Rfc=\"EKU9003173C9\" Nombre=\"EMISOR\" RegimenFiscal=\"601\"/>"
                + "  <cfdi:Receptor Rfc=\"XAXX010101000\" Nombre=\"PUBLICO EN GENERAL\""
                + "    DomicilioFiscalReceptor=\"64000\" RegimenFiscalReceptor=\"616\" UsoCFDI=\"S01\"/>"
                + "  <cfdi:Conceptos>"
                + "    <cfdi:Concepto ClaveProdServ=\"01010101\" Cantidad=\"1\" ClaveUnidad=\"E48\""
                + "      Descripcion=\"Servicio\" ValorUnitario=\"5000.00\" Importe=\"5000.00\" ObjetoImp=\"01\"/>"
                + "  </cfdi:Conceptos>"
                + "</cfdi:Comprobante>";
    }
}
