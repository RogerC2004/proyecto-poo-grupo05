package utilitario;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Métodos de ayuda que usan todas las ventanas (para no repetir código).
 */
public class Util {

    public static String texto(JTextField campo) {
        return campo.getText().trim();
    }

    public static double leerDouble(JTextField campo) {
        return Double.parseDouble(texto(campo));
    }

    public static int leerEntero(JTextField campo) {
        return Integer.parseInt(texto(campo));
    }

    public static boolean hayVacios(JTextField... campos) {
        for (JTextField c : campos) {
            if (texto(c).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static void limpiar(JTextField... campos) {
        for (JTextField c : campos) {
            c.setText("");
        }
    }

    public static void mensaje(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component padre, String texto) {
        JOptionPane.showMessageDialog(padre, texto, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component padre, String texto) {
        int r = JOptionPane.showConfirmDialog(padre, texto, "Confirmar", JOptionPane.YES_NO_OPTION);
        return r == JOptionPane.YES_OPTION;
    }

    public static String dinero(double valor) {
        return String.format("%.2f", valor);
    }

    // Modelo de tabla que no deja editar las celdas con doble clic
    public static DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }
}
