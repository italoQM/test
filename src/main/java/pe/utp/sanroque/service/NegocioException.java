package pe.utp.sanroque.service;

/** Error de regla de negocio; al lanzarse dentro de @Transactional revierte la operacion. */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
