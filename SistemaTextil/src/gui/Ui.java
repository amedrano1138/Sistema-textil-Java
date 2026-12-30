package gui;

import gestion.Reporte;
import java.awt.Component;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import utilitario.Util;

/** Utilidades de interfaz: mensajes y tablas. */
public class Ui {
    public static final String TITULO = "Sistema de Confecciones Textiles";

    public static void info(Component padre, String msg) {
        JOptionPane.showMessageDialog(padre, msg, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component padre, String msg) {
        if (msg.contains("\n") || msg.length() > 120) {
            JTextArea a = new JTextArea(msg, Math.min(12, Util.contarLineas(msg) + 1), 62);
            a.setEditable(false);
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setOpaque(false);
            JOptionPane.showMessageDialog(padre, new JScrollPane(a), "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(padre, msg, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static boolean confirmar(Component padre, String msg) {
        return JOptionPane.showConfirmDialog(padre, msg, TITULO, JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static DefaultTableModel modelo(String[] columnas) {
        return new ModeloTabla(columnas);
    }

    public static JTable tabla(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setRowHeight(22);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static void llenar(JTable t, Reporte r) {
        DefaultTableModel m = modelo(r.columnas);
        for (int i = 0; i < r.filas.length; i++) m.addRow(r.filas[i]);
        t.setModel(m);
    }

    /** Carga un ícono de /imagenes y lo escala al tamaño indicado. */
    public static ImageIcon icono(String archivo, int tam) {
        ImageIcon i = new ImageIcon(Ui.class.getResource("/imagenes/" + archivo));
        return new ImageIcon(i.getImage().getScaledInstance(tam, tam, java.awt.Image.SCALE_SMOOTH));
    }

    public static void ubicar(JInternalFrame f, JDesktopPane d, int ancho, int alto) {
        f.setSize(ancho, alto);
        int n = d.getAllFrames().length;
        f.setLocation(20 + (n % 6) * 28, 15 + (n % 6) * 28);
    }
}
