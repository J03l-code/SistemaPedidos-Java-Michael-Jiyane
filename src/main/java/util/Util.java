/*
 * XPERTO CONTROL
 * Sistema: XpertoV1
 * 
 * Los contenidos de este archivo son propiedad privada  y estan 
 * protegidos por la licencia "XPERTO LICENCIA".
 * 
 * Copyright (C) 2026 XPERTO 
 * Todos los derechos reservados.
 */
package util;

/**
 * Clase utilitaria para validaciones.
 * 
 * @author michael jiyane
 */
public class Util {

    /**
     * Valida una cédula ecuatoriana.
     * 
     * @param cedula String con el número de cédula.
     * @return true si es válida, false en caso contrario.
     */
    public static boolean validarCedula(String cedula) {
        if (cedula == null || cedula.length() != 10) {
            return false;
        }

        try {
            int tercerDigito = Integer.parseInt(cedula.substring(2, 3));
            if (tercerDigito < 0 || tercerDigito > 5) {
                return false;
            }

            int[] coeficientes = { 2, 1, 2, 1, 2, 1, 2, 1, 2 };
            int suma = 0;

            for (int i = 0; i < 9; i++) {
                int digito = Integer.parseInt(cedula.substring(i, i + 1));
                int producto = digito * coeficientes[i];
                if (producto >= 10) {
                    producto -= 9;
                }
                suma += producto;
            }

            int residuo = suma % 10;
            int digitoVerificadorCalculado = (residuo == 0) ? 0 : 10 - residuo;
            int digitoVerificador = Integer.parseInt(cedula.substring(9, 10));

            return digitoVerificadorCalculado == digitoVerificador;

        } catch (NumberFormatException e) {
            return false;
        }
    }
}
