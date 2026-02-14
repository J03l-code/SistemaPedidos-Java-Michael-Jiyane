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
package ec.edu.iti.pedidos.main;

import ec.edu.iti.pedidos.DAO.ClienteDAO;
import ec.edu.iti.pedidos.model.Cliente;
import util.Util;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Ventana de Gestión de Clientes.
 * Incluye CRUD completo y búsqueda.
 * 
 * @author michael jiyane
 */
public class JDialogCliente extends JDialog {

    private JTextField txtCedula;
    private JTextField txtNombre;
    private JTextField txtDireccion;
    private JTextField txtTelefono;
    private JTable tblClientes;
    private DefaultTableModel modeloTabla;
    private JButton btnNuevo;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnCancelar;
    private JButton btnBuscar;
    private JTextField txtBuscar;
    private JComboBox<String> cmbCriterioBusqueda;

    private ClienteDAO clienteDAO;
    private Cliente clienteSeleccionado;

    public JDialogCliente(Frame parent, boolean modal) {
        super(parent, modal);
        clienteDAO = new ClienteDAO();
        initComponents();
        cargarTabla("");
        limpiarFormulario();
    }

    private void initComponents() {
        setTitle("Gestión de Clientes");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panel Superior: Formulario
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panelFormulario.add(new JLabel("Cédula:"), gbc);
        gbc.gridx = 1;
        txtCedula = new JTextField(15);
        panelFormulario.add(txtCedula, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        txtNombre = new JTextField(25);
        panelFormulario.add(txtNombre, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panelFormulario.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccion = new JTextField(25);
        panelFormulario.add(txtDireccion, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panelFormulario.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1;
        txtTelefono = new JTextField(15);
        panelFormulario.add(txtTelefono, gbc);

        // Panel Botones de Acción
        JPanel panelBotones = new JPanel();
        btnNuevo = new JButton("Nuevo");
        btnGuardar = new JButton("Guardar");
        btnEliminar = new JButton("Eliminar");
        btnCancelar = new JButton("Cancelar");

        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnCancelar);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panelFormulario.add(panelBotones, gbc);

        add(panelFormulario, BorderLayout.NORTH);

        // Panel Central: Busqueda y Tabla
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBorder(BorderFactory.createTitledBorder("Listado de Clientes"));

        JPanel panelBusqueda = new JPanel();
        panelBusqueda.add(new JLabel("Buscar por:"));
        cmbCriterioBusqueda = new JComboBox<>(new String[] { "Cédula", "Nombre" });
        panelBusqueda.add(cmbCriterioBusqueda);
        txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);
        btnBuscar = new JButton("Buscar");
        panelBusqueda.add(btnBuscar);

        panelCentral.add(panelBusqueda, BorderLayout.NORTH);

        tblClientes = new JTable();
        modeloTabla = new DefaultTableModel(new Object[] { "ID", "Cédula", "Nombre", "Dirección", "Teléfono" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblClientes.setModel(modeloTabla);
        panelCentral.add(new JScrollPane(tblClientes), BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

        // Eventos
        btnNuevo.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCancelar.addActionListener(e -> limpiarFormulario());
        btnBuscar.addActionListener(e -> buscar());

        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblClientes.getSelectedRow() != -1) {
                cargarClienteSeleccionado();
            }
        });
    }

    private void cargarTabla(String filtro) {
        modeloTabla.setRowCount(0);
        List<Cliente> clientes;

        if (filtro == null || filtro.trim().isEmpty()) {
            clientes = clienteDAO.listarTodo();
        } else {
            if (cmbCriterioBusqueda.getSelectedIndex() == 0) { // Cedula
                clientes = clienteDAO.listarPorCedula(filtro);
            } else { // Nombre
                clientes = clienteDAO.listarPorNombre(filtro);
            }
        }

        if (clientes != null) {
            for (Cliente c : clientes) {
                modeloTabla.addRow(new Object[] {
                        c.getCliCodigo(),
                        c.getCliCedula(),
                        c.getCliNombre(),
                        c.getCliDireccion(),
                        c.getCliTelefono()
                });
            }
        }
    }

    private void buscar() {
        cargarTabla(txtBuscar.getText());
    }

    private void nuevo() {
        limpiarFormulario();
        habilitarCampos(true);
        btnGuardar.setEnabled(true);
        btnEliminar.setEnabled(false);
        clienteSeleccionado = null;
    }

    private void guardar() {
        if (!validarCampos()) {
            return;
        }

        if (clienteSeleccionado == null) {
            clienteSeleccionado = new Cliente();
        }

        clienteSeleccionado.setCliCedula(txtCedula.getText().trim());
        clienteSeleccionado.setCliNombre(txtNombre.getText().trim());
        clienteSeleccionado.setCliDireccion(txtDireccion.getText().trim());
        clienteSeleccionado.setCliTelefono(txtTelefono.getText().trim());

        if (clienteSeleccionado.getCliCodigo() == null) {
            clienteDAO.insertar(clienteSeleccionado);
            JOptionPane.showMessageDialog(this, "Cliente creado exitosamente.");
        } else {
            clienteDAO.actualizar(clienteSeleccionado);
            JOptionPane.showMessageDialog(this, "Cliente actualizado exitosamente.");
        }

        limpiarFormulario();
        cargarTabla("");
    }

    private void eliminar() {
        if (clienteSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente para eliminar.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar al cliente " + clienteSeleccionado.getCliNombre() + "?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            clienteDAO.eliminar(clienteSeleccionado);
            JOptionPane.showMessageDialog(this, "Cliente eliminado.");
            limpiarFormulario();
            cargarTabla("");
        }
    }

    private void cargarClienteSeleccionado() {
        int row = tblClientes.getSelectedRow();
        if (row != -1) {
            Integer id = (Integer) modeloTabla.getValueAt(row, 0);
            String cedula = (String) modeloTabla.getValueAt(row, 1);
            String nombre = (String) modeloTabla.getValueAt(row, 2);
            String direccion = (String) modeloTabla.getValueAt(row, 3);
            String telefono = (String) modeloTabla.getValueAt(row, 4);

            clienteSeleccionado = new Cliente(id);
            clienteSeleccionado.setCliCedula(cedula);
            clienteSeleccionado.setCliNombre(nombre);
            clienteSeleccionado.setCliDireccion(direccion);
            clienteSeleccionado.setCliTelefono(telefono);

            txtCedula.setText(cedula);
            txtNombre.setText(nombre);
            txtDireccion.setText(direccion);
            txtTelefono.setText(telefono);

            habilitarCampos(true);
            btnGuardar.setEnabled(true); // Para modificar
            btnEliminar.setEnabled(true);
            btnNuevo.setEnabled(true);
        }
    }

    private boolean validarCampos() {
        String cedula = txtCedula.getText().trim();
        if (!Util.validarCedula(cedula)) {
            JOptionPane.showMessageDialog(this, "Cédula inválida.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void limpiarFormulario() {
        txtCedula.setText("");
        txtNombre.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtBuscar.setText("");

        clienteSeleccionado = null;
        tblClientes.clearSelection();

        habilitarCampos(false);
        btnGuardar.setEnabled(false);
        btnEliminar.setEnabled(false);
        btnNuevo.setEnabled(true);
    }

    private void habilitarCampos(boolean enable) {
        txtCedula.setEditable(enable);
        txtNombre.setEditable(enable);
        txtDireccion.setEditable(enable);
        txtTelefono.setEditable(enable);
    }
}
