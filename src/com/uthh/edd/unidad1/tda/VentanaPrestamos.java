package com.uthh.edd.unidad1.tda;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Autor: Cesar Jose Hernandez Caro
 * Grupo: 4C
 * Matricula: 20251035
 * Descripción: Interfaz gráfica (Front) utilizando Java Swing.
 * Proyecto principal del TDA Préstamo de Equipo.
 */
public class VentanaPrestamos extends JFrame {

    // Controles de la ventana
    private JTextField txtCodigo, txtNombre, txtUsuario, txtFecha, txtDias;
    private JComboBox<String> cmbEstado;
    private JLabel lblEstado;
    private JTextArea txtResultado;

    // El TDA que se maneja en la ventana (se crea al registrar el equipo)
    private PrestamoEquipo equipo;

    public VentanaPrestamos() {
        // Configuración principal de la ventana
        setTitle("TDA Préstamos de Equipos - Cesar Jose Hernandez Caro 4C");
        setSize(720, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Cabecera del programa
        JPanel panelAutor = new JPanel();
        panelAutor.setBackground(new Color(30, 60, 90));
        JLabel lblAutor = new JLabel("TDA Préstamos de Equipos");
        lblAutor.setForeground(Color.WHITE);
        lblAutor.setFont(new Font("Arial", Font.BOLD, 14));
        panelAutor.add(lblAutor);
        add(panelAutor, BorderLayout.NORTH);

        // Panel central del formulario
        JPanel panelCentro = new JPanel(new BorderLayout(0, 12));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        JPanel panelFormulario = new JPanel(new GridLayout(8, 2, 10, 10));

        panelFormulario.add(new JLabel("Código del equipo:"));
        txtCodigo = new JTextField();
        panelFormulario.add(txtCodigo);

        panelFormulario.add(new JLabel("Nombre del equipo:"));
        txtNombre = new JTextField();
        panelFormulario.add(txtNombre);

        JButton btnRegistrar = new JButton("Registrar equipo");
        panelFormulario.add(new JLabel()); // Relleno de celda para alinear
        panelFormulario.add(btnRegistrar);

        panelFormulario.add(new JLabel("Estado actual:"));
        lblEstado = new JLabel("Sin equipo registrado");
        lblEstado.setFont(new Font("Arial", Font.BOLD, 13));
        panelFormulario.add(lblEstado);

        panelFormulario.add(new JLabel("Usuario o área:"));
        txtUsuario = new JTextField();
        panelFormulario.add(txtUsuario);

        panelFormulario.add(new JLabel("Fecha límite / nueva fecha (dd/MM/aaaa):"));
        txtFecha = new JTextField(LocalDate.now().plusDays(7).format(PrestamoEquipo.FORMATO_FECHA));
        panelFormulario.add(txtFecha);

        panelFormulario.add(new JLabel("Estado del equipo al devolver:"));
        cmbEstado = new JComboBox<>(new String[]{"Bueno", "Regular", "Dañado"});
        panelFormulario.add(cmbEstado);

        panelFormulario.add(new JLabel("Días de retraso (para calcular multa):"));
        txtDias = new JTextField("0");
        panelFormulario.add(txtDias);

        panelCentro.add(panelFormulario, BorderLayout.CENTER);

        // Botones de las operaciones del TDA prestamos de equiposs
        JPanel panelBotones = new JPanel(new GridLayout(1, 5, 8, 0));
        JButton btnPrestar = crearBoton("Prestar", new Color(46, 125, 50));
        JButton btnRenovar = crearBoton("Renovar", new Color(70, 130, 180));
        JButton btnDevolver = crearBoton("Devolver", new Color(198, 40, 40));
        JButton btnVerificar = crearBoton("Disponibilidad", new Color(90, 90, 90));
        JButton btnMulta = crearBoton("Calcular multa", new Color(230, 126, 34));
        panelBotones.add(btnPrestar);
        panelBotones.add(btnRenovar);
        panelBotones.add(btnDevolver);
        panelBotones.add(btnVerificar);
        panelBotones.add(btnMulta);
        panelCentro.add(panelBotones, BorderLayout.SOUTH);

        add(panelCentro, BorderLayout.CENTER);

        // Área de texto inferior para el resultado
        txtResultado = new JTextArea(12, 30);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(txtResultado);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Ticket del Sistema"));
        add(scrollPane, BorderLayout.SOUTH);

        // Eventos click de los botones: cada uno ejecuta una operación
        btnRegistrar.addActionListener(e -> ejecutarOperacion("registrar"));
        btnPrestar.addActionListener(e -> ejecutarOperacion("prestar"));
        btnRenovar.addActionListener(e -> ejecutarOperacion("renovar"));
        btnDevolver.addActionListener(e -> ejecutarOperacion("devolver"));
        btnVerificar.addActionListener(e -> ejecutarOperacion("verificar"));
        btnMulta.addActionListener(e -> ejecutarOperacion("multa"));
    }

    // Crea un botón con color de fondo y letra blanca
    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        return boton;
    }

