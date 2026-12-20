package pit2027;

/**
 * Opciones estables que la consola y la persistencia usan para identificar cada política.
 * El enum evita errores tipográficos de String; texto libre solo sería apropiado si las opciones
 * debieran cargarse dinámicamente fuera del código.
 */
public enum PoliticasDePrecios {
    Normal, TemporadaAlta, ClienteFrecuente, Oferton
}
