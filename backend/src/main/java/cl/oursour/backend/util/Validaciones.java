package cl.oursour.backend.util;

// Mismas validaciones que la app Android (util/Validaciones.kt)
public final class Validaciones {

    private Validaciones() {
    }

    // RUT chileno con dígito verificador (módulo 11). Ej: "19.345.221-3"
    public static boolean rutValido(String rut) {
        if (rut == null) return false;
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (limpio.length() < 2) return false;

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        if (!cuerpo.chars().allMatch(Character::isDigit)) return false;

        return calcularDv(cuerpo) == dv;
    }

    public static char calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resultado = 11 - (suma % 11);
        if (resultado == 11) return '0';
        if (resultado == 10) return 'K';
        return (char) ('0' + resultado);
    }

    // "193452213" -> "19.345.221-3"
    public static String formatearRut(String rut) {
        String limpio = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (limpio.length() < 2) return rut;
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);

        StringBuilder conPuntos = new StringBuilder();
        int contador = 0;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            conPuntos.insert(0, cuerpo.charAt(i));
            contador++;
            if (contador % 3 == 0 && i > 0) conPuntos.insert(0, '.');
        }
        return conPuntos + "-" + dv;
    }

    // "OURSOUR-P-3" -> 3. Si el QR no es de Our Sour devuelve null
    public static Long idDesdeQr(String codigo) {
        if (codigo == null) return null;
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.startsWith("OURSOUR-P-")) return null;
        try {
            return Long.parseLong(limpio.substring("OURSOUR-P-".length()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
