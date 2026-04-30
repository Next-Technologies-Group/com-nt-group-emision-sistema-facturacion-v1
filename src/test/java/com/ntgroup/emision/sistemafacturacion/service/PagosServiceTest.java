package com.ntgroup.emision.sistemafacturacion.service;

import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.dto.facto.util.dto.CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@SpringBootTest
class PagosServiceTest {

    @Autowired
    PagosService pagosService;

    @Ignore
    void getComplemento() {

        //try {
            CFDI.Complementos.ComplementoPago20 complementoPagoDTO = new CFDI.Complementos.ComplementoPago20();
            CFDI.Complementos.ComplementoPago20.Totales totales = new CFDI.Complementos.ComplementoPago20.Totales();
            totales.setMontoTotalPagos(BigDecimal.TEN);
            totales.setTotalRetencionesISR(new BigDecimal(1));
            totales.setTotalRetencionesIEPS(new BigDecimal(2));
            totales.setTotalTrasladosBaseIVA16(new BigDecimal(3));
            totales.setTotalTrasladosImpuestoIVA16(new BigDecimal(4));
            totales.setTotalTrasladosBaseIVA8(new BigDecimal(5));
            totales.setTotalTrasladosImpuestoIVA8(new BigDecimal(6));
            totales.setTotalTrasladosBaseIVA0(new BigDecimal(6));
            totales.setTotalTrasladosImpuestoIVA0(new BigDecimal(7));
            totales.setTotalTrasladosBaseIVAExento(new BigDecimal(8));
            complementoPagoDTO.setTotales(totales);
            List<CFDI.Complementos.ComplementoPago20.Pago> lstPago = new ArrayList<>();
            CFDI.Complementos.ComplementoPago20.Pago pago = new CFDI.Complementos.ComplementoPago20.Pago();
            pago.setFechaPago(new Date());
            pago.setFormaDePagoP("Efectivo");
            //pago.setFormaDePagoP(null);
            pago.setMonedaP("MXN");
            //pago.setMonedaP(null);

            pago.setTipoCambioP(new BigDecimal(1));
            pago.setMonto(new BigDecimal(1000));
            pago.setNumOperacion("01");
            pago.setRfcEmisorCtaOrd("GAQR");
            pago.setNomBancoOrdExt("NomBancoOrdExt");
            pago.setCtaOrdenante("CtaOrdenante");
            pago.setRfcEmisorCtaBen("RfcEmisorCtaBen");
            pago.setCtaBeneficiario("CtaBeneficiario");
            pago.setTipoCadPago("TipoCadPago");
            pago.setCertPago("CertPago");
            pago.setCadPago("CadPago");
            pago.setSelloPago(null);

            List<CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado> lstDocumentoRelacionado = new ArrayList<>();
            CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado doctoRelacionado = new CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado();
            //Required
            doctoRelacionado.setIdDocumento("01");
            doctoRelacionado.setMonedaDR("MXN");
            doctoRelacionado.setNumParcialidad(2);
            doctoRelacionado.setImpSaldoAnt(new BigDecimal(2501));
            doctoRelacionado.setImpPagado(new BigDecimal(20));
            doctoRelacionado.setImpSaldoInsoluto(new BigDecimal(123));
            doctoRelacionado.setObjetoImpDR("27");

            //Optional
            doctoRelacionado.setSerie(null);
            doctoRelacionado.setFolio("xd");
            doctoRelacionado.setEquivalenciaDR(null);

            //DoctoRelRetencionDR
            CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR impuestosDR = new CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR();
            CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR retencionesDR = new CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR();
            List<CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR> lstRetencionDR = new ArrayList<>();
            CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR retencionDR = null;
            for (Integer i = 0; i < 2; i++) {
                retencionDR = new CFDI.Complementos.ComplementoPago20.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR();
                retencionDR.setBaseDR(new BigDecimal(i + 1));
                retencionDR.setImporteDR(new BigDecimal(i + 21));
                retencionDR.setImpuestoDR("ImpuestoDR");
                retencionDR.setTasaOCuotaDR(new BigDecimal(i + 3));
                retencionDR.setTipoFactorDR("TipoFactorDR");
                lstRetencionDR.add(retencionDR);
            }
            retencionesDR.setRetencionDR(lstRetencionDR);
            impuestosDR.setRetencionesDR(retencionesDR);

            DoctoRelacionado.ImpuestosDR.TrasladosDR trasladosDR = new DoctoRelacionado.ImpuestosDR.TrasladosDR();
            List<DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR> lstTrasladoDR = new ArrayList<>();
            DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR trasladoDR = null;
            for (Integer i = 0; i < 2; i++) {
                trasladoDR = new DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR();
                trasladoDR.setBaseDR(new BigDecimal(i+1));
                trasladoDR.setImporteDR(new BigDecimal(i+20));
                trasladoDR.setImpuestoDR("ImpuestoDR");
                trasladoDR.setTasaOCuotaDR(new BigDecimal(i+30));
                trasladoDR.setTipoFactorDR("TipoFactorDR");
                lstTrasladoDR.add(trasladoDR);
            }
            trasladosDR.setTrasladoDR(lstTrasladoDR);
            impuestosDR.setTrasladosDR(trasladosDR);

            doctoRelacionado.setImpuestosDR(impuestosDR);

            lstDocumentoRelacionado.add(doctoRelacionado);
            pago.setDocumentoRelacionado(lstDocumentoRelacionado);

            //setRetencionP
            List<CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP> lstImpuestosP = new ArrayList<>();
            CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP impuestosP = new CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP();
            CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.RetencionesP retencionesP = new CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.RetencionesP();
            List<CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.RetencionesP.RetencionP> lstRetencionP = new ArrayList<>();
            CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.RetencionesP.RetencionP retencionP =  null;
            for (Integer i = 0; i < 2; i++)
            {
                retencionP = new CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.RetencionesP.RetencionP();
                retencionP.setImpuestoP("ImpuestoP"+i);
                retencionP.setImporteP(new BigDecimal(i+2));
                lstRetencionP.add(retencionP);
            }
            retencionesP.setRetencionP(lstRetencionP);
            impuestosP.setRetencionesP(retencionesP);

            //setRetencionP
            CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.TrasladosP trasladosP = new CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.TrasladosP();
            List<CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.TrasladosP.TrasladoP> lstTrasladoP = new ArrayList<>();
            CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.TrasladosP.TrasladoP trasladoP =  null;
            for (Integer i = 0; i < 2; i++)
            {
                trasladoP = new CFDI.Complementos.ComplementoPago20.Pago.ImpuestosP.TrasladosP.TrasladoP();
                trasladoP.setTipoFactorP("TipoFactorP"+i);
                trasladoP.setTasaOCuotaP(new BigDecimal(i+4));
                trasladoP.setBaseP(new BigDecimal(i+9));
                trasladoP.setImporteP(new BigDecimal(i+3));
                trasladoP.setImpuestoP("ImpuestoP"+i);
                lstTrasladoP.add(trasladoP);
            }
            trasladosP.setTrasladoP(lstTrasladoP);
            impuestosP.setTrasladosP(trasladosP);

            lstImpuestosP.add(impuestosP);

//            pago.setImpuestosP(lstImpuestosP);

            lstPago.add(pago);
            complementoPagoDTO.setPago(lstPago);
        //pagosService.getComplemento(complementoPagoDTO, "C1");
        //} catch (BusinessException e) {
        //e.printStackTrace();
        //} catch (InvocationTargetException e) {
        //e.printStackTrace();
        //} catch (IllegalAccessException e) {
        //e.printStackTrace();
        //}

    }
}