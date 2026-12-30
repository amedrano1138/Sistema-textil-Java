package gestion;

import clases.*;

/** Contenedor del sistema: reúne todas las gestiones en memoria y el usuario en sesión. */
public class Sistema {
    public final GestionEmpleados empleados = new GestionEmpleados();
    public final GestionModelos modelos = new GestionModelos();
    public final GestionClientes clientes = new GestionClientes();
    public final GestionTelas telas = new GestionTelas();
    public final GestionInsumos insumos = new GestionInsumos();
    public final GestionServicios servicios = new GestionServicios();
    public final GestionPaquetes paquetes = new GestionPaquetes();
    public final GestionPedidos pedidos = new GestionPedidos(telas, insumos);
    public final Reportes reportes = new Reportes(pedidos, empleados, telas, insumos);
    public Empleado usuario;

    // ---- eliminaciones con verificación de uso (devuelven null si se eliminó) ----
    public String eliminarCliente(String doc) {
        Cliente c = clientes.buscarPorDocumento(doc);
        if (c != null && pedidos.tienePedidosDe(c)) return "No se puede eliminar: el cliente tiene pedidos registrados.";
        return clientes.eliminar(doc);
    }

    public String eliminarModelo(String codigo) {
        Prenda p = modelos.buscarPorCodigo(codigo);
        if (p == null) return "No se encontró el modelo.";
        if (pedidos.tienePedidosActivosCon(p)) return "No se puede eliminar: el modelo está en pedidos activos.";
        for (int i = 0; i < paquetes.total(); i++)
            if (paquetes.get(i).usaPrenda(p)) return "No se puede eliminar: el modelo forma parte del paquete «" + paquetes.get(i).getNombre() + "».";
        modelos.eliminarPos(codigo);
        return null;
    }

    public String eliminarTela(String codigo) {
        Tela t = telas.buscarPorCodigo(codigo);
        if (t == null) return "No se encontró la tela.";
        if (pedidos.reservado(t) > 0) return "No se puede eliminar: hay pedidos pendientes que la necesitan.";
        telas.eliminarPos(codigo);
        return null;
    }

    public String eliminarInsumo(String codigo) {
        Insumo x = insumos.buscarPorCodigo(codigo);
        if (x == null) return "No se encontró el insumo.";
        for (int i = 0; i < modelos.total(); i++)
            if (modelos.get(i).getInsumoReq() == x) return "No se puede eliminar: lo usa el modelo «" + modelos.get(i).getNombre() + "».";
        insumos.eliminarPos(codigo);
        return null;
    }

    public String eliminarServicio(String codigo) {
        ServicioAcabado s = servicios.buscarPorCodigo(codigo);
        if (s == null) return "No se encontró el servicio.";
        for (int i = 0; i < paquetes.total(); i++)
            if (paquetes.get(i).usaServicio(s)) return "No se puede eliminar: forma parte del paquete «" + paquetes.get(i).getNombre() + "».";
        servicios.eliminarPos(codigo);
        return null;
    }

    public String eliminarPaquete(String codigo) {
        paquetes.eliminarPos(codigo);
        return null;
    }

    /** Evita que se reduzca el stock de materiales por debajo de lo ya reservado. */
    public String actualizarTela(Tela nueva) {
        Tela actual = telas.buscarPorCodigo(nueva.getCodigo());
        if (actual != null && nueva.getStock() + 1e-9 < pedidos.reservado(actual))
            return "El stock no puede quedar por debajo de los metros reservados por pedidos pendientes ("
                    + utilitario.Util.num(pedidos.reservado(actual)) + " m).";
        return telas.actualizar(nueva);
    }

    public String actualizarInsumo(Insumo nuevo) {
        Insumo actual = insumos.buscarPorCodigo(nuevo.getCodigo());
        if (actual != null && nuevo.getStock() + 1e-9 < pedidos.reservado(actual))
            return "El stock no puede quedar por debajo de las unidades reservadas por pedidos pendientes ("
                    + utilitario.Util.num(pedidos.reservado(actual)) + ").";
        return insumos.actualizar(nuevo);
    }

    /** Protege la definición de consumo de un modelo mientras haya pedidos activos que la usan. */
    public String actualizarModelo(Prenda nueva) {
        Prenda actual = modelos.buscarPorCodigo(nueva.getCodigo());
        if (actual != null && pedidos.tienePedidosActivosCon(actual) && !mismaDefinicionDeConsumo(actual, nueva))
            return "No se puede cambiar la tela, el consumo por talla ni el insumo requerido de un modelo usado por pedidos activos.";
        return modelos.actualizar(nueva);
    }

    private boolean mismaDefinicionDeConsumo(Prenda a, Prenda b) {
        if (!a.getTipoTela().equalsIgnoreCase(b.getTipoTela()) || a.getInsumoReq() != b.getInsumoReq()) return false;
        if (Math.abs(a.getCantInsumo() - b.getCantInsumo()) > 1e-9) return false;
        for (int i = 0; i < 4; i++) if (Math.abs(a.getConsumos()[i] - b.getConsumos()[i]) > 1e-9) return false;
        return true;
    }

    /** Mantiene intacto el contenido de paquetes incluidos en pedidos activos. */
    public String actualizarPaquete(Paquete nuevo) {
        Paquete actual = paquetes.buscarPorCodigo(nuevo.getCodigo());
        if (actual != null && pedidos.tienePedidosActivosCon(actual) && !actual.mismoContenido(nuevo))
            return "No se puede cambiar el contenido de un paquete incluido en pedidos activos.";
        return paquetes.actualizar(nuevo);
    }

    /** Un servicio usado en pedidos activos conserva su condición de servicio de logo. */
    public String actualizarServicio(ServicioAcabado nuevo) {
        ServicioAcabado actual = servicios.buscarPorCodigo(nuevo.getCodigo());
        if (actual != null && pedidos.tienePedidosActivosCon(actual) && actual.isEsLogo() != nuevo.isEsLogo())
            return "No se puede cambiar la condición de logo de un servicio incluido en pedidos activos.";
        return servicios.actualizar(nuevo);
    }
}
