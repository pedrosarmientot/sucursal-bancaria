package banco.turnos.interfaz;

import banco.turnos.modelo.Usuario;
import banco.turnos.servicio.Autenticacion;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

public class VentanaInicioSesion extends JDialog {
    private final Autenticacion autenticacion;
    private final JTextField txtUsuario = new JTextField(15);
    private final JPasswordField txtContrasena = new JPasswordField(15);
    private Usuario usuario;

    public VentanaInicioSesion(Autenticacion autenticacion, String titulo) {
        super((Frame) null, titulo + " - Iniciar sesión", true);
        this.autenticacion = autenticacion;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel campos = new JPanel(new GridLayout(2, 2, 5, 5));
        campos.add(new JLabel("Usuario:"));
        campos.add(txtUsuario);
        campos.add(new JLabel("Contraseña:"));
        campos.add(txtContrasena);

        JButton entrar = new JButton("Entrar");
        entrar.addActionListener(e -> entrar());
        getRootPane().setDefaultButton(entrar);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(entrar);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(campos, BorderLayout.CENTER);
        panel.add(botones, BorderLayout.SOUTH);
        add(panel);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public Usuario pedirUsuario() {
        setVisible(true);
        return usuario;
    }

    private void entrar() {
        try {
            usuario = autenticacion.iniciarSesion(txtUsuario.getText(), new String(txtContrasena.getPassword()));
            dispose();
        } catch (RuntimeException e) {
            txtContrasena.setText("");
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo iniciar sesión",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
