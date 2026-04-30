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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

import com.google.api.client.util.Strings;
import com.ntgroup.emision.sistemafacturacion.dto.CEstado;
import com.ntgroup.emision.sistemafacturacion.dto.Nomina;
import com.ntgroup.emision.sistemafacturacion.dto.Nomina.Receptor;
import com.nexttech.dto.facto.util.dto.CFDI;

import org.springframework.stereotype.Service;

@Service
public class NominaServiceImpl implements NominaService{

    @Override
    public Nomina getComplementoNomina(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, String claveProducto){
        Nomina objNomina = new Nomina();
        objNomina.setVersion("1.2");
        objNomina.setTipoNomina(nominaDto.getTipoNomina().name());
        objNomina.setFechaPago(getXmlGregorianDateFecha(nominaDto.getFechaPago()));
        objNomina.setFechaInicialPago(getXmlGregorianDateFecha(nominaDto.getFechaInicialPago()));
        objNomina.setFechaFinalPago(getXmlGregorianDateFecha(nominaDto.getFechaFinalPago()));
        objNomina.setNumDiasPagados(nominaDto.getNumDiasPagados());

            /**
             * Emisor nomina
             */
            Nomina.Emisor emisorNomina = new Nomina.Emisor();
            emisorNomina.setRegistroPatronal(nominaDto.getEmisor().getRegistroPatronal());
            objNomina.setEmisor(emisorNomina);
            /**
             * Termina llenado de Emisor
             */
            Receptor receptorNomina = getReceptor(nominaDto);
            objNomina.setReceptor(receptorNomina);
            /**
             * Termina de llaner objeto Receptor
             */
            /**
             * Tipo Percepciones
             */
            getPercepciones(nominaDto, objNomina);
            getDeducciones(nominaDto, objNomina);
            getIncapacidad(nominaDto, objNomina);
            getTipoPago(nominaDto, objNomina);

        return objNomina;
    }

