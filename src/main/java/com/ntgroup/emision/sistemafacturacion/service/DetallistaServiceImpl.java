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

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

import javax.xml.bind.JAXBElement;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;

import com.nexttech.dto.facto.util.dto.CFDI;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.ntgroup.emision.sistemafacturacion.dto.Detallista;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.AdditionalInformation;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.AllowanceCharge;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.AllowanceCharge.MonetaryAmountOrPercentage;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.AllowanceCharge.MonetaryAmountOrPercentage.Rate;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.Customs;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.Currency;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.InvoiceCreator;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.TotalAllowanceCharge;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.TotalAmount;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AditionalQuantity;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage.RatePerUnit;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AlternateTradeItemIdentification;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.ExtendedAttributes;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.ExtendedAttributes.LotNumber;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.GrossPrice;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.InvoicedQuantity;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.LogisticUnits;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.NetPrice;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.PalletInformation;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.PalletInformation.Description;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.PalletInformation.Transport;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TotalLineAmount;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TotalLineAmount.GrossAmount;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TotalLineAmount.NetAmount;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TradeItemDescriptionInformation;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TradeItemIdentification;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TradeItemTaxInformation;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.TradeItemTaxInformation.TradeItemTaxAmount;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.OrderIdentification.ReferenceIdentification;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.PaymentTerms;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.ShipTo;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.ShipTo.NameAndAddress;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.PaymentTerms.DiscountPayment;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.PaymentTerms.NetPayment;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.PaymentTerms.NetPayment.PaymentTimePeriod;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.PaymentTerms.NetPayment.PaymentTimePeriod.TimePeriodDue;
import com.ntgroup.emision.sistemafacturacion.dto.Detallista.SpecialInstruction;
import com.nexttech.dto.facto.util.dto.CFDI.Detallista.SerialShippingContainerCode;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;

@Service
public class DetallistaServiceImpl implements DetallistaService {

	private static final String VERSION = "1.3.1";
	private static final String TYPE = "SimpleInvoiceType";
	private static final String ESTRUCTURA_DOCUMENTO = "AMC8.1";
	private static final String TIPO_IDENTIFICACION_REFERENCIA = "ON";
	private static final String LENGUAJE = "ES";

	/**
	 * Metodo para generar el objeto del complemento detallista del SAT
	 * 
	 * @param detallistaDTO
	 * @return
	 * @throws BusinessException
	 */
	@Override
	public Detallista getComplemento(com.nexttech.dto.facto.util.dto.CFDI.Detallista detallistaDTO,
			String claveProducto) throws BusinessException {

		Detallista detallista = new Detallista();
		detallista.setType(TYPE);
		detallista.setContentVersion(VERSION);
		detallista.setDocumentStructureVersion(ESTRUCTURA_DOCUMENTO);

		if (detallistaDTO.getDocumentStatus() == null) {
			throw new BusinessException(HttpStatus.BAD_REQUEST,
					"NT | " + claveProducto + " El estatus del documento es requerido.");
		}

		detallista.setDocumentStatus(detallistaDTO.getDocumentStatus());

		if (detallistaDTO.getRequestForPaymentIdentification() == null
				|| detallistaDTO.getRequestForPaymentIdentification().getEntityType() == null) {
			throw new BusinessException(HttpStatus.BAD_REQUEST,
					"NT | " + claveProducto + " El tipo de transaccion es requerido.");
		}

		detallista.setRequestForPaymentIdentification(new Detallista.RequestForPaymentIdentification());
		detallista.getRequestForPaymentIdentification()
				.setEntityType(detallistaDTO.getRequestForPaymentIdentification().getEntityType());

		if (detallistaDTO.getSpecialInstruction() != null && !detallistaDTO.getSpecialInstruction().isEmpty()) {

			for (CFDI.Detallista.SpecialInstruction specialInstruction :detallistaDTO.getSpecialInstruction()) {
				if (specialInstruction.getCode() == null || specialInstruction.getText() == null || specialInstruction.getText().isEmpty()) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El código y la información de texto son requeridos.");
				}
			}

			List<SpecialInstruction> listInstruccionesEspeciales = new ArrayList<>();

			List<String> texto = new ArrayList<>();
			detallistaDTO.getSpecialInstruction().stream().forEach(item -> {

				if (item.getText() != null && !item.getText().isEmpty()) {
					item.getText().forEach(subItem -> {
						texto.add(subItem);
					});
				}

				SpecialInstruction instruccionEspecial = new SpecialInstruction();
				List<Serializable> contentList = new ArrayList<>();
				List<JAXBElement<String>> textList = new ArrayList<>();

				for (String subItem : texto) {
					textList.add(new JAXBElement<>(new QName("http://www.sat.gob.mx/detallista", "text"), String.class,
							subItem));
				}

				instruccionEspecial.setCode(item.getCode() != null
					? item.getCode()
					: null);
				contentList.addAll(textList);
				instruccionEspecial.getContent().addAll(contentList);
				listInstruccionesEspeciales.add(instruccionEspecial);

			});
			detallista.getSpecialInstruction().addAll(listInstruccionesEspeciales);

		}

