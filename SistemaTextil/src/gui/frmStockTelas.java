package gui;

import clases.Tela;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import utilitario.Util;

/** RF10: consulta del stock de telas por tipo y color antes de registrar un pedido. */
public class frmStockTelas extends JInternalFrame implements ActionListener {
    private final Sistema sis;
    private final JComboBox<String> cboTipo = new JComboBox<>(), cboColor = new JComboBox<>();
    private final DefaultTableModel modelo = Ui.modelo(new String[]{"Código", "Tipo", "Color", "Stock (m)", "Reservado (m)", "Disponible (m)", "Mínimo (m)", "Situación"});
    private final JButton btn = new JButton("Actualizar", new ImageIcon(getClass().getResource("/imagenes/update_rotation.png")));
    private boolean cargando;

    public frmStockTelas(Sistema sis) {
        super("Consulta de Stock de Telas", true, true, true, true);
        this.sis = sis;
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtros.add(new JLabel("Tipo de tela:")); filtros.add(cboTipo);
        filtros.add(new JLabel("Color:")); filtros.add(cboColor);
        filtros.add(btn);
        cboTipo.addItem("Todos");
        String[] tipos = sis.telas.tipos();
        for (int i = 0; i < tipos.length; i++) cboTipo.addItem(tipos[i]);
        cargarColores();
        cboTipo.addActionListener(this);
        cboColor.addActionListener(this);
        btn.addActionListener(this);
        getContentPane().add(filtros, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(Ui.tabla(modelo)), BorderLayout.CENTER);
        getContentPane().add(new JLabel("  Reservado = tela comprometida por pedidos Registrados o Confirmados que aún no pasan a corte."), BorderLayout.SOUTH);
        listar();
        setSize(900, 340);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (cargando) return;
        if (e.getSource() == cboTipo) { cargarColores(); listar(); }
        else listar();
    }

    private void cargarColores() {
        cargando = true;
        cboColor.removeAllItems();
        cboColor.addItem("Todos");
        String tipo = (String) cboTipo.getSelectedItem();
        for (int i = 0; i < sis.telas.total(); i++) {
            Tela t = sis.telas.get(i);
            if (tipo == null || tipo.equals("Todos") || t.getTipo().equals(tipo)) {
                boolean ya = false;
                for (int j = 0; j < cboColor.getItemCount(); j++) if (cboColor.getItemAt(j).equalsIgnoreCase(t.getColor())) ya = true;
                if (!ya) cboColor.addItem(t.getColor());
            }
        }
        cargando = false;
    }

    private void listar() {
        modelo.setRowCount(0);
        String tipo = (String) cboTipo.getSelectedItem(), color = (String) cboColor.getSelectedItem();
        for (int i = 0; i < sis.telas.total(); i++) {
            Tela t = sis.telas.get(i);
            if (tipo != null && !tipo.equals("Todos") && !t.getTipo().equals(tipo)) continue;
            if (color != null && !color.equals("Todos") && !t.getColor().equalsIgnoreCase(color)) continue;
            double res = sis.pedidos.reservado(t);
            String situacion = "Normal";
            if (t.bajoMinimo()) situacion = "BAJO MÍNIMO";
            modelo.addRow(new Object[]{t.getCodigo(), t.getTipo(), t.getColor(), Util.num2(t.getStock()), Util.num2(res),
                Util.num2(t.getStock() - res), Util.num2(t.getStockMinimo()), situacion});
        }
    }
}
