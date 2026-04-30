package com.ntgroup.emision.sistemafacturacion.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class NumberToLetterConverter {

    private static final String[] UNIDADES = {"", "UN ", "DOS ", "TRES ",
        "CUATRO ", "CINCO ", "SEIS ", "SIETE ", "OCHO ", "NUEVE ", "DIEZ ",
        "ONCE ", "DOCE ", "TRECE ", "CATORCE ", "QUINCE ", "DIECISEIS ",
        "DIECISIETE ", "DIECIOCHO ", "DIECINUEVE ", "VEINTE "};
    private static final String[] DECENAS = {"VEINTI", "TREINTA ", "CUARENTA ",
        "CINCUENTA ", "SESENTA ", "SETENTA ", "OCHENTA ", "NOVENTA ",
        "CIEN "};
    private static final String[] CENTENAS = {"CIENTO ", "DOSCIENTOS ",
        "TRESCIENTOS ", "CUATROCIENTOS ", "QUINIENTOS ", "SEISCIENTOS ",
        "SETECIENTOS ", "OCHOCIENTOS ", "NOVECIENTOS "};
    private static final String[] UNITS = {"", "ONE ", "TWO ", "THREE ",
        "FOUR ", "FIVE ", "SIX ", "SEVEN ", "EIGHT ", "NINE ", "TEN ",
        "ELEVEN ", "TWELVE ", "THIRTEEN ", "FOURTEEN ", "FIFTEEN ", "SIXTEEN ",
        "SEVENTEEN ", "EIGHTEEN ", "NINETEEN ", "TWENTY "};
    private static final String[] TENS = {"TWENTY", "THIRTY ", "FORTY ",
        "FIFTY ", "SIXTY ", "SEVENTY ", "EIGHTY ", "NINETY ",
        "ONE HUNDRED "};
    private static final String[] HUNDREDS = {"ONE HUNDRED ", "TWO HUNDRED ",
        "THREE HUNDRED ", "FOUR HUNDRED ", "FIVE HUNDRED ", "SIX HUNDRED ",
        "SEVEN HUNDRED ", "EIGHT HUNDRED ", "NINE HUNDRED "};

    public static String convertNumberToLetter(double number, String moneda) {
        String letra = "";
        String centavos = "";
        if (moneda.equals("MXN")) {
            letra = convertNumberToLetter(number);
            centavos = convertCentavosToLetter(number);
        } else if (moneda.equals("USD")) {
            letra = convertNumberToLetter_EN(number);
            centavos = convertCentavosToLetter_EN(number);
        } else if (moneda.equals("EUR")) {
            letra = convertNumberToLetter_EN(number);
            centavos = convertCentavosToLetter_EU(number);
        }
        return letra + centavos;
    }

    public static String convertNumberToLetter(double number) throws NumberFormatException {
        String converted = "";
        double doubleNumber = number;
        if (doubleNumber > 999999999) {
            throw new NumberFormatException("El numero es mayor de 999,999'999.999");
        }
        DecimalFormat dc = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.US));
        dc.format(number);
        String[] splitNumber = dc.format(number).replace("-", "").replace('.', '#').split("#");
        int millon = Integer.parseInt(
                String.valueOf(getDigitAt(splitNumber[0], 8))
                + String.valueOf(getDigitAt(splitNumber[0], 7))
                + String.valueOf(getDigitAt(splitNumber[0], 6)));
        if (millon == 1) converted = "UN MILLON ";
        if (millon > 1) converted = convertNumber(String.valueOf(millon)) + "MILLONES ";
        int miles = Integer.parseInt(
                String.valueOf(getDigitAt(splitNumber[0], 5))
                + String.valueOf(getDigitAt(splitNumber[0], 4))
                + String.valueOf(getDigitAt(splitNumber[0], 3)));
        if (miles == 1) converted += "UN MIL ";
        if (miles > 1) converted += convertNumber(String.valueOf(miles)) + "MIL ";
        int cientos = Integer.parseInt(
                String.valueOf(getDigitAt(splitNumber[0], 2))
                + String.valueOf(getDigitAt(splitNumber[0], 1))
                + String.valueOf(getDigitAt(splitNumber[0], 0)));
        if (cientos == 1) converted += "UN ";
        if (millon + miles + cientos == 0) converted += "CERO ";
        if (cientos > 1) converted += convertNumber(String.valueOf(cientos));
        return converted;
    }

    public static String convertNumberToLetter_EN(double number) throws NumberFormatException {
        String converted = "";
        if (number > 999999999) throw new NumberFormatException("Numero fuera de rango");
        DecimalFormat dc = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.US));
        dc.format(number);
        String[] splitNumber = dc.format(number).replace('.', '#').split("#");
        int millon = Integer.parseInt(
                String.valueOf(getDigitAt_EN(splitNumber[0], 8))
                + String.valueOf(getDigitAt_EN(splitNumber[0], 7))
                + String.valueOf(getDigitAt_EN(splitNumber[0], 6)));
        if (millon == 1) converted = "ONE MILLION ";
        if (millon > 1) converted = convertNumber_EN(String.valueOf(millon)) + "MILLION ";
        int miles = Integer.parseInt(
                String.valueOf(getDigitAt_EN(splitNumber[0], 5))
                + String.valueOf(getDigitAt_EN(splitNumber[0], 4))
                + String.valueOf(getDigitAt_EN(splitNumber[0], 3)));
        if (miles == 1) converted += "ONE THOUSAND ";
        if (miles > 1) converted += convertNumber_EN(String.valueOf(miles)) + "THOUSAND ";
        int cientos = Integer.parseInt(
                String.valueOf(getDigitAt_EN(splitNumber[0], 2))
                + String.valueOf(getDigitAt_EN(splitNumber[0], 1))
                + String.valueOf(getDigitAt_EN(splitNumber[0], 0)));
        if (cientos == 1) converted += "ONE ";
        if (millon + miles + cientos == 0) converted += "ZERO ";
        if (cientos > 1) converted += convertNumber_EN(String.valueOf(cientos));
        return converted;
    }

    public static String convertCentavosToLetter(double number) throws NumberFormatException {
        String converted = "";
        if (number > 999999999) throw new NumberFormatException("Numero fuera de rango");
        DecimalFormat dc = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.US));
        String[] splitNumber = dc.format(number).replace('.', '#').split("#");
        if (splitNumber.length == 1) {
            converted += " PESOS 00/100";
        } else {
            converted += (splitNumber[1].length() == 1)
                    ? " PESOS " + splitNumber[1] + "0/100"
                    : " PESOS  " + splitNumber[1] + "/100";
        }
        return converted;
    }

    public static String convertCentavosToLetter_EN(double number) throws NumberFormatException {
        String converted = "";
        if (number > 999999999) throw new NumberFormatException("Numero fuera de rango");
        DecimalFormat dc = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.US));
        String[] splitNumber = dc.format(number).replace('.', '#').split("#");
        if (splitNumber.length == 1) {
            converted += " 00/100";
        } else {
            converted += (splitNumber[1].length() == 1)
                    ? " " + splitNumber[1] + "0/100"
                    : " " + splitNumber[1] + "/100";
        }
        return converted;
    }

    public static String convertCentavosToLetter_EU(double number) throws NumberFormatException {
        String converted = "";
        if (number > 999999999) throw new NumberFormatException("Numero fuera de rango");
        DecimalFormat dc = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.US));
        String[] splitNumber = dc.format(number).replace('.', '#').split("#");
        if (splitNumber.length == 1) {
            converted += " EURO 00/100";
        } else {
            converted += (splitNumber[1].length() == 1)
                    ? " EUROS " + splitNumber[1] + "0/100"
                    : " EUROS " + splitNumber[1] + "/100";
        }
        return converted;
    }

    private static String convertNumber(String number) {
        String output = "";
        if (getDigitAt(number, 2) != 0) output = CENTENAS[getDigitAt(number, 2) - 1];
        int k = Integer.parseInt(String.valueOf(getDigitAt(number, 1)) + String.valueOf(getDigitAt(number, 0)));
        if (k <= 20) {
            output += UNIDADES[k];
        } else {
            if (k > 30 && getDigitAt(number, 0) != 0) {
                output += DECENAS[getDigitAt(number, 1) - 2] + "Y " + UNIDADES[getDigitAt(number, 0)];
            } else {
                output += DECENAS[getDigitAt(number, 1) - 2] + UNIDADES[getDigitAt(number, 0)];
            }
        }
        if (getDigitAt(number, 2) == 1 && k == 0) output = "CIEN ";
        return output;
    }

    private static String convertNumber_EN(String number) {
        String output = "";
        if (getDigitAt_EN(number, 2) != 0) output = HUNDREDS[getDigitAt_EN(number, 2) - 1];
        int k = Integer.parseInt(String.valueOf(getDigitAt_EN(number, 1)) + String.valueOf(getDigitAt_EN(number, 0)));
        if (k <= 20) {
            output += UNITS[k];
        } else {
            if (k > 30 && getDigitAt_EN(number, 0) != 0) {
                output += TENS[getDigitAt_EN(number, 1) - 2] + "  " + UNITS[getDigitAt_EN(number, 0)];
            } else {
                output += TENS[getDigitAt_EN(number, 1) - 2] + UNITS[getDigitAt_EN(number, 0)];
            }
        }
        if (getDigitAt_EN(number, 2) == 1 && k == 0) output = "ONE HUNDRED ";
        return output;
    }

    private static int getDigitAt(String origin, int position) {
        if (origin.length() > position && position >= 0) {
            return origin.charAt(origin.length() - position - 1) - 48;
        }
        return 0;
    }

    private static int getDigitAt_EN(String origin, int position) {
        if (origin.length() > position && position >= 0) {
            return origin.charAt(origin.length() - position - 1) - 48;
        }
        return 0;
    }

    public static String convertNumberToLetterByIdioma(double number, String idioma, String moneda) {
        String letra = "";
        String centavos = "";
        StringBuilder totalTexto = new StringBuilder();
        try {
            if ("SP".equals(idioma)) {
                letra = convertNumberToLetter(number);
            } else if ("EN".equals(idioma)) {
                letra = convertNumberToLetter_EN(number);
            } else {
                letra = convertNumberToLetter(number);
            }
            if ("MXN".equals(moneda) || "MXP".equals(moneda)) {
                centavos = convertCentavosToLetter(number);
                centavos = centavos.replace("moneda", "PESOS");
            } else if ("USD".equals(moneda) || "DLS".equals(moneda)) {
                centavos = convertCentavosToLetter_EN(number);
                centavos = centavos.replace("moneda", "DLLS");
            } else if ("EUR".equals(moneda)) {
                centavos = convertCentavosToLetter_EN(number);
                centavos = centavos.replace("moneda", "EUROS");
            } else {
                centavos = convertCentavosToLetter(number);
                centavos = centavos.replace("moneda", "PESOS");
            }
            totalTexto.append(letra).append(centavos);
            if ("MXN".equals(moneda)) {
                totalTexto.append(" M.N.");
            } else if ("USD".equals(moneda)) {
                totalTexto.append(" U.S.D.");
            } else if ("DLS".equals(moneda)) {
                totalTexto.append(" DLS");
            } else if ("EUR".equals(moneda)) {
                totalTexto.append(" EUR");
            } else {
                totalTexto.append(" M.N.");
            }
        } catch (Exception e) {
            // ignore
        }
        return totalTexto.toString();
    }
}