		if (detallistaDTO.getOrderIdentification() == null) {
			throw new BusinessException(HttpStatus.BAD_REQUEST,
					"NT | " + claveProducto + " La informacion sobre la orden de compra es requerida.");
		} else {
			if (detallistaDTO.getOrderIdentification().getReferenceIdentification() == null
					|| detallistaDTO.getOrderIdentification().getReferenceIdentification().isEmpty()) {
				throw new BusinessException(HttpStatus.BAD_REQUEST,
						"NT | " + claveProducto + " El número de orden de compra es requerido.");
			}
			Detallista.OrderIdentification ordenIdentificacion = new Detallista.OrderIdentification();
			List<ReferenceIdentification> listIdentificacionReferencia = new ArrayList<>();

			ordenIdentificacion
					.setReferenceDate(detallistaDTO.getOrderIdentification().getReferenceDate() != null
									? validarFecha(detallistaDTO.getOrderIdentification().getReferenceDate())
									: null);

			detallistaDTO.getOrderIdentification().getReferenceIdentification().stream().forEach(item -> {
				ReferenceIdentification identificacionReferencia = new ReferenceIdentification();
				identificacionReferencia.setType(TIPO_IDENTIFICACION_REFERENCIA);
				identificacionReferencia.setValue(item.getValue());
				listIdentificacionReferencia.add(identificacionReferencia);
			});
			ordenIdentificacion.getReferenceIdentification().addAll(listIdentificacionReferencia);
			detallista.setOrderIdentification(ordenIdentificacion);
		}

		if (detallistaDTO.getAdditionalInformation() == null
				|| detallistaDTO.getAdditionalInformation().getReferenceIdentification() == null
				|| detallistaDTO.getAdditionalInformation().getReferenceIdentification().isEmpty()) {
			throw new BusinessException(HttpStatus.BAD_REQUEST,
					"NT | " + claveProducto + " La información adicional es requerida.");
		} else {
			List<AdditionalInformation.ReferenceIdentification> listIdentificacionReferencia = new ArrayList<>();

			detallistaDTO.getAdditionalInformation().getReferenceIdentification().stream().forEach(item -> {
				AdditionalInformation.ReferenceIdentification referencia = new AdditionalInformation.ReferenceIdentification();
				referencia.setType(item.getType());
				referencia.setValue(item.getValue());
				listIdentificacionReferencia.add(referencia);
			});
			detallista.setAdditionalInformation(new AdditionalInformation());
			detallista.getAdditionalInformation().getReferenceIdentification().addAll(listIdentificacionReferencia);
		}