    // Ejecuta la operación del TDA que corresponde al botón presionado
    private void ejecutarOperacion(String operacion) {
        // Todas las operaciones (menos registrar) necesitan un equipo
        if (equipo == null && !operacion.equals("registrar")) {
            JOptionPane.showMessageDialog(this, "Primero registra un equipo.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            switch (operacion) {
                case "registrar" -> {
                    // 1. Instanciación del TDA (hereda de Equipo)
                    equipo = new PrestamoEquipo(txtCodigo.getText(), txtNombre.getText());
                    mostrarTicket("EQUIPO REGISTRADO",
                            " Equipo: " + equipo + "\n Estado: Disponible para préstamo");
                }
                case "prestar" -> {
                    // 2. Operación prestar(usuario, fechaLimite)
                    equipo.prestar(txtUsuario.getText(), leerFecha());
                    mostrarTicket("PRÉSTAMO REGISTRADO", datosDelPrestamo());
                }
                case "renovar" -> {
                    // 3. Operación renovarPrestamo(nuevaFecha)
                    equipo.renovarPrestamo(leerFecha());
                    mostrarTicket("PRÉSTAMO RENOVADO", datosDelPrestamo());
                }
                case "devolver" -> {
                    // 4. Operación registrarDevolucion(estadoEquipo)
                    String usuario = equipo.getUsuarioAsignado();
                    String estado = (String) cmbEstado.getSelectedItem();
                    double total = equipo.registrarDevolucion(estado);
                    mostrarTicket("DEVOLUCIÓN REGISTRADA", String.format(
                            " Equipo: %s\n Devuelto por: %s\n Estado del equipo: %s\n Total a pagar: $%.2f\n El equipo vuelve a estar disponible.",
                            equipo, usuario, estado, total));
                }
                case "verificar" -> {
                    // 5. Operación verificarDisponibilidad()
                    if (equipo.verificarDisponibilidad()) {
                        mostrarTicket("DISPONIBILIDAD", " Equipo: " + equipo + "\n Estado: DISPONIBLE");
                    } else {
                        mostrarTicket("DISPONIBILIDAD", " Estado: PRESTADO\n" + datosDelPrestamo());
                    }
                }
                case "multa" -> {
                    // 6. Método recursivo calcularMulta(diasRetraso)
                    int dias = Integer.parseInt(txtDias.getText().trim());
                    double multa = equipo.calcularMulta(dias);
                    mostrarTicket("CÁLCULO DE MULTA (RECURSIVO)", String.format(
                            " Días de retraso: %d\n Multa por día: $%.2f\n Multa total: $%.2f",
                            Math.max(dias, 0), PrestamoEquipo.MULTA_POR_DIA, multa));
                }
            }
            actualizarEstado();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Escribe un número entero en Días de retraso.", "Error de Tipado", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Escribe la fecha con el formato dd/MM/aaaa, por ejemplo 15/12/2026.", "Error de Fecha", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Validación TDA", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Convierte el texto de la caja de fecha a LocalDate
    private LocalDate leerFecha() {
        return LocalDate.parse(txtFecha.getText().trim(), PrestamoEquipo.FORMATO_FECHA);
    }

    // Arma el texto con los datos del préstamo actual
    private String datosDelPrestamo() {
        long dias = equipo.diasRestantes();
        String plazo = dias >= 0 ? "faltan " + dias + " días" : "VENCIDO hace " + (-dias) + " días";
        return String.format(" Equipo: %s\n Usuario: %s\n Fecha de préstamo: %s\n Devolver a más tardar: %s (%s)",
                equipo, equipo.getUsuarioAsignado(),
                equipo.getFechaPrestamo().format(PrestamoEquipo.FORMATO_FECHA),
                equipo.getFechaDevolucionEsperada().format(PrestamoEquipo.FORMATO_FECHA), plazo);
    }

    // Muestra un resultado en el área de texto con formato de ticket
    private void mostrarTicket(String titulo, String contenido) {
        txtResultado.setText(
                "===================================\n"
                + " " + titulo + "\n"
                + "--------------------------------------------------\n"
                + contenido + "\n"
                + "===================================");
    }

    // Actualiza la etiqueta de estado con color: verde disponible, rojo prestado
    private void actualizarEstado() {
        if (equipo.verificarDisponibilidad()) {
            lblEstado.setText("Disponible");
            lblEstado.setForeground(new Color(46, 125, 50));
        } else {
            lblEstado.setText("Prestado a " + equipo.getUsuarioAsignado());
            lblEstado.setForeground(new Color(198, 40, 40));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaPrestamos().setVisible(true);
        });
    }
}
