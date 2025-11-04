package pos.presentation.productos;

import pos.Application;
import pos.logic.Categoria;
import pos.logic.Producto;

import javax.swing.*;
import javax.swing.table.TableColumnModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public class View implements PropertyChangeListener {
    private JPanel panel;
    private JTextField searchDescripcion;
    private JButton search;
    private JButton save;
    private JTable list;
    private JButton delete;
    private JLabel searchDescripcionLbl;
    private JButton report;
    private JTextField codigo;
    private JTextField descripcion;
    private JTextField precio;
    private JLabel codigoLbl;
    private JLabel descripcionLbl;
    private JLabel precioLbl;
    private JButton clear;
    private JLabel unidadLbl;
    private JTextField unidad;
    private JLabel categoriaLbl;
    private JComboBox categoria;

    public View() {
        search.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Producto filter = new Producto();
                    filter.setDescripcion(searchDescripcion.getText());
                    controller.search(filter);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, ex.getMessage(), "Información", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        save.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validate()) {
                    Producto n = take();
                    try {
                        controller.save(n);
                        JOptionPane.showMessageDialog(panel, "REGISTRO APLICADO", "", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = list.getSelectedRow();
                controller.edit(row);
            }
        });

        delete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    controller.delete();
                    JOptionPane.showMessageDialog(panel, "REGISTRO BORRADO", "", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        clear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controller.clear();
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }

    Controller controller;
    Model model;

    public void setController(Controller controller) {
        this.controller = controller;
    }

    public void setModel(Model model) {
        this.model = model;
        model.addPropertyChangeListener(this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case Model.LIST:
                int[] cols = {TableModel.CODIGO, TableModel.DESCRIPCION, TableModel.UNIDAD, TableModel.PRECIO, TableModel.CATEGORIA, TableModel.IMAGEN};
                list.setModel(new TableModel(cols, model.getList()));
                list.setRowHeight(30);
                TableColumnModel columnModel = list.getColumnModel();
                columnModel.getColumn(1).setPreferredWidth(150);
                break;
            case Model.CURRENT:
                codigo.setText(model.getCurrent().getCodigo());
                descripcion.setText(model.getCurrent().getDescripcion());
                unidad.setText(model.getCurrent().getUnidadMedida());
                precio.setText(String.format("%.0f", model.getCurrent().getPrecioUnitario()));
                categoria.setSelectedItem(model.getCurrent().getCategoria());

                codigoLbl.setBorder(null);
                codigoLbl.setToolTipText(null);
                descripcionLbl.setBorder(null);
                descripcionLbl.setToolTipText(null);
                precioLbl.setBorder(null);
                precioLbl.setToolTipText(null);
                unidadLbl.setBorder(null);
                unidadLbl.setToolTipText(null);
                categoriaLbl.setBorder(null);
                categoriaLbl.setToolTipText(null);
                break;
            case Model.CATEGORIAS:
                categoria.setModel(new DefaultComboBoxModel(model.getCategorias().toArray()));
                break;
            case Model.FILTER:
                searchDescripcion.setText(model.getFilter().getDescripcion());
                break;
        }
        if (model.getMode() == Application.MODE_EDIT) {
            codigo.setEnabled(false);
            delete.setEnabled(true);
        } else {
            codigo.setEnabled(true);
            delete.setEnabled(false);
        }

        this.panel.revalidate();
    }

    public Producto take() {
        Producto e = new Producto();
        e.setCodigo(codigo.getText());
        e.setDescripcion(descripcion.getText());
        e.setUnidadMedida(unidad.getText());
        e.setPrecioUnitario(Float.parseFloat(precio.getText()));
        e.setCategoria((Categoria) categoria.getSelectedItem());
        return e;
    }

    private boolean validate() {
        boolean valid = true;
        if (codigo.getText().length() == 0) {
            valid = false;
            codigoLbl.setBorder(Application.BORDER_ERROR);
            codigoLbl.setToolTipText("Codigo requerido");
        } else {
            codigoLbl.setBorder(null);
            codigoLbl.setToolTipText(null);
        }

        if (descripcion.getText().length() == 0) {
            valid = false;
            descripcionLbl.setBorder(Application.BORDER_ERROR);
            descripcionLbl.setToolTipText("Descripcion requerida");
        } else {
            descripcionLbl.setBorder(null);
            descripcionLbl.setToolTipText(null);
        }

        if (unidad.getText().length() == 0) {
            valid = false;
            unidadLbl.setBorder(Application.BORDER_ERROR);
            unidadLbl.setToolTipText("Unidad requerida");
        } else {
            unidadLbl.setBorder(null);
            unidadLbl.setToolTipText(null);
        }

        try {
            Float.parseFloat(precio.getText());
            precioLbl.setBorder(null);
            precioLbl.setToolTipText(null);
        } catch (Exception e) {
            valid = false;
            precioLbl.setBorder(Application.BORDER_ERROR);
            precioLbl.setToolTipText("Precio invalido");
        }

        if (categoria.getSelectedItem() == null) {
            valid = false;
            categoriaLbl.setBorder(Application.BORDER_ERROR);
            categoriaLbl.setToolTipText("Categoria requerida");
        } else {
            categoriaLbl.setBorder(null);
            categoriaLbl.setToolTipText(null);
        }
        return valid;
    }

    private void createUIComponents() {
        // TODO: place custom component creation code here
    }

}
