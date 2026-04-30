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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ntgroup.emision.sistemafacturacion.dto.CertificadoDTO;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class CertificadoServiceImpl implements CertificadoService{

    private static final String IDENTIFICADOR_PARAM = "identificador";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String GENERATE_TOKEN_RESOURCE = "/generate_token";
    private static final String CERTIFICADO_RESOURCE = "/certificado";
    private static final String TOKEN_USER = "admin";
    private static final String TOKEN_PASSWORD = "password";
    private static final String CERTIFICATE_TYPE = "X.509";

    @Value("${api.certificados.url}")
    private String apiCertificadosURL;

    @Autowired
    ObjectMapper objectMapper;

    @Override
    public CertificadoDTO getCertificadoByKeyName(String keyName) throws BusinessException {

        try {

            HttpHeaders headers = new HttpHeaders();
            headers.set(AUTHORIZATION_HEADER, UUID.randomUUID().toString());
            HttpEntity<String> entity = new HttpEntity<>(AUTHORIZATION_HEADER, headers);
            RestTemplate restTemplate = new RestTemplate();

            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(apiCertificadosURL.concat(CERTIFICADO_RESOURCE))
                    .queryParam(IDENTIFICADOR_PARAM, keyName);
            ResponseEntity<String> response = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, entity, String.class);
            Map<?, ?> jsonValues = objectMapper.readValue(response.getBody(), Map.class);
            CertificadoDTO certificadoDTO = new CertificadoDTO();
            certificadoDTO.setPassword(jsonValues.get("password").toString());
            certificadoDTO.setFileCer(Base64.getDecoder().decode(jsonValues.get("fileCer").toString().getBytes("UTF-8")));
            certificadoDTO.setFileKey(Base64.getDecoder().decode(jsonValues.get("fileKey").toString()));
            certificadoDTO.setNumero(jsonValues.get("numero").toString());
            return certificadoDTO;

        } catch (JsonProcessingException | UnsupportedEncodingException | JSONException ex) {

            throw new BusinessException(HttpStatus.CONFLICT, "Ocurrio un error al tratar de procesar el certificado", ex.toString());

        } catch (HttpStatusCodeException hex) {
            try {

                Map<String, String> errorResponse = objectMapper.readValue(hex.getResponseBodyAsString(), Map.class);
                throw new BusinessException(HttpStatus.CONFLICT, errorResponse.get("defaultUserMessage"), hex.getResponseBodyAsString());

            } catch (BusinessException bex) {
                throw bex;
            } catch (Exception ex) {

                log.error("Ocurrio un error al tratar de procesar el Error Response del API Certificados ", ex);
                throw new BusinessException(HttpStatus.CONFLICT, "Ocurrió un error al procesar la solicitud para el certificado");

            }
        }


    }

    @Override
    public String createCertificadoToBase64(byte[] certificado) throws BusinessException {


        try (InputStream streamCertificado = new ByteArrayInputStream(certificado)) {

            CertificateFactory certificateFactory = CertificateFactory.getInstance(CERTIFICATE_TYPE);
            X509Certificate certificate = (X509Certificate) certificateFactory.generateCertificate(streamCertificado);
            return  Base64.getEncoder().encodeToString(certificate.getEncoded()).replaceAll("\\r|\\n","");

        } catch (IOException | CertificateException exception) {
            throw new BusinessException(HttpStatus.CONFLICT,"Ocurrio un error al procesar el certificado", "Ocurrio un error la convertir el certificado en una cadena en base64");
        }

    }
}
