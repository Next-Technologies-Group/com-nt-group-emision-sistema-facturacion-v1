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

//
// Este archivo ha sido generado por la arquitectura JavaTM para la implantación de la referencia de enlace (JAXB) XML v2.3.2 
// Visite <a href="https://javaee.github.io/jaxb-v2/">https://javaee.github.io/jaxb-v2/</a> 
// Todas las modificaciones realizadas en este archivo se perderán si se vuelve a compilar el esquema de origen. 
// Generado el: 2024.09.18 a las 02:25:29 PM CST 
//


package com.ntgroup.emision.sistemafacturacion.dto;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the com.ntgroup.emision.sistemafacturacion.dto package. 
 * <p>An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _DetallistaShipToNameAndAddressName_QNAME = new QName("http://www.sat.gob.mx/detallista", "name");
    private final static QName _DetallistaShipToNameAndAddressStreetAddressOne_QNAME = new QName("http://www.sat.gob.mx/detallista", "streetAddressOne");
    private final static QName _DetallistaShipToNameAndAddressCity_QNAME = new QName("http://www.sat.gob.mx/detallista", "city");
    private final static QName _DetallistaShipToNameAndAddressPostalCode_QNAME = new QName("http://www.sat.gob.mx/detallista", "postalCode");
    private final static QName _DetallistaSpecialInstructionText_QNAME = new QName("http://www.sat.gob.mx/detallista", "text");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: com.ntgroup.emision.sistemafacturacion.dto
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link Comprobante }
     * 
     */
    public Comprobante createComprobante() {
        return new Comprobante();
    }

    /**
     * Create an instance of {@link CartaPorte }
     * 
     */
    public CartaPorte createCartaPorte() {
        return new CartaPorte();
    }

    /**
     * Create an instance of {@link Pagos }
     * 
     */
    public Pagos createPagos() {
        return new Pagos();
    }

    /**
     * Create an instance of {@link INE }
     * 
     */
    public INE createINE() {
        return new INE();
    }

    /**
     * Create an instance of {@link ImpuestosLocales }
     * 
     */
    public ImpuestosLocales createImpuestosLocales() {
        return new ImpuestosLocales();
    }

    /**
     * Create an instance of {@link Nomina }
     * 
     */
    public Nomina createNomina() {
        return new Nomina();
    }

    /**
     * Create an instance of {@link LeyendasFiscales }
     * 
     */
    public LeyendasFiscales createLeyendasFiscales() {
        return new LeyendasFiscales();
    }

    /**
     * Create an instance of {@link ComercioExterior }
     * 
     */
    public ComercioExterior createComercioExterior() {
        return new ComercioExterior();
    }

    /**
     * Create an instance of {@link VentaVehiculos }
     * 
     */
    public VentaVehiculos createVentaVehiculos() {
        return new VentaVehiculos();
    }

    /**
     * Create an instance of {@link Detallista }
     * 
     */
    public Detallista createDetallista() {
        return new Detallista();
    }

    /**
     * Create an instance of {@link Detallista.LineItem }
     * 
     */
    public Detallista.LineItem createDetallistaLineItem() {
        return new Detallista.LineItem();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TotalLineAmount }
     * 
     */
    public Detallista.LineItem.TotalLineAmount createDetallistaLineItemTotalLineAmount() {
        return new Detallista.LineItem.TotalLineAmount();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TradeItemTaxInformation }
     * 
     */
    public Detallista.LineItem.TradeItemTaxInformation createDetallistaLineItemTradeItemTaxInformation() {
        return new Detallista.LineItem.TradeItemTaxInformation();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AllowanceCharge }
     * 
     */
    public Detallista.LineItem.AllowanceCharge createDetallistaLineItemAllowanceCharge() {
        return new Detallista.LineItem.AllowanceCharge();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage }
     * 
     */
    public Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage createDetallistaLineItemAllowanceChargeMonetaryAmountOrPercentage() {
        return new Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.ExtendedAttributes }
     * 
     */
    public Detallista.LineItem.ExtendedAttributes createDetallistaLineItemExtendedAttributes() {
        return new Detallista.LineItem.ExtendedAttributes();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.PalletInformation }
     * 
     */
    public Detallista.LineItem.PalletInformation createDetallistaLineItemPalletInformation() {
        return new Detallista.LineItem.PalletInformation();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.LogisticUnits }
     * 
     */
    public Detallista.LineItem.LogisticUnits createDetallistaLineItemLogisticUnits() {
        return new Detallista.LineItem.LogisticUnits();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.Customs }
     * 
     */
    public Detallista.LineItem.Customs createDetallistaLineItemCustoms() {
        return new Detallista.LineItem.Customs();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AdditionalInformation }
     * 
     */
    public Detallista.LineItem.AdditionalInformation createDetallistaLineItemAdditionalInformation() {
        return new Detallista.LineItem.AdditionalInformation();
    }

    /**
     * Create an instance of {@link Detallista.AllowanceCharge }
     * 
     */
    public Detallista.AllowanceCharge createDetallistaAllowanceCharge() {
        return new Detallista.AllowanceCharge();
    }

    /**
     * Create an instance of {@link Detallista.AllowanceCharge.MonetaryAmountOrPercentage }
     * 
     */
    public Detallista.AllowanceCharge.MonetaryAmountOrPercentage createDetallistaAllowanceChargeMonetaryAmountOrPercentage() {
        return new Detallista.AllowanceCharge.MonetaryAmountOrPercentage();
    }

    /**
     * Create an instance of {@link Detallista.PaymentTerms }
     * 
     */
    public Detallista.PaymentTerms createDetallistaPaymentTerms() {
        return new Detallista.PaymentTerms();
    }

    /**
     * Create an instance of {@link Detallista.PaymentTerms.NetPayment }
     * 
     */
    public Detallista.PaymentTerms.NetPayment createDetallistaPaymentTermsNetPayment() {
        return new Detallista.PaymentTerms.NetPayment();
    }

    /**
     * Create an instance of {@link Detallista.PaymentTerms.NetPayment.PaymentTimePeriod }
     * 
     */
    public Detallista.PaymentTerms.NetPayment.PaymentTimePeriod createDetallistaPaymentTermsNetPaymentPaymentTimePeriod() {
        return new Detallista.PaymentTerms.NetPayment.PaymentTimePeriod();
    }

    /**
     * Create an instance of {@link Detallista.InvoiceCreator }
     * 
     */
    public Detallista.InvoiceCreator createDetallistaInvoiceCreator() {
        return new Detallista.InvoiceCreator();
    }

    /**
     * Create an instance of {@link Detallista.ShipTo }
     * 
     */
    public Detallista.ShipTo createDetallistaShipTo() {
        return new Detallista.ShipTo();
    }

    /**
     * Create an instance of {@link Detallista.Seller }
     * 
     */
    public Detallista.Seller createDetallistaSeller() {
        return new Detallista.Seller();
    }

    /**
     * Create an instance of {@link Detallista.Buyer }
     * 
     */
    public Detallista.Buyer createDetallistaBuyer() {
        return new Detallista.Buyer();
    }

    /**
     * Create an instance of {@link Detallista.Buyer.ContactInformation }
     * 
     */
    public Detallista.Buyer.ContactInformation createDetallistaBuyerContactInformation() {
        return new Detallista.Buyer.ContactInformation();
    }

    /**
     * Create an instance of {@link Detallista.AdditionalInformation }
     * 
     */
    public Detallista.AdditionalInformation createDetallistaAdditionalInformation() {
        return new Detallista.AdditionalInformation();
    }

    /**
     * Create an instance of {@link Detallista.OrderIdentification }
     * 
     */
    public Detallista.OrderIdentification createDetallistaOrderIdentification() {
        return new Detallista.OrderIdentification();
    }

    /**
     * Create an instance of {@link ComercioExterior.Mercancias }
     * 
     */
    public ComercioExterior.Mercancias createComercioExteriorMercancias() {
        return new ComercioExterior.Mercancias();
    }

    /**
     * Create an instance of {@link ComercioExterior.Mercancias.Mercancia }
     * 
     */
    public ComercioExterior.Mercancias.Mercancia createComercioExteriorMercanciasMercancia() {
        return new ComercioExterior.Mercancias.Mercancia();
    }

    /**
     * Create an instance of {@link ComercioExterior.Destinatario }
     * 
     */
    public ComercioExterior.Destinatario createComercioExteriorDestinatario() {
        return new ComercioExterior.Destinatario();
    }

    /**
     * Create an instance of {@link ComercioExterior.Receptor }
     * 
     */
    public ComercioExterior.Receptor createComercioExteriorReceptor() {
        return new ComercioExterior.Receptor();
    }

    /**
     * Create an instance of {@link ComercioExterior.Emisor }
     * 
     */
    public ComercioExterior.Emisor createComercioExteriorEmisor() {
        return new ComercioExterior.Emisor();
    }

    /**
     * Create an instance of {@link Nomina.Incapacidades }
     * 
     */
    public Nomina.Incapacidades createNominaIncapacidades() {
        return new Nomina.Incapacidades();
    }

    /**
     * Create an instance of {@link Nomina.OtrosPagos }
     * 
     */
    public Nomina.OtrosPagos createNominaOtrosPagos() {
        return new Nomina.OtrosPagos();
    }

    /**
     * Create an instance of {@link Nomina.OtrosPagos.OtroPago }
     * 
     */
    public Nomina.OtrosPagos.OtroPago createNominaOtrosPagosOtroPago() {
        return new Nomina.OtrosPagos.OtroPago();
    }

    /**
     * Create an instance of {@link Nomina.Deducciones }
     * 
     */
    public Nomina.Deducciones createNominaDeducciones() {
        return new Nomina.Deducciones();
    }

    /**
     * Create an instance of {@link Nomina.Percepciones }
     * 
     */
    public Nomina.Percepciones createNominaPercepciones() {
        return new Nomina.Percepciones();
    }

    /**
     * Create an instance of {@link Nomina.Percepciones.Percepcion }
     * 
     */
    public Nomina.Percepciones.Percepcion createNominaPercepcionesPercepcion() {
        return new Nomina.Percepciones.Percepcion();
    }

    /**
     * Create an instance of {@link Nomina.Receptor }
     * 
     */
    public Nomina.Receptor createNominaReceptor() {
        return new Nomina.Receptor();
    }

    /**
     * Create an instance of {@link Nomina.Emisor }
     * 
     */
    public Nomina.Emisor createNominaEmisor() {
        return new Nomina.Emisor();
    }

    /**
     * Create an instance of {@link INE.Entidad }
     * 
     */
    public INE.Entidad createINEEntidad() {
        return new INE.Entidad();
    }

    /**
     * Create an instance of {@link Pagos.Pago }
     * 
     */
    public Pagos.Pago createPagosPago() {
        return new Pagos.Pago();
    }

    /**
     * Create an instance of {@link Pagos.Pago.ImpuestosP }
     * 
     */
    public Pagos.Pago.ImpuestosP createPagosPagoImpuestosP() {
        return new Pagos.Pago.ImpuestosP();
    }

    /**
     * Create an instance of {@link Pagos.Pago.ImpuestosP.TrasladosP }
     * 
     */
    public Pagos.Pago.ImpuestosP.TrasladosP createPagosPagoImpuestosPTrasladosP() {
        return new Pagos.Pago.ImpuestosP.TrasladosP();
    }

    /**
     * Create an instance of {@link Pagos.Pago.ImpuestosP.RetencionesP }
     * 
     */
    public Pagos.Pago.ImpuestosP.RetencionesP createPagosPagoImpuestosPRetencionesP() {
        return new Pagos.Pago.ImpuestosP.RetencionesP();
    }

    /**
     * Create an instance of {@link Pagos.Pago.DoctoRelacionado }
     * 
     */
    public Pagos.Pago.DoctoRelacionado createPagosPagoDoctoRelacionado() {
        return new Pagos.Pago.DoctoRelacionado();
    }

    /**
     * Create an instance of {@link Pagos.Pago.DoctoRelacionado.ImpuestosDR }
     * 
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR createPagosPagoDoctoRelacionadoImpuestosDR() {
        return new Pagos.Pago.DoctoRelacionado.ImpuestosDR();
    }

    /**
     * Create an instance of {@link Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR }
     * 
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR createPagosPagoDoctoRelacionadoImpuestosDRTrasladosDR() {
        return new Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR();
    }

    /**
     * Create an instance of {@link Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR }
     * 
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR createPagosPagoDoctoRelacionadoImpuestosDRRetencionesDR() {
        return new Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR();
    }

    /**
     * Create an instance of {@link CartaPorte.FiguraTransporte }
     * 
     */
    public CartaPorte.FiguraTransporte createCartaPorteFiguraTransporte() {
        return new CartaPorte.FiguraTransporte();
    }

    /**
     * Create an instance of {@link CartaPorte.FiguraTransporte.TiposFigura }
     * 
     */
    public CartaPorte.FiguraTransporte.TiposFigura createCartaPorteFiguraTransporteTiposFigura() {
        return new CartaPorte.FiguraTransporte.TiposFigura();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias }
     * 
     */
    public CartaPorte.Mercancias createCartaPorteMercancias() {
        return new CartaPorte.Mercancias();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteFerroviario }
     * 
     */
    public CartaPorte.Mercancias.TransporteFerroviario createCartaPorteMercanciasTransporteFerroviario() {
        return new CartaPorte.Mercancias.TransporteFerroviario();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteFerroviario.Carro }
     * 
     */
    public CartaPorte.Mercancias.TransporteFerroviario.Carro createCartaPorteMercanciasTransporteFerroviarioCarro() {
        return new CartaPorte.Mercancias.TransporteFerroviario.Carro();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteMaritimo }
     * 
     */
    public CartaPorte.Mercancias.TransporteMaritimo createCartaPorteMercanciasTransporteMaritimo() {
        return new CartaPorte.Mercancias.TransporteMaritimo();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteMaritimo.Contenedor }
     * 
     */
    public CartaPorte.Mercancias.TransporteMaritimo.Contenedor createCartaPorteMercanciasTransporteMaritimoContenedor() {
        return new CartaPorte.Mercancias.TransporteMaritimo.Contenedor();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP }
     * 
     */
    public CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP createCartaPorteMercanciasTransporteMaritimoContenedorRemolquesCCP() {
        return new CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Autotransporte }
     * 
     */
    public CartaPorte.Mercancias.Autotransporte createCartaPorteMercanciasAutotransporte() {
        return new CartaPorte.Mercancias.Autotransporte();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Autotransporte.Remolques }
     * 
     */
    public CartaPorte.Mercancias.Autotransporte.Remolques createCartaPorteMercanciasAutotransporteRemolques() {
        return new CartaPorte.Mercancias.Autotransporte.Remolques();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Mercancia }
     * 
     */
    public CartaPorte.Mercancias.Mercancia createCartaPorteMercanciasMercancia() {
        return new CartaPorte.Mercancias.Mercancia();
    }

    /**
     * Create an instance of {@link CartaPorte.Ubicaciones }
     * 
     */
    public CartaPorte.Ubicaciones createCartaPorteUbicaciones() {
        return new CartaPorte.Ubicaciones();
    }

    /**
     * Create an instance of {@link CartaPorte.Ubicaciones.Ubicacion }
     * 
     */
    public CartaPorte.Ubicaciones.Ubicacion createCartaPorteUbicacionesUbicacion() {
        return new CartaPorte.Ubicaciones.Ubicacion();
    }

    /**
     * Create an instance of {@link CartaPorte.RegimenesAduaneros }
     * 
     */
    public CartaPorte.RegimenesAduaneros createCartaPorteRegimenesAduaneros() {
        return new CartaPorte.RegimenesAduaneros();
    }

    /**
     * Create an instance of {@link Comprobante.Impuestos }
     * 
     */
    public Comprobante.Impuestos createComprobanteImpuestos() {
        return new Comprobante.Impuestos();
    }

    /**
     * Create an instance of {@link Comprobante.Impuestos.Traslados }
     * 
     */
    public Comprobante.Impuestos.Traslados createComprobanteImpuestosTraslados() {
        return new Comprobante.Impuestos.Traslados();
    }

    /**
     * Create an instance of {@link Comprobante.Impuestos.Retenciones }
     * 
     */
    public Comprobante.Impuestos.Retenciones createComprobanteImpuestosRetenciones() {
        return new Comprobante.Impuestos.Retenciones();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos }
     * 
     */
    public Comprobante.Conceptos createComprobanteConceptos() {
        return new Comprobante.Conceptos();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto }
     * 
     */
    public Comprobante.Conceptos.Concepto createComprobanteConceptosConcepto() {
        return new Comprobante.Conceptos.Concepto();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Parte }
     * 
     */
    public Comprobante.Conceptos.Concepto.Parte createComprobanteConceptosConceptoParte() {
        return new Comprobante.Conceptos.Concepto.Parte();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Impuestos }
     * 
     */
    public Comprobante.Conceptos.Concepto.Impuestos createComprobanteConceptosConceptoImpuestos() {
        return new Comprobante.Conceptos.Concepto.Impuestos();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Impuestos.Retenciones }
     * 
     */
    public Comprobante.Conceptos.Concepto.Impuestos.Retenciones createComprobanteConceptosConceptoImpuestosRetenciones() {
        return new Comprobante.Conceptos.Concepto.Impuestos.Retenciones();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Impuestos.Traslados }
     * 
     */
    public Comprobante.Conceptos.Concepto.Impuestos.Traslados createComprobanteConceptosConceptoImpuestosTraslados() {
        return new Comprobante.Conceptos.Concepto.Impuestos.Traslados();
    }

    /**
     * Create an instance of {@link Comprobante.CfdiRelacionados }
     * 
     */
    public Comprobante.CfdiRelacionados createComprobanteCfdiRelacionados() {
        return new Comprobante.CfdiRelacionados();
    }

    /**
     * Create an instance of {@link Comprobante.InformacionGlobal }
     * 
     */
    public Comprobante.InformacionGlobal createComprobanteInformacionGlobal() {
        return new Comprobante.InformacionGlobal();
    }

    /**
     * Create an instance of {@link Comprobante.Emisor }
     * 
     */
    public Comprobante.Emisor createComprobanteEmisor() {
        return new Comprobante.Emisor();
    }

    /**
     * Create an instance of {@link Comprobante.Receptor }
     * 
     */
    public Comprobante.Receptor createComprobanteReceptor() {
        return new Comprobante.Receptor();
    }

    /**
     * Create an instance of {@link Comprobante.Complemento }
     * 
     */
    public Comprobante.Complemento createComprobanteComplemento() {
        return new Comprobante.Complemento();
    }

    /**
     * Create an instance of {@link Comprobante.Addenda }
     * 
     */
    public Comprobante.Addenda createComprobanteAddenda() {
        return new Comprobante.Addenda();
    }

    /**
     * Create an instance of {@link Donatarias }
     * 
     */
    public Donatarias createDonatarias() {
        return new Donatarias();
    }

    /**
     * Create an instance of {@link Pagos.Totales }
     * 
     */
    public Pagos.Totales createPagosTotales() {
        return new Pagos.Totales();
    }

    /**
     * Create an instance of {@link ImpuestosLocales.RetencionesLocales }
     * 
     */
    public ImpuestosLocales.RetencionesLocales createImpuestosLocalesRetencionesLocales() {
        return new ImpuestosLocales.RetencionesLocales();
    }

    /**
     * Create an instance of {@link ImpuestosLocales.TrasladosLocales }
     * 
     */
    public ImpuestosLocales.TrasladosLocales createImpuestosLocalesTrasladosLocales() {
        return new ImpuestosLocales.TrasladosLocales();
    }

    /**
     * Create an instance of {@link InstEducativas }
     * 
     */
    public InstEducativas createInstEducativas() {
        return new InstEducativas();
    }

    /**
     * Create an instance of {@link LeyendasFiscales.Leyenda }
     * 
     */
    public LeyendasFiscales.Leyenda createLeyendasFiscalesLeyenda() {
        return new LeyendasFiscales.Leyenda();
    }

    /**
     * Create an instance of {@link ComercioExterior.Propietario }
     * 
     */
    public ComercioExterior.Propietario createComercioExteriorPropietario() {
        return new ComercioExterior.Propietario();
    }

    /**
     * Create an instance of {@link TInformacionAduanera }
     * 
     */
    public TInformacionAduanera createTInformacionAduanera() {
        return new TInformacionAduanera();
    }

    /**
     * Create an instance of {@link VentaVehiculos.Parte }
     * 
     */
    public VentaVehiculos.Parte createVentaVehiculosParte() {
        return new VentaVehiculos.Parte();
    }

    /**
     * Create an instance of {@link Detallista.RequestForPaymentIdentification }
     * 
     */
    public Detallista.RequestForPaymentIdentification createDetallistaRequestForPaymentIdentification() {
        return new Detallista.RequestForPaymentIdentification();
    }

    /**
     * Create an instance of {@link Detallista.SpecialInstruction }
     * 
     */
    public Detallista.SpecialInstruction createDetallistaSpecialInstruction() {
        return new Detallista.SpecialInstruction();
    }

    /**
     * Create an instance of {@link Detallista.DeliveryNote }
     * 
     */
    public Detallista.DeliveryNote createDetallistaDeliveryNote() {
        return new Detallista.DeliveryNote();
    }

    /**
     * Create an instance of {@link Detallista.Customs }
     * 
     */
    public Detallista.Customs createDetallistaCustoms() {
        return new Detallista.Customs();
    }

    /**
     * Create an instance of {@link Detallista.Currency }
     * 
     */
    public Detallista.Currency createDetallistaCurrency() {
        return new Detallista.Currency();
    }

    /**
     * Create an instance of {@link Detallista.ShipmentDetail }
     * 
     */
    public Detallista.ShipmentDetail createDetallistaShipmentDetail() {
        return new Detallista.ShipmentDetail();
    }

    /**
     * Create an instance of {@link Detallista.TotalAmount }
     * 
     */
    public Detallista.TotalAmount createDetallistaTotalAmount() {
        return new Detallista.TotalAmount();
    }

    /**
     * Create an instance of {@link Detallista.TotalAllowanceCharge }
     * 
     */
    public Detallista.TotalAllowanceCharge createDetallistaTotalAllowanceCharge() {
        return new Detallista.TotalAllowanceCharge();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TradeItemIdentification }
     * 
     */
    public Detallista.LineItem.TradeItemIdentification createDetallistaLineItemTradeItemIdentification() {
        return new Detallista.LineItem.TradeItemIdentification();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AlternateTradeItemIdentification }
     * 
     */
    public Detallista.LineItem.AlternateTradeItemIdentification createDetallistaLineItemAlternateTradeItemIdentification() {
        return new Detallista.LineItem.AlternateTradeItemIdentification();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TradeItemDescriptionInformation }
     * 
     */
    public Detallista.LineItem.TradeItemDescriptionInformation createDetallistaLineItemTradeItemDescriptionInformation() {
        return new Detallista.LineItem.TradeItemDescriptionInformation();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.InvoicedQuantity }
     * 
     */
    public Detallista.LineItem.InvoicedQuantity createDetallistaLineItemInvoicedQuantity() {
        return new Detallista.LineItem.InvoicedQuantity();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AditionalQuantity }
     * 
     */
    public Detallista.LineItem.AditionalQuantity createDetallistaLineItemAditionalQuantity() {
        return new Detallista.LineItem.AditionalQuantity();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.GrossPrice }
     * 
     */
    public Detallista.LineItem.GrossPrice createDetallistaLineItemGrossPrice() {
        return new Detallista.LineItem.GrossPrice();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.NetPrice }
     * 
     */
    public Detallista.LineItem.NetPrice createDetallistaLineItemNetPrice() {
        return new Detallista.LineItem.NetPrice();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TotalLineAmount.GrossAmount }
     * 
     */
    public Detallista.LineItem.TotalLineAmount.GrossAmount createDetallistaLineItemTotalLineAmountGrossAmount() {
        return new Detallista.LineItem.TotalLineAmount.GrossAmount();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TotalLineAmount.NetAmount }
     * 
     */
    public Detallista.LineItem.TotalLineAmount.NetAmount createDetallistaLineItemTotalLineAmountNetAmount() {
        return new Detallista.LineItem.TotalLineAmount.NetAmount();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.TradeItemTaxInformation.TradeItemTaxAmount }
     * 
     */
    public Detallista.LineItem.TradeItemTaxInformation.TradeItemTaxAmount createDetallistaLineItemTradeItemTaxInformationTradeItemTaxAmount() {
        return new Detallista.LineItem.TradeItemTaxInformation.TradeItemTaxAmount();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage.RatePerUnit }
     * 
     */
    public Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage.RatePerUnit createDetallistaLineItemAllowanceChargeMonetaryAmountOrPercentageRatePerUnit() {
        return new Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage.RatePerUnit();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.ExtendedAttributes.LotNumber }
     * 
     */
    public Detallista.LineItem.ExtendedAttributes.LotNumber createDetallistaLineItemExtendedAttributesLotNumber() {
        return new Detallista.LineItem.ExtendedAttributes.LotNumber();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.PalletInformation.Description }
     * 
     */
    public Detallista.LineItem.PalletInformation.Description createDetallistaLineItemPalletInformationDescription() {
        return new Detallista.LineItem.PalletInformation.Description();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.PalletInformation.Transport }
     * 
     */
    public Detallista.LineItem.PalletInformation.Transport createDetallistaLineItemPalletInformationTransport() {
        return new Detallista.LineItem.PalletInformation.Transport();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.LogisticUnits.SerialShippingContainerCode }
     * 
     */
    public Detallista.LineItem.LogisticUnits.SerialShippingContainerCode createDetallistaLineItemLogisticUnitsSerialShippingContainerCode() {
        return new Detallista.LineItem.LogisticUnits.SerialShippingContainerCode();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.Customs.AlternatePartyIdentification }
     * 
     */
    public Detallista.LineItem.Customs.AlternatePartyIdentification createDetallistaLineItemCustomsAlternatePartyIdentification() {
        return new Detallista.LineItem.Customs.AlternatePartyIdentification();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.Customs.NameAndAddress }
     * 
     */
    public Detallista.LineItem.Customs.NameAndAddress createDetallistaLineItemCustomsNameAndAddress() {
        return new Detallista.LineItem.Customs.NameAndAddress();
    }

    /**
     * Create an instance of {@link Detallista.LineItem.AdditionalInformation.ReferenceIdentification }
     * 
     */
    public Detallista.LineItem.AdditionalInformation.ReferenceIdentification createDetallistaLineItemAdditionalInformationReferenceIdentification() {
        return new Detallista.LineItem.AdditionalInformation.ReferenceIdentification();
    }

    /**
     * Create an instance of {@link Detallista.AllowanceCharge.MonetaryAmountOrPercentage.Rate }
     * 
     */
    public Detallista.AllowanceCharge.MonetaryAmountOrPercentage.Rate createDetallistaAllowanceChargeMonetaryAmountOrPercentageRate() {
        return new Detallista.AllowanceCharge.MonetaryAmountOrPercentage.Rate();
    }

    /**
     * Create an instance of {@link Detallista.PaymentTerms.DiscountPayment }
     * 
     */
    public Detallista.PaymentTerms.DiscountPayment createDetallistaPaymentTermsDiscountPayment() {
        return new Detallista.PaymentTerms.DiscountPayment();
    }

    /**
     * Create an instance of {@link Detallista.PaymentTerms.NetPayment.PaymentTimePeriod.TimePeriodDue }
     * 
     */
    public Detallista.PaymentTerms.NetPayment.PaymentTimePeriod.TimePeriodDue createDetallistaPaymentTermsNetPaymentPaymentTimePeriodTimePeriodDue() {
        return new Detallista.PaymentTerms.NetPayment.PaymentTimePeriod.TimePeriodDue();
    }

    /**
     * Create an instance of {@link Detallista.InvoiceCreator.AlternatePartyIdentification }
     * 
     */
    public Detallista.InvoiceCreator.AlternatePartyIdentification createDetallistaInvoiceCreatorAlternatePartyIdentification() {
        return new Detallista.InvoiceCreator.AlternatePartyIdentification();
    }

    /**
     * Create an instance of {@link Detallista.InvoiceCreator.NameAndAddress }
     * 
     */
    public Detallista.InvoiceCreator.NameAndAddress createDetallistaInvoiceCreatorNameAndAddress() {
        return new Detallista.InvoiceCreator.NameAndAddress();
    }

    /**
     * Create an instance of {@link Detallista.ShipTo.NameAndAddress }
     * 
     */
    public Detallista.ShipTo.NameAndAddress createDetallistaShipToNameAndAddress() {
        return new Detallista.ShipTo.NameAndAddress();
    }

    /**
     * Create an instance of {@link Detallista.Seller.AlternatePartyIdentification }
     * 
     */
    public Detallista.Seller.AlternatePartyIdentification createDetallistaSellerAlternatePartyIdentification() {
        return new Detallista.Seller.AlternatePartyIdentification();
    }

    /**
     * Create an instance of {@link Detallista.Buyer.ContactInformation.PersonOrDepartmentName }
     * 
     */
    public Detallista.Buyer.ContactInformation.PersonOrDepartmentName createDetallistaBuyerContactInformationPersonOrDepartmentName() {
        return new Detallista.Buyer.ContactInformation.PersonOrDepartmentName();
    }

    /**
     * Create an instance of {@link Detallista.AdditionalInformation.ReferenceIdentification }
     * 
     */
    public Detallista.AdditionalInformation.ReferenceIdentification createDetallistaAdditionalInformationReferenceIdentification() {
        return new Detallista.AdditionalInformation.ReferenceIdentification();
    }

    /**
     * Create an instance of {@link Detallista.OrderIdentification.ReferenceIdentification }
     * 
     */
    public Detallista.OrderIdentification.ReferenceIdentification createDetallistaOrderIdentificationReferenceIdentification() {
        return new Detallista.OrderIdentification.ReferenceIdentification();
    }

    /**
     * Create an instance of {@link ComercioExterior.Mercancias.Mercancia.DescripcionesEspecificas }
     * 
     */
    public ComercioExterior.Mercancias.Mercancia.DescripcionesEspecificas createComercioExteriorMercanciasMercanciaDescripcionesEspecificas() {
        return new ComercioExterior.Mercancias.Mercancia.DescripcionesEspecificas();
    }

    /**
     * Create an instance of {@link ComercioExterior.Destinatario.Domicilio }
     * 
     */
    public ComercioExterior.Destinatario.Domicilio createComercioExteriorDestinatarioDomicilio() {
        return new ComercioExterior.Destinatario.Domicilio();
    }

    /**
     * Create an instance of {@link ComercioExterior.Receptor.Domicilio }
     * 
     */
    public ComercioExterior.Receptor.Domicilio createComercioExteriorReceptorDomicilio() {
        return new ComercioExterior.Receptor.Domicilio();
    }

    /**
     * Create an instance of {@link ComercioExterior.Emisor.Domicilio }
     * 
     */
    public ComercioExterior.Emisor.Domicilio createComercioExteriorEmisorDomicilio() {
        return new ComercioExterior.Emisor.Domicilio();
    }

    /**
     * Create an instance of {@link Nomina.Incapacidades.Incapacidad }
     * 
     */
    public Nomina.Incapacidades.Incapacidad createNominaIncapacidadesIncapacidad() {
        return new Nomina.Incapacidades.Incapacidad();
    }

    /**
     * Create an instance of {@link Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo }
     * 
     */
    public Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo createNominaOtrosPagosOtroPagoSubsidioAlEmpleo() {
        return new Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo();
    }

    /**
     * Create an instance of {@link Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor }
     * 
     */
    public Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor createNominaOtrosPagosOtroPagoCompensacionSaldosAFavor() {
        return new Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor();
    }

    /**
     * Create an instance of {@link Nomina.Deducciones.Deduccion }
     * 
     */
    public Nomina.Deducciones.Deduccion createNominaDeduccionesDeduccion() {
        return new Nomina.Deducciones.Deduccion();
    }

    /**
     * Create an instance of {@link Nomina.Percepciones.JubilacionPensionRetiro }
     * 
     */
    public Nomina.Percepciones.JubilacionPensionRetiro createNominaPercepcionesJubilacionPensionRetiro() {
        return new Nomina.Percepciones.JubilacionPensionRetiro();
    }

    /**
     * Create an instance of {@link Nomina.Percepciones.SeparacionIndemnizacion }
     * 
     */
    public Nomina.Percepciones.SeparacionIndemnizacion createNominaPercepcionesSeparacionIndemnizacion() {
        return new Nomina.Percepciones.SeparacionIndemnizacion();
    }

    /**
     * Create an instance of {@link Nomina.Percepciones.Percepcion.AccionesOTitulos }
     * 
     */
    public Nomina.Percepciones.Percepcion.AccionesOTitulos createNominaPercepcionesPercepcionAccionesOTitulos() {
        return new Nomina.Percepciones.Percepcion.AccionesOTitulos();
    }

    /**
     * Create an instance of {@link Nomina.Percepciones.Percepcion.HorasExtra }
     * 
     */
    public Nomina.Percepciones.Percepcion.HorasExtra createNominaPercepcionesPercepcionHorasExtra() {
        return new Nomina.Percepciones.Percepcion.HorasExtra();
    }

    /**
     * Create an instance of {@link Nomina.Receptor.SubContratacion }
     * 
     */
    public Nomina.Receptor.SubContratacion createNominaReceptorSubContratacion() {
        return new Nomina.Receptor.SubContratacion();
    }

    /**
     * Create an instance of {@link Nomina.Emisor.EntidadSNCF }
     * 
     */
    public Nomina.Emisor.EntidadSNCF createNominaEmisorEntidadSNCF() {
        return new Nomina.Emisor.EntidadSNCF();
    }

    /**
     * Create an instance of {@link INE.Entidad.Contabilidad }
     * 
     */
    public INE.Entidad.Contabilidad createINEEntidadContabilidad() {
        return new INE.Entidad.Contabilidad();
    }

    /**
     * Create an instance of {@link Pagos.Pago.ImpuestosP.TrasladosP.TrasladoP }
     * 
     */
    public Pagos.Pago.ImpuestosP.TrasladosP.TrasladoP createPagosPagoImpuestosPTrasladosPTrasladoP() {
        return new Pagos.Pago.ImpuestosP.TrasladosP.TrasladoP();
    }

    /**
     * Create an instance of {@link Pagos.Pago.ImpuestosP.RetencionesP.RetencionP }
     * 
     */
    public Pagos.Pago.ImpuestosP.RetencionesP.RetencionP createPagosPagoImpuestosPRetencionesPRetencionP() {
        return new Pagos.Pago.ImpuestosP.RetencionesP.RetencionP();
    }

    /**
     * Create an instance of {@link Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR }
     * 
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR createPagosPagoDoctoRelacionadoImpuestosDRTrasladosDRTrasladoDR() {
        return new Pagos.Pago.DoctoRelacionado.ImpuestosDR.TrasladosDR.TrasladoDR();
    }

    /**
     * Create an instance of {@link Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR }
     * 
     */
    public Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR createPagosPagoDoctoRelacionadoImpuestosDRRetencionesDRRetencionDR() {
        return new Pagos.Pago.DoctoRelacionado.ImpuestosDR.RetencionesDR.RetencionDR();
    }

    /**
     * Create an instance of {@link CartaPorte.FiguraTransporte.TiposFigura.PartesTransporte }
     * 
     */
    public CartaPorte.FiguraTransporte.TiposFigura.PartesTransporte createCartaPorteFiguraTransporteTiposFiguraPartesTransporte() {
        return new CartaPorte.FiguraTransporte.TiposFigura.PartesTransporte();
    }

    /**
     * Create an instance of {@link CartaPorte.FiguraTransporte.TiposFigura.Domicilio }
     * 
     */
    public CartaPorte.FiguraTransporte.TiposFigura.Domicilio createCartaPorteFiguraTransporteTiposFiguraDomicilio() {
        return new CartaPorte.FiguraTransporte.TiposFigura.Domicilio();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteAereo }
     * 
     */
    public CartaPorte.Mercancias.TransporteAereo createCartaPorteMercanciasTransporteAereo() {
        return new CartaPorte.Mercancias.TransporteAereo();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteFerroviario.DerechosDePaso }
     * 
     */
    public CartaPorte.Mercancias.TransporteFerroviario.DerechosDePaso createCartaPorteMercanciasTransporteFerroviarioDerechosDePaso() {
        return new CartaPorte.Mercancias.TransporteFerroviario.DerechosDePaso();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteFerroviario.Carro.Contenedor }
     * 
     */
    public CartaPorte.Mercancias.TransporteFerroviario.Carro.Contenedor createCartaPorteMercanciasTransporteFerroviarioCarroContenedor() {
        return new CartaPorte.Mercancias.TransporteFerroviario.Carro.Contenedor();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP.RemolqueCCP }
     * 
     */
    public CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP.RemolqueCCP createCartaPorteMercanciasTransporteMaritimoContenedorRemolquesCCPRemolqueCCP() {
        return new CartaPorte.Mercancias.TransporteMaritimo.Contenedor.RemolquesCCP.RemolqueCCP();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Autotransporte.IdentificacionVehicular }
     * 
     */
    public CartaPorte.Mercancias.Autotransporte.IdentificacionVehicular createCartaPorteMercanciasAutotransporteIdentificacionVehicular() {
        return new CartaPorte.Mercancias.Autotransporte.IdentificacionVehicular();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Autotransporte.Seguros }
     * 
     */
    public CartaPorte.Mercancias.Autotransporte.Seguros createCartaPorteMercanciasAutotransporteSeguros() {
        return new CartaPorte.Mercancias.Autotransporte.Seguros();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Autotransporte.Remolques.Remolque }
     * 
     */
    public CartaPorte.Mercancias.Autotransporte.Remolques.Remolque createCartaPorteMercanciasAutotransporteRemolquesRemolque() {
        return new CartaPorte.Mercancias.Autotransporte.Remolques.Remolque();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Mercancia.DocumentacionAduanera }
     * 
     */
    public CartaPorte.Mercancias.Mercancia.DocumentacionAduanera createCartaPorteMercanciasMercanciaDocumentacionAduanera() {
        return new CartaPorte.Mercancias.Mercancia.DocumentacionAduanera();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Mercancia.GuiasIdentificacion }
     * 
     */
    public CartaPorte.Mercancias.Mercancia.GuiasIdentificacion createCartaPorteMercanciasMercanciaGuiasIdentificacion() {
        return new CartaPorte.Mercancias.Mercancia.GuiasIdentificacion();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Mercancia.CantidadTransporta }
     * 
     */
    public CartaPorte.Mercancias.Mercancia.CantidadTransporta createCartaPorteMercanciasMercanciaCantidadTransporta() {
        return new CartaPorte.Mercancias.Mercancia.CantidadTransporta();
    }

    /**
     * Create an instance of {@link CartaPorte.Mercancias.Mercancia.DetalleMercancia }
     * 
     */
    public CartaPorte.Mercancias.Mercancia.DetalleMercancia createCartaPorteMercanciasMercanciaDetalleMercancia() {
        return new CartaPorte.Mercancias.Mercancia.DetalleMercancia();
    }

    /**
     * Create an instance of {@link CartaPorte.Ubicaciones.Ubicacion.Domicilio }
     * 
     */
    public CartaPorte.Ubicaciones.Ubicacion.Domicilio createCartaPorteUbicacionesUbicacionDomicilio() {
        return new CartaPorte.Ubicaciones.Ubicacion.Domicilio();
    }

    /**
     * Create an instance of {@link CartaPorte.RegimenesAduaneros.RegimenAduaneroCCP }
     * 
     */
    public CartaPorte.RegimenesAduaneros.RegimenAduaneroCCP createCartaPorteRegimenesAduanerosRegimenAduaneroCCP() {
        return new CartaPorte.RegimenesAduaneros.RegimenAduaneroCCP();
    }

    /**
     * Create an instance of {@link Comprobante.Impuestos.Traslados.Traslado }
     * 
     */
    public Comprobante.Impuestos.Traslados.Traslado createComprobanteImpuestosTrasladosTraslado() {
        return new Comprobante.Impuestos.Traslados.Traslado();
    }

    /**
     * Create an instance of {@link Comprobante.Impuestos.Retenciones.Retencion }
     * 
     */
    public Comprobante.Impuestos.Retenciones.Retencion createComprobanteImpuestosRetencionesRetencion() {
        return new Comprobante.Impuestos.Retenciones.Retencion();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.ACuentaTerceros }
     * 
     */
    public Comprobante.Conceptos.Concepto.ACuentaTerceros createComprobanteConceptosConceptoACuentaTerceros() {
        return new Comprobante.Conceptos.Concepto.ACuentaTerceros();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.InformacionAduanera }
     * 
     */
    public Comprobante.Conceptos.Concepto.InformacionAduanera createComprobanteConceptosConceptoInformacionAduanera() {
        return new Comprobante.Conceptos.Concepto.InformacionAduanera();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.CuentaPredial }
     * 
     */
    public Comprobante.Conceptos.Concepto.CuentaPredial createComprobanteConceptosConceptoCuentaPredial() {
        return new Comprobante.Conceptos.Concepto.CuentaPredial();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.ComplementoConcepto }
     * 
     */
    public Comprobante.Conceptos.Concepto.ComplementoConcepto createComprobanteConceptosConceptoComplementoConcepto() {
        return new Comprobante.Conceptos.Concepto.ComplementoConcepto();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Parte.InformacionAduanera }
     * 
     */
    public Comprobante.Conceptos.Concepto.Parte.InformacionAduanera createComprobanteConceptosConceptoParteInformacionAduanera() {
        return new Comprobante.Conceptos.Concepto.Parte.InformacionAduanera();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Impuestos.Retenciones.Retencion }
     * 
     */
    public Comprobante.Conceptos.Concepto.Impuestos.Retenciones.Retencion createComprobanteConceptosConceptoImpuestosRetencionesRetencion() {
        return new Comprobante.Conceptos.Concepto.Impuestos.Retenciones.Retencion();
    }

    /**
     * Create an instance of {@link Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado }
     * 
     */
    public Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado createComprobanteConceptosConceptoImpuestosTrasladosTraslado() {
        return new Comprobante.Conceptos.Concepto.Impuestos.Traslados.Traslado();
    }

    /**
     * Create an instance of {@link Comprobante.CfdiRelacionados.CfdiRelacionado }
     * 
     */
    public Comprobante.CfdiRelacionados.CfdiRelacionado createComprobanteCfdiRelacionadosCfdiRelacionado() {
        return new Comprobante.CfdiRelacionados.CfdiRelacionado();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.sat.gob.mx/detallista", name = "name", scope = Detallista.ShipTo.NameAndAddress.class)
    public JAXBElement<String> createDetallistaShipToNameAndAddressName(String value) {
        return new JAXBElement<String>(_DetallistaShipToNameAndAddressName_QNAME, String.class, Detallista.ShipTo.NameAndAddress.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.sat.gob.mx/detallista", name = "streetAddressOne", scope = Detallista.ShipTo.NameAndAddress.class)
    public JAXBElement<String> createDetallistaShipToNameAndAddressStreetAddressOne(String value) {
        return new JAXBElement<String>(_DetallistaShipToNameAndAddressStreetAddressOne_QNAME, String.class, Detallista.ShipTo.NameAndAddress.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.sat.gob.mx/detallista", name = "city", scope = Detallista.ShipTo.NameAndAddress.class)
    public JAXBElement<String> createDetallistaShipToNameAndAddressCity(String value) {
        return new JAXBElement<String>(_DetallistaShipToNameAndAddressCity_QNAME, String.class, Detallista.ShipTo.NameAndAddress.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.sat.gob.mx/detallista", name = "postalCode", scope = Detallista.ShipTo.NameAndAddress.class)
    public JAXBElement<String> createDetallistaShipToNameAndAddressPostalCode(String value) {
        return new JAXBElement<String>(_DetallistaShipToNameAndAddressPostalCode_QNAME, String.class, Detallista.ShipTo.NameAndAddress.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://www.sat.gob.mx/detallista", name = "text", scope = Detallista.SpecialInstruction.class)
    public JAXBElement<String> createDetallistaSpecialInstructionText(String value) {
        return new JAXBElement<String>(_DetallistaSpecialInstructionText_QNAME, String.class, Detallista.SpecialInstruction.class, value);
    }

}
