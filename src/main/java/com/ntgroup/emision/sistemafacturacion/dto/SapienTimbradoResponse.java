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

package com.ntgroup.emision.sistemafacturacion.dto;

/**
 * Respuesta unificada del proceso de timbrado SAPIEN que incluye
 * el XML timbrado y el PDF generado en Base64.
 */
public class SapienTimbradoResponse {

    private String status;
    private String cfdiXml;
    private String cadenaOriginalSAT;
    private String noCertificadoSAT;
    private String selloSAT;
    private String pdfBase64;

    public SapienTimbradoResponse() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCfdiXml() {
        return cfdiXml;
    }

    public void setCfdiXml(String cfdiXml) {
        this.cfdiXml = cfdiXml;
    }

    public String getCadenaOriginalSAT() {
        return cadenaOriginalSAT;
    }

    public void setCadenaOriginalSAT(String cadenaOriginalSAT) {
        this.cadenaOriginalSAT = cadenaOriginalSAT;
    }

    public String getNoCertificadoSAT() {
        return noCertificadoSAT;
    }

    public void setNoCertificadoSAT(String noCertificadoSAT) {
        this.noCertificadoSAT = noCertificadoSAT;
    }

    public String getSelloSAT() {
        return selloSAT;
    }

    public void setSelloSAT(String selloSAT) {
        this.selloSAT = selloSAT;
    }

    public String getPdfBase64() {
        return pdfBase64;
    }

    public void setPdfBase64(String pdfBase64) {
        this.pdfBase64 = pdfBase64;
    }
}
