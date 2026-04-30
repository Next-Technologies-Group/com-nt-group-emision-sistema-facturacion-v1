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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Respuesta del PAC SAPIEN (SW.com.mx) al timbrar un CFDI.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SapienStampResponse {

    private String status;
    private SapienStampData data;

    public SapienStampResponse() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public SapienStampData getData() {
        return data;
    }

    public void setData(SapienStampData data) {
        this.data = data;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SapienStampData {

        private String cadenaOriginalSAT;
        private String cfdi;
        private String noCertificadoSAT;
        private String selloSAT;

        public SapienStampData() {
        }

        public String getCadenaOriginalSAT() {
            return cadenaOriginalSAT;
        }

        public void setCadenaOriginalSAT(String cadenaOriginalSAT) {
            this.cadenaOriginalSAT = cadenaOriginalSAT;
        }

        public String getCfdi() {
            return cfdi;
        }

        public void setCfdi(String cfdi) {
            this.cfdi = cfdi;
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
    }
}
