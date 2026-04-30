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

package com.ntgroup.emision.sistemafacturacion.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ntgroup.emision.sistemafacturacion.dto.SistemaFacturacionRequest;
import com.ntgroup.emision.sistemafacturacion.service.SistemaFacturacionService;
import com.ntgroup.emision.sistemafacturacion.service.SapienTimbradoService;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.InvocationTargetException;


@RestController
@RequestMapping("${prefix_server_path}")
public class SistemaFacturacionController {

    @Autowired
    SistemaFacturacionService sistemaFacturacionService;

    @Autowired
    SapienTimbradoService sapienTimbradoService;

    @RequestMapping(value = "/test")
    public String test() {
        return "OK";
    }

    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE}, produces = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<?> getComprpobanteSAT(@RequestBody SistemaFacturacionRequest sistemaFacturacionRequest) throws BusinessException, InvocationTargetException, IllegalAccessException {
        return new ResponseEntity<>(sistemaFacturacionService.getComprobanteSAT40(sistemaFacturacionRequest), HttpStatus.CREATED);
    }

    /**
     * Timbra el CFDI a través del PAC SAPIEN y genera su PDF.
     * Devuelve el XML timbrado junto con el PDF en Base64.
     */
    @PostMapping(value = "/timbrar",
            consumes = {MediaType.APPLICATION_JSON_VALUE},
            produces = {MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<?> timbrarConSapien(@RequestBody SistemaFacturacionRequest sistemaFacturacionRequest)
            throws BusinessException, InvocationTargetException, IllegalAccessException, JsonProcessingException {
        return new ResponseEntity<>(sapienTimbradoService.timbrar(sistemaFacturacionRequest), HttpStatus.CREATED);
    }
}

