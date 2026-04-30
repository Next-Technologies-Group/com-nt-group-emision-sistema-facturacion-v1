package com.ntgroup.emision.sistemafacturacion.service;

import com.ntgroup.emision.sistemafacturacion.dto.CertificadoDTO;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import org.junit.Ignore;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CertificadoServiceTest {

    @Autowired
    CertificadoService certificadoService;

    @Ignore
    void getCertificado(){

        try {
            CertificadoDTO certificadoDTO = certificadoService.getCertificadoByKeyName("fb08f1a5-6132-3bdb-ae9b-1cb16066f4487baba199-e42c-3f58-8f84-5dc0ce27c25b");
            assertNotEquals(certificadoDTO.getNumero(),"1234");

        } catch (BusinessException e) {
            e.printStackTrace();
        }
    }

}