package interfaz.participante;

import javax.swing.JLabel;
import javax.swing.SwingConstants;

import clubdeportivo.torneos.BonoDescuento;
import interfaz.PanelDashboard;
import interfaz.comun.Formato;
import interfaz.comun.PanelTabla;
import usuarios.tipos.Socio;

// Boceto "Mis bonos": bono, valor, vencimiento y estado; un bono disponible se usa desde Compras
@SuppressWarnings("serial")
public class PanelMisBonos extends PanelTabla<BonoDescuento> {
    private final Socio socio;

    public PanelMisBonos(PanelDashboard tablero, Socio socio) {
        super(tablero, "Mis bonos", "Bono", "Valor", "Vence el", "Estado");
        // Al consultar el estado, el bono pasa a VENCIDO si ya pasó su fecha
        this.socio = socio;
        ponerDebajoDeLaTabla(new JLabel("Puedes usar un bono disponible desde Compras.", SwingConstants.CENTER));
        agregarBotonVolver("Volver al menú");
        refrescar();
    }

    @Override
    protected void llenar() {
        for (BonoDescuento bono : socio.getBonos()) {
            tabla.agregarFila(bono, "Premio de " + bono.getGanador().getTorneo().getNombre(),
                    Formato.porcentaje(bono.getPorcentaje() * 100) + " de descuento",
                    bono.getFechaVencimiento(), bono.getEstado());
        }
    }

    @Override
    protected void ejecutarAccion(String comando) {
    }
}
