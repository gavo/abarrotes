import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.ConexionBD;
import util.FormatoUtil;
import view.VentanaPrincipal;

/**
 * Punto de entrada de la aplicación de escritorio Venta de Abarrotes.
 */
public class Main {

    public static void main(String[] args) {
        configurarApariencia();

        SwingUtilities.invokeLater(() -> {
            if (!ConexionBD.probarConexion()) {
                FormatoUtil.mostrarError(
                        null,
                        "No se pudo conectar a la base de datos MySQL.\n"
                        + "Asegúrese de haber iniciado el contenedor con 'docker compose up -d'."
                );
                return;
            }
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }

    private static void configurarApariencia() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Se mantiene el Look & Feel por defecto de Swing si falla la configuración.
        }
    }
}
