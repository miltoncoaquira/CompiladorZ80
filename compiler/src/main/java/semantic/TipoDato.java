package semantic;

public enum TipoDato {
    U8,
    I8,
    U16,
    I16,
    BOOL,
    CHAR,
    VOID;
    /**
     * Convierte el texto del parser
     * al tipo correspondiente.
     */
    public static TipoDato fromString(String tipo) {
        switch (tipo.toLowerCase()) {
            case "u8":
                return U8;
            case "i8":
                return I8;
            case "u16":
                return U16;
            case "i16":
                return I16;
            case "bool":
                return BOOL;
            case "char":
                return CHAR;
            case "void":
                return VOID;
            default:
                throw new IllegalArgumentException(
                        "Tipo de dato no válido: " + tipo);
        }
    }
}