		if (detallistaDTO.getDeliveryNote() != null) {
			if (detallistaDTO.getDeliveryNote().getReferenceIdentification() == null
					|| detallistaDTO.getDeliveryNote().getReferenceIdentification().isEmpty()) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
						+ " El número de folio de la informacion de recepcion de mercancia es requerido.");
			}
			detallista.setDeliveryNote(new Detallista.DeliveryNote());
			detallista.getDeliveryNote().getReferenceIdentification()
					.addAll(detallistaDTO.getDeliveryNote().getReferenceIdentification());
			detallista.getDeliveryNote()
					.setReferenceDate(detallistaDTO.getDeliveryNote().getReferenceDate() != null
								? validarFecha(detallistaDTO.getDeliveryNote().getReferenceDate())
								: null);
		}

		if (detallistaDTO.getBuyer() == null || detallistaDTO.getBuyer().getGln() == null
				|| detallistaDTO.getBuyer().getContactInformation() == null) {
			throw new BusinessException(HttpStatus.BAD_REQUEST,
					"NT | " + claveProducto + " La información del comprador es requerida.");
		}

		detallista.setBuyer(new Detallista.Buyer());
		detallista.getBuyer().setContactInformation(new Detallista.Buyer.ContactInformation());
		detallista.getBuyer().getContactInformation()
				.setPersonOrDepartmentName(new Detallista.Buyer.ContactInformation.PersonOrDepartmentName());

		detallista.getBuyer().setGln(detallistaDTO.getBuyer().getGln());

		if (detallistaDTO.getBuyer().getContactInformation().getPersonOrDepartmentName() == null
			|| detallistaDTO.getBuyer().getContactInformation().getPersonOrDepartmentName().getText() == null) {

			throw new BusinessException(HttpStatus.BAD_REQUEST,
					"NT | " + claveProducto + " La información del contacto de compras es requerida.");
		}

		detallista.getBuyer().getContactInformation().getPersonOrDepartmentName()
				.setText(detallistaDTO.getBuyer().getContactInformation().getPersonOrDepartmentName().getText());

		if (detallistaDTO.getSeller() != null) {

			if (detallistaDTO.getSeller().getGln() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST,
						"NT | " + claveProducto + " El número global de localización del vendedor es requerido.");
			}

			if (detallistaDTO.getSeller().getAlternatePartyIdentification() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
						+ " El código para identificar el tipo de identificación secundaria es requerido.");
			}
			if (detallistaDTO.getSeller().getAlternatePartyIdentification().getType() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST,
						"NT | " + claveProducto + " El tipo de identificación secundaria es requerida.");
			}

			detallista.setSeller(new Detallista.Seller());
			detallista.getSeller()
					.setAlternatePartyIdentification(new Detallista.Seller.AlternatePartyIdentification());
			detallista.getSeller().setGln(detallistaDTO.getSeller().getGln());
			detallista.getSeller().getAlternatePartyIdentification()
					.setType(detallistaDTO.getSeller().getAlternatePartyIdentification().getType());
			detallista.getSeller().getAlternatePartyIdentification()
					.setValue(detallistaDTO.getSeller().getAlternatePartyIdentification().getValue());
		}

		if (detallistaDTO.getShipTo() != null && detallistaDTO.getShipTo().getGln() != null) {
			ShipTo envio = new ShipTo();
			envio.setGln(detallistaDTO.getShipTo().getGln());

			if (detallistaDTO.getShipTo().getNameAndAddress() != null) {
				NameAndAddress nombreDireccion = new NameAndAddress();
				List<JAXBElement<String>> listNameAndStreetAddressOneAndCity = new ArrayList<>();

				if (detallistaDTO.getShipTo().getNameAndAddress().getName() != null) {
					// Crear elemento para 'name'
					JAXBElement<String> nameElement = new JAXBElement<>(
							new QName("http://www.sat.gob.mx/detallista", "name"), String.class,
							detallistaDTO.getShipTo().getNameAndAddress().getName());
					listNameAndStreetAddressOneAndCity.add(nameElement);
				}
				if (detallistaDTO.getShipTo().getNameAndAddress().getStreetAddressOne() != null) {

					// Crear elemento para 'streetAddressOne'
					JAXBElement<String> streetAddressOneElement = new JAXBElement<>(
							new QName("http://www.sat.gob.mx/detallista", "streetAddressOne"), String.class,
							detallistaDTO.getShipTo().getNameAndAddress().getStreetAddressOne());
					listNameAndStreetAddressOneAndCity.add(streetAddressOneElement);
				}
				if (detallistaDTO.getShipTo().getNameAndAddress().getCity() != null) {
					// Crear elemento para 'city'
					JAXBElement<String> cityElement = new JAXBElement<>(
							new QName("http://www.sat.gob.mx/detallista", "city"), String.class,
							detallistaDTO.getShipTo().getNameAndAddress().getCity());
					listNameAndStreetAddressOneAndCity.add(cityElement);
				}

				if (detallistaDTO.getShipTo().getNameAndAddress().getPostalCode() != null) {
					// Crear elemento para 'postalCode'
					JAXBElement<String> postalCodeElement = new JAXBElement<>(
							new QName("http://www.sat.gob.mx/detallista", "postalCode"), String.class,
							detallistaDTO.getShipTo().getNameAndAddress().getPostalCode());
					listNameAndStreetAddressOneAndCity.add(postalCodeElement);
				}

				nombreDireccion.getNameAndStreetAddressOneAndCity().addAll(listNameAndStreetAddressOneAndCity);
				envio.setNameAndAddress(nombreDireccion);
				detallista.setShipTo(envio);
			}
		}

		if (detallistaDTO.getInvoiceCreator() != null) {

			detallista.setInvoiceCreator(new InvoiceCreator());

			if (detallistaDTO.getInvoiceCreator().getAlternatePartyIdentification() != null) {
				InvoiceCreator.AlternatePartyIdentification identificacionAlternativa = new InvoiceCreator.AlternatePartyIdentification();

				if (detallistaDTO.getInvoiceCreator().getAlternatePartyIdentification().getType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El tipo de identificación secundaria que se asignó al provedor es requerida.");
				}

				identificacionAlternativa
						.setType(detallistaDTO.getInvoiceCreator().getAlternatePartyIdentification().getType() != null
								? detallistaDTO.getInvoiceCreator().getAlternatePartyIdentification().getType()
								: null);
				identificacionAlternativa
						.setValue(detallistaDTO.getInvoiceCreator().getAlternatePartyIdentification().getValue() != null
								? detallistaDTO.getInvoiceCreator().getAlternatePartyIdentification().getValue()
								: null);

				detallista.getInvoiceCreator().setAlternatePartyIdentification(identificacionAlternativa);
			}

			InvoiceCreator.NameAndAddress direccion = new InvoiceCreator.NameAndAddress();
			if (detallistaDTO.getInvoiceCreator().getNameAndAddress() != null) {

				direccion.setName(detallistaDTO.getInvoiceCreator().getNameAndAddress().getName() != null
						? detallistaDTO.getInvoiceCreator().getNameAndAddress().getName()
						: null);
				direccion.setCity(detallistaDTO.getInvoiceCreator().getNameAndAddress().getCity() != null
						? detallistaDTO.getInvoiceCreator().getNameAndAddress().getCity()
						: null);
				direccion.setPostalCode(detallistaDTO.getInvoiceCreator().getNameAndAddress().getPostalCode() != null
						? detallistaDTO.getInvoiceCreator().getNameAndAddress().getPostalCode()
						: null);
				direccion.setStreetAddressOne(
						detallistaDTO.getInvoiceCreator().getNameAndAddress().getStreetAddressOne() != null
								? detallistaDTO.getInvoiceCreator().getNameAndAddress().getStreetAddressOne()
								: null);
			}

			detallista.setInvoiceCreator(new Detallista.InvoiceCreator());
			detallista.getInvoiceCreator()
					.setGln(detallistaDTO.getInvoiceCreator().getGln() != null
							? detallistaDTO.getInvoiceCreator().getGln()
							: null);
			detallista.getInvoiceCreator().setNameAndAddress(direccion);
		}

		if (detallistaDTO.getCustoms() != null && !detallistaDTO.getCustoms().isEmpty()) {

			List<Customs> listCustom = new ArrayList<>();
			detallistaDTO.getCustoms().stream().forEach(item -> {
				Customs custom = new Customs();
				custom.setGln(item.getGln());
				listCustom.add(custom);
			});
			detallista.getCustoms().addAll(listCustom);
		}

		if (detallistaDTO.getCurrency() != null && !detallistaDTO.getCurrency().isEmpty()) {

			for (CFDI.Detallista.Currency currency :detallistaDTO.getCurrency()) {
				if (currency.getCurrencyISOCode()==null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El código de la moneda para detallar la relación de facturas es requerido.");
				}
				if (currency.getCurrencyFunction() == null || currency.getCurrencyFunction().isEmpty()) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " La función de divisa es requerida.");
				}
			}

			List<Currency> listCurrency = new ArrayList<>();
			detallistaDTO.getCurrency().stream().forEach(item -> {

				Currency currency = new Currency();
				currency.setCurrencyISOCode(item.getCurrencyISOCode() != null
						? item.getCurrencyISOCode()
						: null);
				currency.setCurrencyFunction(new ArrayList<>());
				currency.getCurrencyFunction().addAll(item.getCurrencyFunction());
				currency.setRateOfChange(item.getRateOfChange());

				listCurrency.add(currency);
			});

			detallista.getCurrency().addAll(listCurrency);
		}

		if (detallistaDTO.getPaymentTerms() != null) {

			TimePeriodDue periodoTiempo = new TimePeriodDue();
			NetPayment condicionPago = new NetPayment();
			PaymentTimePeriod periodoPago = new PaymentTimePeriod();

			if (detallistaDTO.getPaymentTerms().getNetPayment() != null) {

				if (detallistaDTO.getPaymentTerms().getNetPayment().getNetPaymentTermsType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " Las condiciones de pago son requeridas.");
				}

				condicionPago.setNetPaymentTermsType(
						detallistaDTO.getPaymentTerms().getNetPayment().getNetPaymentTermsType());

				if (detallistaDTO.getPaymentTerms().getNetPayment().getPaymentTimePeriod() != null) {

					if (detallistaDTO.getPaymentTerms().getNetPayment().getPaymentTimePeriod().getTimePeriodDue() == null
					|| detallistaDTO.getPaymentTerms().getNetPayment().getPaymentTimePeriod().getTimePeriodDue().getTimePeriod() == null
					|| detallistaDTO.getPaymentTerms().getNetPayment().getPaymentTimePeriod().getTimePeriodDue().getValue() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " Los datos del tiempo de pago son requeridos.");
					}

					periodoTiempo.setTimePeriod(
							detallistaDTO.getPaymentTerms().getNetPayment().getPaymentTimePeriod().getTimePeriodDue().getTimePeriod());
					periodoTiempo.setValue(detallistaDTO.getPaymentTerms().getNetPayment().getPaymentTimePeriod()
							.getTimePeriodDue().getValue());

					periodoPago.setTimePeriodDue(periodoTiempo);
					condicionPago.setPaymentTimePeriod(periodoPago);
				}

				detallista.setPaymentTerms(new PaymentTerms());
				detallista.getPaymentTerms().setNetPayment(condicionPago);
			}

			if (detallistaDTO.getPaymentTerms().getDiscountPayment() != null) {

				if (detallistaDTO.getPaymentTerms().getDiscountPayment().getDiscountType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El calificador de porcentajes es requerido.");
				}

				if (detallistaDTO.getPaymentTerms().getDiscountPayment().getPercentage() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El valor de los porcentajes es requerido.");
				}

				if (detallista.getPaymentTerms() == null) {
					detallista.setPaymentTerms(new PaymentTerms());
				}
				detallista.getPaymentTerms().setDiscountPayment(new DiscountPayment());
				detallista.getPaymentTerms().getDiscountPayment()
						.setDiscountType(detallistaDTO.getPaymentTerms().getDiscountPayment().getDiscountType());
				detallista.getPaymentTerms().getDiscountPayment()
						.setPercentage(detallistaDTO.getPaymentTerms().getDiscountPayment().getPercentage());
			}
			if (detallista.getPaymentTerms() == null) {
				detallista.setPaymentTerms(new PaymentTerms());
			}
			detallista.getPaymentTerms()
					.setPaymentTermsEvent(detallistaDTO.getPaymentTerms().getPaymentTermsEvent() != null
							? detallistaDTO.getPaymentTerms().getPaymentTermsEvent()
							: null);
			detallista.getPaymentTerms()
					.setPaymentTermsRelationTime(detallistaDTO.getPaymentTerms().getPaymentTermsRelationTime() != null
							? detallistaDTO.getPaymentTerms().getPaymentTermsRelationTime()
							: null);
		}

		detallista.setShipmentDetail(new Detallista.ShipmentDetail());

		// Se especifica la informacion de los cargos y descuentos
		if (detallistaDTO.getAllowanceCharge() != null && !detallistaDTO.getAllowanceCharge().isEmpty()) {

			List<AllowanceCharge> listCargosDescuentos = new ArrayList<>();

			for (com.nexttech.dto.facto.util.dto.CFDI.Detallista.AllowanceCharge item : detallistaDTO
					.getAllowanceCharge()) {

				AllowanceCharge cargoDescuento = new AllowanceCharge();

				if (item.getAllowanceChargeType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " Indicador de cargo o descuento es requerido.");
				}

				if (item.getSettlementType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " La imputación del descuento o cargo es requerido.");
				}
				cargoDescuento.setAllowanceChargeType(item.getAllowanceChargeType());

				cargoDescuento.setSettlementType(item.getSettlementType());

				cargoDescuento.setSequenceNumber(item.getSequenceNumber() != null ? item.getSequenceNumber() : null);
				cargoDescuento.setSpecialServicesType(
						item.getSpecialServicesType() != null ? item.getSpecialServicesType() : null);

				if (item.getMonetaryAmountOrPercentage() != null
						&& item.getMonetaryAmountOrPercentage().getRate() != null) {

					if (item.getMonetaryAmountOrPercentage().getRate().getBase() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " La tarifa es requerida.");
					}

					Rate tarifa = new Rate();
					tarifa.setBase(item.getMonetaryAmountOrPercentage().getRate().getBase());
					tarifa.setPercentage(item.getMonetaryAmountOrPercentage().getRate().getPercentage() != null
							? item.getMonetaryAmountOrPercentage().getRate().getPercentage()
							: BigDecimal.ZERO);

					cargoDescuento.setMonetaryAmountOrPercentage(new MonetaryAmountOrPercentage());
					cargoDescuento.getMonetaryAmountOrPercentage().setRate(new Rate());
					cargoDescuento.getMonetaryAmountOrPercentage().setRate(tarifa);

				}

				listCargosDescuentos.add(cargoDescuento);

			}
			detallista.getAllowanceCharge().addAll(listCargosDescuentos);
		}

		// Se agrega la informacion de la linea de detalle de la factura
		if (detallistaDTO.getLineItem() != null && !detallistaDTO.getLineItem().isEmpty()) {
			detallista.getLineItem().addAll(agregarLineaDetalle(detallistaDTO, detallista, claveProducto));
		}

		if (detallistaDTO.getTotalAmount() != null && detallistaDTO.getTotalAmount().getAmount() != null) {
			TotalAmount montoTotal = new TotalAmount();
			montoTotal.setAmount(detallistaDTO.getTotalAmount().getAmount());
			detallista.setTotalAmount(montoTotal);
		}

		if (detallistaDTO.getTotalAllowanceCharge() != null && !detallistaDTO.getTotalAllowanceCharge().isEmpty()) {
			detallista.getTotalAllowanceCharge().addAll(agregarMontosTotales(detallistaDTO, detallista, claveProducto));
		}

		return detallista;
	}

	public XMLGregorianCalendar validarFecha(Date fecha) {
		XMLGregorianCalendar xmlDate = null;
		GregorianCalendar gc = new GregorianCalendar();
		gc.setTime(fecha);

		try {
			xmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar(gc);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return xmlDate;
	}

	/**
	 * Metodo que agrega la informacion del nodo de linea de detalle del complemento
	 * detallista
	 * 
	 * @param detallistaDTO
	 * @return
	 * @throws BusinessException
	 */
	public List<LineItem> agregarLineaDetalle(com.nexttech.dto.facto.util.dto.CFDI.Detallista detallistaDTO,
			Detallista detallista, String claveProducto) throws BusinessException {
		List<LineItem> listLineItem = new ArrayList<>();

		for (com.nexttech.dto.facto.util.dto.CFDI.Detallista.LineItem item : detallistaDTO.getLineItem()) {
			LineItem linea = new LineItem();
			linea.setType(item.getType() != null ? item.getType() : null);
			linea.setNumber(item.getNumber() != null ? item.getNumber() : null);

			if (item.getTradeItemIdentification() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST,
						"NT | " + claveProducto + " La identificación de cada artículo es requerida.");
			}

			if (item.getTradeItemIdentification().getGtin() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST,
						"NT | " + claveProducto + " El código EAN del artículo solicitado es requerido.");
			}

			TradeItemIdentification identificacion = new TradeItemIdentification();
			identificacion.setGtin(item.getTradeItemIdentification().getGtin());
			linea.setTradeItemIdentification(identificacion);

			if (item.getAlternateTradeItemIdentification() != null
					&& !item.getAlternateTradeItemIdentification().isEmpty()) {

				List<AlternateTradeItemIdentification> listIdentificacion = new ArrayList<>();
				item.getAlternateTradeItemIdentification().stream().forEach(subItem -> {
					if (subItem.getType() != null && !subItem.getType().equals("") && subItem.getValue() != null && !subItem.getValue().equals("")) {
						AlternateTradeItemIdentification identificacionAdicional = new AlternateTradeItemIdentification();
						identificacionAdicional.setType(subItem.getType());
						identificacionAdicional.setValue(subItem.getValue());
						listIdentificacion.add(identificacionAdicional);
					}
				});

				linea.getAlternateTradeItemIdentification().addAll(listIdentificacion);
			}

			if (item.getTradeItemDescriptionInformation() != null) {
				if (item.getTradeItemDescriptionInformation().getLongText() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " La descripción del artículo es requerida.");
				}

				TradeItemDescriptionInformation descripcion = new TradeItemDescriptionInformation();
				descripcion.setLanguage(LENGUAJE);
				descripcion.setLongText(item.getTradeItemDescriptionInformation().getLongText());

				linea.setTradeItemDescriptionInformation(descripcion);
			}

			if (item.getInvoicedQuantity() == null || item.getInvoicedQuantity().getUnitOfMeasure() == null
					|| item.getInvoicedQuantity().getValue() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST,
						"NT | " + claveProducto + " La cantidad faturada del producto es requerida.");
			}

			InvoicedQuantity cantidadFacturada = new InvoicedQuantity();
			cantidadFacturada.setUnitOfMeasure(item.getInvoicedQuantity().getUnitOfMeasure());
			cantidadFacturada.setValue(item.getInvoicedQuantity().getValue());

			linea.setInvoicedQuantity(cantidadFacturada);

			if (item.getAditionalQuantity() != null) {
				for (CFDI.Detallista.AditionalQuantity aditionalQuantity: item.getAditionalQuantity()) {
					if (aditionalQuantity.getQuantityType() == null || aditionalQuantity.getValue() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " El codigo de tipo de cantidad adicional es requerido.");
					}
				}

				List<AditionalQuantity> listCantidadAdicional = new ArrayList<>();
				item.getAditionalQuantity().stream().forEach(subItem -> {
					AditionalQuantity cantidadFacturadaAdicional = new AditionalQuantity();
					cantidadFacturadaAdicional.setQuantityType(subItem.getQuantityType());
					cantidadFacturadaAdicional.setValue(subItem.getValue());
					listCantidadAdicional.add(cantidadFacturadaAdicional);
				});

				linea.getAditionalQuantity().addAll(listCantidadAdicional);
			}

			if (item.getGrossPrice() != null) {

				if (item.getGrossPrice().getAmount() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El precio bruto del articulo es requerido.");
				}

				linea.setGrossPrice(new GrossPrice());
				linea.getGrossPrice().setAmount(item.getGrossPrice().getAmount());
			}

			if (item.getNetPrice() != null) {

				if (item.getNetPrice().getAmount() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " El precio neto del articulo es requerido.");
				}
				linea.setNetPrice(new NetPrice());
				linea.getNetPrice().setAmount(item.getNetPrice().getAmount());
			}

			if (item.getAdditionalInformation() != null
					&& item.getAdditionalInformation().getReferenceIdentification() != null
					&& !item.getAdditionalInformation().getReferenceIdentification().isEmpty()) {

				for (CFDI.Detallista.ReferenceIdentification referenceIdentification: item.getAdditionalInformation().getReferenceIdentification()) {
					if (referenceIdentification.getType() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " El tipo de referencia es requerido.");
					}
				}

				item.getAdditionalInformation().getReferenceIdentification().stream().forEach(subItem -> {
					com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AdditionalInformation.ReferenceIdentification referencia = new com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AdditionalInformation.ReferenceIdentification();
					referencia.setType(subItem.getType());
					referencia.setValue(subItem.getValue());
					linea.setAdditionalInformation(
							new com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AdditionalInformation());
					linea.getAdditionalInformation().setReferenceIdentification(referencia);
				});

			}

			if (item.getCustoms() != null && !item.getCustoms().isEmpty()) {

				for (CFDI.Detallista.CustomsLineItem customs : item.getCustoms()) {
					if (customs.getAlternatePartyIdentification() == null || customs.getAlternatePartyIdentification().getType() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " La identificacion del no. pedimiento es requerida.");
					}

					if (customs.getReferenceDate() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " La fecha del pedimiento es requerida.");
					}

					if (customs.getNameAndAddress() == null || customs.getNameAndAddress().getName() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " El nombre y dirección de la aduana es requerido.");
					}
				}

				List<com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.Customs> listCustom = new ArrayList<>();
				item.getCustoms().forEach(subItem -> {
					com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.Customs custom = new com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.Customs();

					custom.setGln(subItem.getGln() != null ? subItem.getGln() : null);
					custom.setAlternatePartyIdentification(new LineItem.Customs.AlternatePartyIdentification());
					custom.getAlternatePartyIdentification().setType(subItem.getAlternatePartyIdentification().getType());
					custom.getAlternatePartyIdentification().setValue(subItem.getAlternatePartyIdentification().getValue());
					custom.setReferenceDate(subItem.getReferenceDate());
					custom.setNameAndAddress(new LineItem.Customs.NameAndAddress());
					custom.getNameAndAddress().setName(subItem.getNameAndAddress().getName());

					listCustom.add(custom);
				});

				linea.getCustoms().addAll(listCustom);
			}

			if (item.getLogisticUnits() != null) {

				if (item.getLogisticUnits().getSerialShippingContainerCode() == null
						|| item.getLogisticUnits().getSerialShippingContainerCode().getType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " Los rangos de identificación de productos son requeridos.");
				}

				com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.LogisticUnits.SerialShippingContainerCode envio = new com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.LogisticUnits.SerialShippingContainerCode();
				envio.setType(item.getLogisticUnits().getSerialShippingContainerCode().getType());
				envio.setValue(item.getLogisticUnits().getSerialShippingContainerCode().getValue());

				linea.setLogisticUnits(new LogisticUnits());
				linea.getLogisticUnits().setSerialShippingContainerCode(envio);
			}

			if (item.getPalletInformation() != null) {

				if (item.getPalletInformation().getPalletQuantity() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " EL numero de paquetes es requerido.");
				}

				if (item.getPalletInformation().getDescription() == null
						|| item.getPalletInformation().getDescription().getType() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " La descripcion del empaquetado es requerida.");
				}

				if (item.getPalletInformation().getTransport() == null
						|| item.getPalletInformation().getTransport().getMethodOfPayment() == null) {
					throw new BusinessException(HttpStatus.BAD_REQUEST,
							"NT | " + claveProducto + " La descripcion del transporte es requerida.");
				}

				PalletInformation informacionEmpaquetado = new PalletInformation();
				Description descripcion = new Description();
				Transport transporte = new Transport();

				descripcion.setType(item.getPalletInformation().getDescription().getType());
				descripcion.setValue(item.getPalletInformation().getDescription().getValue());

				transporte.setMethodOfPayment(item.getPalletInformation().getTransport().getMethodOfPayment());

				informacionEmpaquetado.setPalletQuantity(item.getPalletInformation().getPalletQuantity());
				informacionEmpaquetado.setDescription(descripcion);
				informacionEmpaquetado.setTransport(transporte);

				linea.setPalletInformation(informacionEmpaquetado);
			}

			if (item.getExtendedAttributes() != null) {

				if (item.getExtendedAttributes().getLotNumber() == null
						|| item.getExtendedAttributes().getLotNumber().isEmpty()) {
					throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
							+ " El numero de lote es requerido.");
				}

				List<LotNumber> listaLote = new ArrayList<>();
				item.getExtendedAttributes().getLotNumber().forEach(numero -> {
					LotNumber lote = new LotNumber();
					lote.setValue(numero.getValue() != null ? numero.getValue() : null);
					lote.setProductionDate(numero.getProductionDate() != null
							? validarFecha(numero.getProductionDate())
							: null);

					listaLote.add(lote);
				});

				linea.setExtendedAttributes(new ExtendedAttributes());
				linea.getExtendedAttributes().getLotNumber().addAll(listaLote);
			}

			if (item.getAllowanceCharge() != null && !item.getAllowanceCharge().isEmpty()) {

				List<com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AllowanceCharge> listaCargoDescuentos = new ArrayList<>();
				for (com.nexttech.dto.facto.util.dto.CFDI.Detallista.AllowanceCharge cargo : item
						.getAllowanceCharge()) {

					if (cargo.getAllowanceChargeType() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
								+ " El atributo para especificar el cargo o descuento es requerido.");
					}

					if (cargo.getMonetaryAmountOrPercentage() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
								+ " La cantidad monetaria o descuento por linea de articulo es requerida.");
					}

					com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AllowanceCharge cargoDescuento = new com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AllowanceCharge();
					cargoDescuento.setAllowanceChargeType(cargo.getAllowanceChargeType());
					cargoDescuento
							.setSettlementType(cargo.getSettlementType() != null ? cargo.getSettlementType() : null);
					cargoDescuento
							.setSequenceNumber(cargo.getSequenceNumber() != null ? cargo.getSequenceNumber() : null);
					cargoDescuento.setSpecialServicesType(
							cargo.getSpecialServicesType() != null ? cargo.getSpecialServicesType() : null);

					if (cargo.getMonetaryAmountOrPercentage().getPercentagePerUnit() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " El porcentaje del cargo o descuento es requerido.");
					}

					com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage cantidadMonetaria = new com.ntgroup.emision.sistemafacturacion.dto.Detallista.LineItem.AllowanceCharge.MonetaryAmountOrPercentage();
					cantidadMonetaria
							.setPercentagePerUnit(cargo.getMonetaryAmountOrPercentage().getPercentagePerUnit());

					if (cargo.getMonetaryAmountOrPercentage().getRatePerUnit() != null) {
						if (cargo.getMonetaryAmountOrPercentage().getRatePerUnit().getAmountPerUnit() == null) {
							throw new BusinessException(HttpStatus.BAD_REQUEST,
									"NT | " + claveProducto + " El importe monetario del cargo es requerido.");
						}

						RatePerUnit tarifaUnidad = new RatePerUnit();
						tarifaUnidad.setAmountPerUnit(cargo.getMonetaryAmountOrPercentage().getRatePerUnit().getAmountPerUnit());
						cantidadMonetaria.setRatePerUnit(tarifaUnidad);
					}

					cargoDescuento.setMonetaryAmountOrPercentage(cantidadMonetaria);
					listaCargoDescuentos.add(cargoDescuento);
				}

				linea.getAllowanceCharge().addAll(listaCargoDescuentos);

			}

			if (item.getTradeItemTaxInformation() != null && !item.getTradeItemTaxInformation().isEmpty()) {

				List<TradeItemTaxInformation> listInformacionImpuestos = new ArrayList<>();
				for (com.nexttech.dto.facto.util.dto.CFDI.Detallista.TradeItemTaxInformation impuesto : item
						.getTradeItemTaxInformation()) {
					TradeItemTaxInformation informacionImpuestos = new TradeItemTaxInformation();

					if (impuesto.getTaxTypeDescription() == null) {
						throw new BusinessException(HttpStatus.BAD_REQUEST,
								"NT | " + claveProducto + " El porcentaje del cargo o descuento es requerido.");
					}

					informacionImpuestos.setTaxTypeDescription(impuesto.getTaxTypeDescription());
					informacionImpuestos.setReferenceNumber(
							impuesto.getReferenceNumber() != null ? impuesto.getReferenceNumber() : null);
					informacionImpuestos
							.setTaxCategory(impuesto.getTaxCategory() != null ? impuesto.getTaxCategory() : null);

					if (impuesto.getTradeItemTaxAmount() != null) {

						if (impuesto.getTradeItemTaxAmount().getTaxAmount() == null) {
							throw new BusinessException(HttpStatus.BAD_REQUEST,
									"NT | " + claveProducto + " El porcentaje del impuesto es requerido.");
						}

						if (impuesto.getTradeItemTaxAmount().getTaxPercentage() == null) {
							throw new BusinessException(HttpStatus.BAD_REQUEST,
									"NT | " + claveProducto + " El monto del impuesto es requerido.");
						}

						TradeItemTaxAmount montoImpuesto = new TradeItemTaxAmount();
						montoImpuesto.setTaxAmount(impuesto.getTradeItemTaxAmount().getTaxAmount());
						montoImpuesto.setTaxPercentage(impuesto.getTradeItemTaxAmount().getTaxPercentage());

						informacionImpuestos.setTradeItemTaxAmount(montoImpuesto);
					}

					listInformacionImpuestos.add(informacionImpuestos);
				}

				linea.getTradeItemTaxInformation().addAll(listInformacionImpuestos);

			}

			if (item.getTotalLineAmount() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
						+ " El nodo que especifica los importes monetarios por línea de articulo es requerido.");
			}

			if (item.getTotalLineAmount().getNetAmount() == null
					|| item.getTotalLineAmount().getNetAmount().getAmount() == null) {
				throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto
						+ " El nodo que especifica los importes neto de la línea de articulo es requerido.");
			}

			TotalLineAmount cantidadTotal = new TotalLineAmount();
			GrossAmount montoBruto = new GrossAmount();
			NetAmount montoNeto = new NetAmount();

			montoBruto.setAmount(item.getTotalLineAmount().getGrossAmount() != null
					&& item.getTotalLineAmount().getGrossAmount().getAmount() != null
							? item.getTotalLineAmount().getGrossAmount().getAmount()
							: BigDecimal.ZERO);
			montoNeto.setAmount(item.getTotalLineAmount().getNetAmount().getAmount());

			cantidadTotal.setGrossAmount(montoBruto);
			cantidadTotal.setNetAmount(montoNeto);
			linea.setTotalLineAmount(cantidadTotal);

			listLineItem.add(linea);
		}

		return listLineItem;
	}

	/**
	 * Metodo que sirve para agregar la lista de los montos totales de los cargos o
	 * descuentos
	 * 
	 * @param detallistaDTO
	 * @param detallista
	 * @param claveProducto
	 * @return
	 * @throws BusinessException
	 */
	public List<TotalAllowanceCharge> agregarMontosTotales(
			com.nexttech.dto.facto.util.dto.CFDI.Detallista detallistaDTO, Detallista detallista, String claveProducto)
			throws BusinessException {
		List<TotalAllowanceCharge> listMontosTotales = new ArrayList<>();

		try {

			List<TotalAllowanceCharge> listCargoTotal = new ArrayList<>();
			detallistaDTO.getTotalAllowanceCharge().stream().forEach(item -> {
				if (item.getAllowanceOrChargeType() == null) {
					throw new RuntimeException("NT | " + claveProducto
							+ " El atributo para especificar los cargos o descuentos consolidados es requerido.");
				}

				TotalAllowanceCharge cargoTotal = new TotalAllowanceCharge();
				cargoTotal.setAllowanceOrChargeType(item.getAllowanceOrChargeType());
				cargoTotal.setSpecialServicesType(
						item.getSpecialServicesType() != null ? item.getSpecialServicesType() : null);
				cargoTotal.setAmount(item.getAmount() != null ? item.getAmount() : BigDecimal.ZERO);

				listCargoTotal.add(cargoTotal);
			});

			listMontosTotales.addAll(listCargoTotal);

		} catch (Exception e) {
			throw new BusinessException(HttpStatus.BAD_REQUEST, "Error: " + e.getMessage());
		}

		return listMontosTotales;
	}

}
