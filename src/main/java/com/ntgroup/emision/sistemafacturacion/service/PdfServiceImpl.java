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

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Implementación del servicio PDF usando iTextPDF 5.5.13.3.
 * Genera un comprobante fiscal en PDF con la información principal del CFDI timbrado.
 */
@Service
public class PdfServiceImpl implements PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfServiceImpl.class);

    private static final Font FONT_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.DARK_GRAY);
    private static final Font FONT_HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
    private static final Font FONT_LABEL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, BaseColor.DARK_GRAY);
    private static final Font FONT_VALUE = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.BLACK);
    private static final Font FONT_SMALL = FontFactory.getFont(FontFactory.HELVETICA, 7, BaseColor.GRAY);

    @Override
    public byte[] generarPdf(String cfdiXml) {
        try {
            org.w3c.dom.Document xmlDoc = parseXml(cfdiXml);
            org.w3c.dom.Element comprobante = xmlDoc.getDocumentElement();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document pdf = new Document(PageSize.LETTER, 36, 36, 50, 36);
            PdfWriter.getInstance(pdf, baos);
            pdf.open();

            agregarEncabezado(pdf, comprobante);
            agregarDatosGenerales(pdf, comprobante);
            agregarEmisorReceptor(pdf, comprobante);
            agregarConceptos(pdf, comprobante);
            agregarTotales(pdf, comprobante);
            agregarTimbreFiscal(pdf, comprobante);

            pdf.close();
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error al generar PDF del CFDI: {}", e.getMessage(), e);
            throw new RuntimeException("No se pudo generar el PDF del CFDI: " + e.getMessage(), e);
        }
    }

    private org.w3c.dom.Document parseXml(String cfdiXml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        // XXE prevention
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new ByteArrayInputStream(cfdiXml.getBytes(StandardCharsets.UTF_8)));
    }

    private void agregarEncabezado(Document pdf, org.w3c.dom.Element comp) throws DocumentException {
        String tipoComprobante = getAttr(comp, "TipoDeComprobante");
        String tipoNombre = mapTipoComprobante(tipoComprobante);
        Paragraph titulo = new Paragraph(tipoNombre, FONT_TITLE);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(10);
        pdf.add(titulo);
    }

    private void agregarDatosGenerales(Document pdf, org.w3c.dom.Element comp) throws DocumentException {
        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{20, 30, 20, 30});
        tabla.setSpacingAfter(8);

        addHeaderCell(tabla, "Serie / Folio", 1);
        addHeaderCell(tabla, "Fecha", 1);
        addHeaderCell(tabla, "Moneda", 1);
        addHeaderCell(tabla, "Lugar Expedición", 1);

        addValueCell(tabla, getAttr(comp, "Serie") + " " + getAttr(comp, "Folio"), 1);
        addValueCell(tabla, getAttr(comp, "Fecha"), 1);
        addValueCell(tabla, getAttr(comp, "Moneda"), 1);
        addValueCell(tabla, getAttr(comp, "LugarExpedicion"), 1);

        pdf.add(tabla);
    }

    private void agregarEmisorReceptor(Document pdf, org.w3c.dom.Element comp) throws DocumentException {
        NodeList emisorNodes = comp.getElementsByTagNameNS("*", "Emisor");
        NodeList receptorNodes = comp.getElementsByTagNameNS("*", "Receptor");

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setSpacingAfter(8);

        // Emisor
        PdfPCell emisorHeader = buildHeaderCell("EMISOR", 1);
        PdfPCell receptorHeader = buildHeaderCell("RECEPTOR", 1);
        tabla.addCell(emisorHeader);
        tabla.addCell(receptorHeader);

        String emisorInfo = "";
        String receptorInfo = "";

        if (emisorNodes.getLength() > 0) {
            org.w3c.dom.Element emisor = (org.w3c.dom.Element) emisorNodes.item(0);
            emisorInfo = getAttr(emisor, "Nombre") + "\nRFC: " + getAttr(emisor, "Rfc")
                    + "\nRégimen: " + getAttr(emisor, "RegimenFiscal");
        }
        if (receptorNodes.getLength() > 0) {
            org.w3c.dom.Element receptor = (org.w3c.dom.Element) receptorNodes.item(0);
            receptorInfo = getAttr(receptor, "Nombre") + "\nRFC: " + getAttr(receptor, "Rfc")
                    + "\nUso CFDI: " + getAttr(receptor, "UsoCFDI")
                    + "\nDomicilio Fiscal: " + getAttr(receptor, "DomicilioFiscalReceptor")
                    + "\nRégimen: " + getAttr(receptor, "RegimenFiscalReceptor");
        }

        addValueCell(tabla, emisorInfo, 1);
        addValueCell(tabla, receptorInfo, 1);

        pdf.add(tabla);
    }

    private void agregarConceptos(Document pdf, org.w3c.dom.Element comp) throws DocumentException {
        NodeList conceptoNodes = comp.getElementsByTagNameNS("*", "Concepto");
        if (conceptoNodes.getLength() == 0) {
            return;
        }

        PdfPTable tabla = new PdfPTable(6);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{8, 30, 8, 12, 12, 12});
        tabla.setSpacingAfter(8);

        String[] headers = {"Cant.", "Descripción", "Unidad", "V. Unitario", "Descuento", "Importe"};
        for (String h : headers) {
            tabla.addCell(buildHeaderCell(h, 1));
        }

        for (int i = 0; i < conceptoNodes.getLength(); i++) {
            org.w3c.dom.Element c = (org.w3c.dom.Element) conceptoNodes.item(i);
            addValueCellRight(tabla, getAttr(c, "Cantidad"), 1);
            addValueCell(tabla, getAttr(c, "Descripcion"), 1);
            addValueCell(tabla, getAttr(c, "ClaveUnidad"), 1);
            addValueCellRight(tabla, getAttr(c, "ValorUnitario"), 1);
            addValueCellRight(tabla, getAttr(c, "Descuento"), 1);
            addValueCellRight(tabla, getAttr(c, "Importe"), 1);
        }

        pdf.add(tabla);
    }

    private void agregarTotales(Document pdf, org.w3c.dom.Element comp) throws DocumentException {
        PdfPTable tabla = new PdfPTable(4);
        tabla.setWidthPercentage(60);
        tabla.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tabla.setWidths(new float[]{30, 20, 30, 20});
        tabla.setSpacingAfter(8);

        addLabelValuePair(tabla, "SubTotal:", getAttr(comp, "SubTotal"));
        addLabelValuePair(tabla, "Descuento:", getAttr(comp, "Descuento"));
        addLabelValuePair(tabla, "Total:", getAttr(comp, "Total"));
        addLabelValuePair(tabla, "Tipo Cambio:", getAttr(comp, "TipoCambio"));

        pdf.add(tabla);
    }

    private void agregarTimbreFiscal(Document pdf, org.w3c.dom.Element comp) throws DocumentException {
        NodeList tfdNodes = comp.getElementsByTagNameNS("*", "TimbreFiscalDigital");
        if (tfdNodes.getLength() == 0) {
            return;
        }
        org.w3c.dom.Element tfd = (org.w3c.dom.Element) tfdNodes.item(0);

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setSpacingBefore(8);

        PdfPCell headerCell = buildHeaderCell("TIMBRE FISCAL DIGITAL", 2);
        tabla.addCell(headerCell);

        addLabelValueTfd(tabla, "UUID:", getAttr(tfd, "UUID"));
        addLabelValueTfd(tabla, "Fecha Timbrado:", getAttr(tfd, "FechaTimbrado"));
        addLabelValueTfd(tabla, "RFC PAC:", getAttr(tfd, "RfcProvCertif"));
        addLabelValueTfd(tabla, "No. Cert. SAT:", getAttr(tfd, "NoCertificadoSAT"));
        addLabelValueTfd(tabla, "Sello CFDI:", truncar(getAttr(tfd, "SelloCFD"), 80));
        addLabelValueTfd(tabla, "Sello SAT:", truncar(getAttr(tfd, "SelloSAT"), 80));

        pdf.add(tabla);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private String getAttr(org.w3c.dom.Element el, String name) {
        String value = el.getAttribute(name);
        return value != null ? value : "";
    }

    private String truncar(String value, int max) {
        if (value == null) return "";
        return value.length() > max ? value.substring(0, max) + "..." : value;
    }

    private String mapTipoComprobante(String clave) {
        switch (clave) {
            case "I": return "COMPROBANTE FISCAL DIGITAL (INGRESO)";
            case "E": return "NOTA DE CRÉDITO (EGRESO)";
            case "T": return "CARTA PORTE (TRASLADO)";
            case "N": return "NÓMINA";
            case "P": return "COMPLEMENTO DE PAGO";
            default:  return "COMPROBANTE FISCAL DIGITAL";
        }
    }

    private PdfPCell buildHeaderCell(String text, int colspan) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_HEADER));
        cell.setBackgroundColor(new BaseColor(55, 86, 115));
        cell.setColspan(colspan);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    private void addHeaderCell(PdfPTable tabla, String text, int colspan) {
        tabla.addCell(buildHeaderCell(text, colspan));
    }

    private void addValueCell(PdfPTable tabla, String text, int colspan) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", FONT_VALUE));
        cell.setColspan(colspan);
        cell.setPadding(4);
        cell.setBorderColor(new BaseColor(200, 200, 200));
        tabla.addCell(cell);
    }

    private void addValueCellRight(PdfPTable tabla, String text, int colspan) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", FONT_VALUE));
        cell.setColspan(colspan);
        cell.setPadding(4);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cell.setBorderColor(new BaseColor(200, 200, 200));
        tabla.addCell(cell);
    }

    private void addLabelValuePair(PdfPTable tabla, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, FONT_LABEL));
        labelCell.setPadding(4);
        labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        labelCell.setBorderColor(new BaseColor(200, 200, 200));
        tabla.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value : "", FONT_VALUE));
        valueCell.setPadding(4);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setBorderColor(new BaseColor(200, 200, 200));
        tabla.addCell(valueCell);
    }

    private void addLabelValueTfd(PdfPTable tabla, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, FONT_LABEL));
        labelCell.setPadding(4);
        labelCell.setBorderColor(new BaseColor(200, 200, 200));
        labelCell.setNoWrap(false);
        tabla.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value != null ? value : "", FONT_SMALL));
        valueCell.setPadding(4);
        valueCell.setBorderColor(new BaseColor(200, 200, 200));
        valueCell.setNoWrap(false);
        tabla.addCell(valueCell);
    }
}