    @Override
    public XMLGregorianCalendar getXmlGregorianDateFecha(Date fechaIn) {
        XMLGregorianCalendar xmlDate = null;

        try {
            String FORMATER = "yyyy-MM-dd";
            SimpleDateFormat mdyFormat = new SimpleDateFormat(FORMATER);
            String mdy = mdyFormat.format(fechaIn);
            Date date = new SimpleDateFormat(FORMATER).parse(mdy);
            DateFormat format = new SimpleDateFormat(FORMATER);
            xmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar(format.format(date));
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return xmlDate;
    }

    /**
     * Método para agregar receptor a la nómina
     */
    @Override
    public Receptor getReceptor(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto) {
        Nomina.Receptor receptorNomina = new Nomina.Receptor();
        receptorNomina.setNumEmpleado(nominaDto.getReceptor().getNumEmpleado());
        receptorNomina.setCurp(nominaDto.getReceptor().getCurp());
        receptorNomina.setTipoRegimen(nominaDto.getReceptor().getTipoRegimen());
        
        if (!Strings.isNullOrEmpty(nominaDto.getReceptor().getNumSeguridadSocial())) {
            receptorNomina.setNumSeguridadSocial(nominaDto.getReceptor().getNumSeguridadSocial());
        }
        if (!Strings.isNullOrEmpty(nominaDto.getReceptor().getDepartamento())) {
            receptorNomina.setDepartamento(nominaDto.getReceptor().getDepartamento());
        }
        if (nominaDto.getReceptor().getCuentaBancaria() != null) {
            receptorNomina.setCuentaBancaria(nominaDto.getReceptor().getCuentaBancaria().toString());
        }
        if (!Strings.isNullOrEmpty(nominaDto.getReceptor().getBanco())) {
            receptorNomina.setBanco(nominaDto.getReceptor().getBanco());
        }
        if (nominaDto.getReceptor().getFechaInicioRelLaboral() != null) {
            receptorNomina.setFechaInicioRelLaboral(getXmlGregorianDateFecha(nominaDto.getReceptor().getFechaInicioRelLaboral()));
        }
        if (nominaDto.getReceptor().getAntiguedad() != null && !nominaDto.getReceptor().getAntiguedad().trim().isEmpty()) {
            receptorNomina.setAntigüedad(nominaDto.getReceptor().getAntiguedad().trim());
        }

        if (!Strings.isNullOrEmpty(nominaDto.getReceptor().getPuesto())) {
            receptorNomina.setPuesto(nominaDto.getReceptor().getPuesto());
        }
        if (!Strings.isNullOrEmpty(nominaDto.getReceptor().getTipoContrato())) {
                receptorNomina.setTipoContrato(nominaDto.getReceptor().getTipoContrato());
        }
        receptorNomina.setSindicalizado(nominaDto.getReceptor().getSindicalizado());

        if (!Strings.isNullOrEmpty(nominaDto.getReceptor().getTipoJornada())){
            receptorNomina.setTipoJornada(nominaDto.getReceptor().getTipoJornada());
        }
        receptorNomina.setPeriodicidadPago(nominaDto.getReceptor().getPeriodicidadPago());
        if (nominaDto.getReceptor().getSalarioBaseCotApor() != null) {
            receptorNomina.setSalarioBaseCotApor(nominaDto.getReceptor().getSalarioBaseCotApor());
        }
        if (nominaDto.getReceptor().getRiesgoPuesto() != null) {
            receptorNomina.setRiesgoPuesto(nominaDto.getReceptor().getRiesgoPuesto());
        }
        if (nominaDto.getReceptor().getSalarioDiarioIntegrado() != null) {
            receptorNomina.setSalarioDiarioIntegrado(nominaDto.getReceptor().getSalarioDiarioIntegrado());
        }
        if (nominaDto.getReceptor().getClaveEntFed() != null) {
            CEstado claveEntidad = CEstado.valueOf(nominaDto.getReceptor().getClaveEntFed());
            receptorNomina.setClaveEntFed(claveEntidad.name());
        }
        if (nominaDto.getReceptor().getSubContratacion() != null && nominaDto.getReceptor().getSubContratacion().size() > 0) {
            for (CFDI.Nomina.Receptor.SubContratacion sub : nominaDto.getReceptor().getSubContratacion()) {
                Nomina.Receptor.SubContratacion subcontratacion = new Nomina.Receptor.SubContratacion();
                subcontratacion.setPorcentajeTiempo(sub.getPorcentajeTiempo());
                subcontratacion.setRfcLabora(sub.getRfcLabora());
                receptorNomina.getSubContratacion().add(subcontratacion);
            }
        }
        
        return receptorNomina;
    }

    @Override
    public void getPercepciones(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina) {
        
        if (nominaDto.getPercepciones() != null) {
            if (!nominaDto.getPercepciones().getPercepcion().isEmpty()) {
                objNomina.setPercepciones(new Nomina.Percepciones());
                objNomina.getPercepciones().getPercepcion();
                objNomina.getPercepciones().setTotalSueldos(nominaDto.getPercepciones().getTotalSueldos());
                if(nominaDto.getPercepciones().getTotalSeparacionIndemnizacion() != null){
                    if (nominaDto.getPercepciones().getTotalSeparacionIndemnizacion().doubleValue() > 0) {
                        objNomina.getPercepciones().setTotalSeparacionIndemnizacion(nominaDto.getPercepciones().getTotalSeparacionIndemnizacion());
                    }
                }
                
                if (nominaDto.getPercepciones().getTotalJubilacionPensionRetiro() != null)
                    if (nominaDto.getPercepciones().getTotalJubilacionPensionRetiro().doubleValue() > 0) {
                        objNomina.getPercepciones().setTotalJubilacionPensionRetiro(nominaDto.getPercepciones().getTotalJubilacionPensionRetiro());
                    }
                else
                    objNomina.getPercepciones().setTotalJubilacionPensionRetiro(new BigDecimal(0));
                objNomina.getPercepciones().setTotalExento(nominaDto.getPercepciones().getTotalExento());
                objNomina.getPercepciones().setTotalGravado(nominaDto.getPercepciones().getTotalGravado());

                for (CFDI.Nomina.Percepciones.Percepcion p : nominaDto.getPercepciones().getPercepcion()) {
                    Nomina.Percepciones.Percepcion per = new Nomina.Percepciones.Percepcion();
                    per.setTipoPercepcion(p.getTipoPercepcion());
                    per.setClave(p.getClave());
                    per.setConcepto(p.getConcepto());
                    per.setImporteGravado(p.getImporteGravado());
                    per.setImporteExento(p.getImporteExento());
                    if (p.getAccionesOTitulos()!= null) {
                        if (p.getAccionesOTitulos().getValorMercado() != null && p.getAccionesOTitulos().getPrecioAlOtorgarse() != null) {
                            per.setAccionesOTitulos(new Nomina.Percepciones.Percepcion.AccionesOTitulos());
                            per.getAccionesOTitulos().setPrecioAlOtorgarse(p.getAccionesOTitulos().getPrecioAlOtorgarse());
                            per.getAccionesOTitulos().setValorMercado(p.getAccionesOTitulos().getValorMercado());
                        }
                    }
                    if (p.getHorasExtra() != null && !p.getHorasExtra().isEmpty()) {
                        for (CFDI.Nomina.Percepciones.Percepcion.HorasExtra hre : p.getHorasExtra()) {
                            Nomina.Percepciones.Percepcion.HorasExtra horaExtra = new Nomina.Percepciones.Percepcion.HorasExtra();
                            horaExtra.setDias(hre.getDias());
                            horaExtra.setImportePagado(hre.getImportePagado());
                            horaExtra.setTipoHoras(hre.getTipoHoras());
                            horaExtra.setHorasExtra(hre.getHorasExtra());

                            per.getHorasExtra();
                            per.getHorasExtra().add(horaExtra);

                        }
                    }
                    objNomina.getPercepciones().getPercepcion().add(per);
                }
                /**
                 * Jubilacion
                 */
                if (nominaDto.getPercepciones().getJubilacionPensionRetiro() != null && nominaDto.getPercepciones().getJubilacionPensionRetiro().getIngresoAcumulable() != null
                        && nominaDto.getPercepciones().getJubilacionPensionRetiro().getIngresoNoAcumulable() != null) {
                    Nomina.Percepciones.JubilacionPensionRetiro jubilacion = new Nomina.Percepciones.JubilacionPensionRetiro();
                    jubilacion.setIngresoAcumulable(nominaDto.getPercepciones().getJubilacionPensionRetiro().getIngresoAcumulable());
                    jubilacion.setIngresoNoAcumulable(nominaDto.getPercepciones().getJubilacionPensionRetiro().getIngresoNoAcumulable());
                    jubilacion.setMontoDiario(nominaDto.getPercepciones().getJubilacionPensionRetiro().getMontoDiario());
                    jubilacion.setTotalParcialidad(nominaDto.getPercepciones().getJubilacionPensionRetiro().getTotalParcialidad());
                    jubilacion.setTotalUnaExhibicion(nominaDto.getPercepciones().getJubilacionPensionRetiro().getTotalUnaExhibicion());
                    objNomina.getPercepciones().setJubilacionPensionRetiro(jubilacion);
                }
                /**
                 * indemizacion*
                 */
                if (nominaDto.getPercepciones().getSeparacionIndemnizacion() != null) {
                    Nomina.Percepciones.SeparacionIndemnizacion indemizacion = new Nomina.Percepciones.SeparacionIndemnizacion();
                    indemizacion.setIngresoAcumulable(nominaDto.getPercepciones().getSeparacionIndemnizacion().getIngresoAcumulable());
                    indemizacion.setIngresoNoAcumulable(nominaDto.getPercepciones().getSeparacionIndemnizacion().getIngresoNoAcumulable());
                    indemizacion.setNumAñosServicio(nominaDto.getPercepciones().getSeparacionIndemnizacion().getNumAniosServicio());
                    indemizacion.setTotalPagado(nominaDto.getPercepciones().getSeparacionIndemnizacion().getTotalPagado());
                    indemizacion.setUltimoSueldoMensOrd(nominaDto.getPercepciones().getSeparacionIndemnizacion().getUltimoSueldoMensOrd());
                    objNomina.getPercepciones().setSeparacionIndemnizacion(indemizacion);
                }
            }
            objNomina.setTotalPercepciones(nominaDto.getTotalPercepciones());
        }
    }

	@Override
	public void getDeducciones(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina) {
        if(nominaDto.getDeducciones() != null)
        {
            if (nominaDto.getDeducciones().getDeduccion() != null)
                if(!nominaDto.getDeducciones().getDeduccion().isEmpty()) {
                    
                    objNomina.setDeducciones(new Nomina.Deducciones());
                    objNomina.getDeducciones().setTotalOtrasDeducciones(nominaDto.getDeducciones().getTotalOtrasDeducciones());
                    /**
                     * Validar tipo deducion 002
                     */
                    if (nominaDto.getDeducciones().getTotalImpuestosRetenidos() != null && nominaDto.getDeducciones().getTotalImpuestosRetenidos().doubleValue() > 0) {
                        objNomina.getDeducciones().setTotalImpuestosRetenidos(nominaDto.getDeducciones().getTotalImpuestosRetenidos());
                    }
                    for (CFDI.Nomina.Deducciones.Deduccion p : nominaDto.getDeducciones().getDeduccion()) {
                        Nomina.Deducciones.Deduccion per = new Nomina.Deducciones.Deduccion();
                        per.setTipoDeduccion(p.getTipoDeduccion());
                        per.setClave(p.getClave());
                        per.setConcepto(p.getConcepto());
                        per.setImporte(p.getImporte());
                        objNomina.getDeducciones().getDeduccion().add(per);
                    }
                }
            if (nominaDto.getTotalDeducciones() != null && nominaDto.getTotalDeducciones().doubleValue() > 0) {
                objNomina.setTotalDeducciones(nominaDto.getTotalDeducciones());
            }
        }
		
	}

	@Override
	public void getIncapacidad(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina) {
        if (nominaDto.getIncapacidades() != null)
        {
            if (nominaDto.getIncapacidades().getIncapacidad() != null) {
                if (!nominaDto.getIncapacidades().getIncapacidad().isEmpty()) {
                    objNomina.setIncapacidades(new Nomina.Incapacidades());
                    for (CFDI.Nomina.Incapacidades.Incapacidad i : nominaDto.getIncapacidades().getIncapacidad()) {
                        Nomina.Incapacidades.Incapacidad inp = new Nomina.Incapacidades.Incapacidad();
                        inp.setDiasIncapacidad(i.getDiasIncapacidad());
                        inp.setTipoIncapacidad(String.valueOf(i.getTipoIncapacidad()));
                        inp.setImporteMonetario(i.getImporteMonetario());
                        objNomina.getIncapacidades().getIncapacidad().add(inp);
                    }
                }
            }
        }
	}

	@Override
	public void getTipoPago(com.nexttech.dto.facto.util.dto.CFDI.Nomina nominaDto, Nomina objNomina) {
		if (nominaDto.getOtrosPagos() != null) {
            if (!nominaDto.getOtrosPagos().getOtroPago().isEmpty()) {
                objNomina.setOtrosPagos(new Nomina.OtrosPagos());
                for (CFDI.Nomina.OtrosPagos.OtroPago otroPago : nominaDto.getOtrosPagos().getOtroPago()) {
                    Nomina.OtrosPagos.OtroPago pago = new Nomina.OtrosPagos.OtroPago();
                    pago.setTipoOtroPago(otroPago.getTipoOtroPago());
                    pago.setClave(otroPago.getClave());
                    pago.setConcepto(otroPago.getConcepto());
                    pago.setImporte(otroPago.getImporte());

                    /**
                     * SubsidioAlEmpleo
                     */
                    if (otroPago.getSubsidioAlEmpleo() != null) {
                        Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo subsidio = new Nomina.OtrosPagos.OtroPago.SubsidioAlEmpleo();
                        subsidio.setSubsidioCausado(otroPago.getSubsidioAlEmpleo().getSubsidioCausado());
                        pago.setSubsidioAlEmpleo(subsidio);
                    }
                    /**
                     * SaldosAFavor*
                     */
                    if (otroPago.getCompensacionSaldosAFavor() != null) {
                        Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor saldoFavor = new Nomina.OtrosPagos.OtroPago.CompensacionSaldosAFavor();
                        saldoFavor.setAño(otroPago.getCompensacionSaldosAFavor().getAnio());
                        saldoFavor.setRemanenteSalFav(otroPago.getCompensacionSaldosAFavor().getRemanenteSalFav());
                        saldoFavor.setSaldoAFavor(otroPago.getCompensacionSaldosAFavor().getSaldoAFavor());
                        pago.setCompensacionSaldosAFavor(saldoFavor);
                    }
                    objNomina.getOtrosPagos().getOtroPago().add(pago);
                }
            }
            objNomina.setTotalOtrosPagos(nominaDto.getTotalOtrosPagos());

        }
		
	}
    
}
