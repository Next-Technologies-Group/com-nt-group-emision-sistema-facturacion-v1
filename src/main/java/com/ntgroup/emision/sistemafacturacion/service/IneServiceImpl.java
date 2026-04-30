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

import java.util.Optional;
import java.util.ArrayList;
import com.ntgroup.emision.sistemafacturacion.dto.INE;
import com.nexttech.dto.facto.util.dto.CFDI;
import com.nexttech.exceptionhandlerstarter.exception.BusinessException;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class IneServiceImpl implements IneService{
    private static final String INE_VERSION = "1.1";
    private static final String ORDINARIO = "Ordinario";
    private static final String EJECUTIVO_NACIONAL = "Ejecutivo Nacional";
    private static final String EJECUTIVO_ESTATAL = "Ejecutivo Estatal";
    private static final String DIRECTIVO_ESTATAL = "Directivo Estatal";
    private static final String CAMPANIA = "Campaña";
    private static final String PRECAMPANIA = "Precampaña";
    @Override
    public INE getComplemento(CFDI.Complementos.Ine ineDTO, String claveProducto) throws BusinessException {
        INE complementoIne = new INE();

        if (!Optional.ofNullable(ineDTO.getTipoProceso()).orElse(Strings.EMPTY).isEmpty()) {
            complementoIne.setVersion(INE_VERSION);
            List<INE.Entidad> lstEntidades = new ArrayList<>();

            switch (ineDTO.getTipoProceso()) {
                case ORDINARIO:
                    complementoIne.setTipoProceso(ineDTO.getTipoProceso());

                    if (!Optional.ofNullable(ineDTO.getTipoComite()).orElse(Strings.EMPTY).isEmpty()) {
                        switch (ineDTO.getTipoComite()) {
                            case EJECUTIVO_NACIONAL:
                                complementoIne.setTipoComite(ineDTO.getTipoComite());
                                complementoIne.setIdContabilidad(ineDTO.getIdContabilidad() != null ? ineDTO.getIdContabilidad() : null);
                                break;
                            case EJECUTIVO_ESTATAL:
                            case DIRECTIVO_ESTATAL:
                                complementoIne.setTipoComite(ineDTO.getTipoComite());

                                if (complementoIne.getTipoComite().equals(DIRECTIVO_ESTATAL)) {
                                    complementoIne.setIdContabilidad(ineDTO.getIdContabilidad() != null ? ineDTO.getIdContabilidad() : null);
                                } else {
                                    complementoIne.setIdContabilidad(null);
                                }

                                if (ineDTO.getEntidad() != null) {
                                    for (CFDI.Complementos.Ine.Entidad entidadDto : ineDTO.getEntidad()) {
                                        INE.Entidad entidad = new INE.Entidad();

                                        if (!Optional.ofNullable(entidadDto.getClaveEntidad()).orElse(Strings.EMPTY).isEmpty()) {
                                            entidad.setClaveEntidad(entidadDto.getClaveEntidad());
                                        } else {
                                            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | La clave de una ENTIDAD es requerida con el tipo de proceso ORDINARIO INE y un tipo de comite EJECUTIVO_ESTATAL o DIRECTIVO_ESTATAL");
                                        }

                                        if (entidadDto.getContabilidad() != null) {
                                            List<INE.Entidad.Contabilidad> lstContabilidad = new ArrayList<>();
                                            for (CFDI.Complementos.Ine.Entidad.Contabilidad contabilidadDto : entidadDto.getContabilidad()) {
                                                INE.Entidad.Contabilidad contabilidad = new INE.Entidad.Contabilidad();
                                                contabilidad.setIdContabilidad(contabilidadDto.getIdContabilidad());
                                                lstContabilidad.add(contabilidad);
                                            }
                                            entidad.getContabilidad().addAll(lstContabilidad);
                                        }
                                        lstEntidades.add(entidad);
                                    }
                                    complementoIne.getEntidad().addAll(lstEntidades);
                                    break;

                                } else {
                                    throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El tipo de proceso ORDINARIO INE con un tipo de comite EJECUTIVO_ESTATAL o DIRECTIVO_ESTATAL requiere al menos una Entidad asociada");
                                }
                            default:
                                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El tipo de comite no es valido para un proceso ORDINARIO INE");
                        }
                        break;
                    } else {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El tipo de comite es requerido para un proceso ORDINARIO INE");
                    }
                case CAMPANIA:
                case PRECAMPANIA:

                    complementoIne.setTipoProceso(ineDTO.getTipoProceso());

                    if (ineDTO.getEntidad() != null) {
                        for (CFDI.Complementos.Ine.Entidad entidadDto : ineDTO.getEntidad()) {
                            INE.Entidad entidad = new INE.Entidad();

                            if (!Optional.ofNullable(entidadDto.getClaveEntidad()).orElse(Strings.EMPTY).isEmpty()) {
                                entidad.setClaveEntidad(entidadDto.getClaveEntidad());
                            } else {
                                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | La clave de una ENTIDAD es requerida con el tipo de proceso CAMPAÑA Y PRECAMPAÑA INE");
                            }

                            if (entidadDto.getAmbito() != null) {
                                entidad.setAmbito(entidadDto.getAmbito());
                            } else {
                                throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El AMBITO de una ENTIDAD es requerida con el tipo de proceso CAMPAÑA Y PRECAMPAÑA INE");
                            }

                            if (entidadDto.getContabilidad() != null) {
                                List<INE.Entidad.Contabilidad> lstContabilidad = new ArrayList<>();
                                for (CFDI.Complementos.Ine.Entidad.Contabilidad contabilidadDto : entidadDto.getContabilidad()) {
                                    INE.Entidad.Contabilidad contabilidad = new INE.Entidad.Contabilidad();
                                    contabilidad.setIdContabilidad(contabilidadDto.getIdContabilidad());
                                    lstContabilidad.add(contabilidad);
                                }
                                entidad.getContabilidad().addAll(lstContabilidad);
                            }
                            lstEntidades.add(entidad);
                        }
                        complementoIne.getEntidad().addAll(lstEntidades);
                        break;
                    } else {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El tipo de proceso CAMPAÑA y PRECAMPAÑA INE requiere al menos una Entidad asociada");
                    }
                default:
                    throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El tipo de proceso del complemento INE no es correcto");
            }
        } else {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NT | " + claveProducto + " | El tipo de proceso del complemento INE es requerido para agregar un complemento INE");
        }

        return complementoIne;
    }
}
