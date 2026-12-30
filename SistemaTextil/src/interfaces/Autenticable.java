package interfaces;

/** Contrato de quien puede iniciar sesión en el sistema. */
public interface Autenticable {
    boolean validarCredenciales(String usuario, String clave);
}
