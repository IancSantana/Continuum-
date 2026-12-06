package src;
import java.awt.Color;
import java.awt.Font;

public class Tema {
    public static boolean modoNoturno = true;

    public static final String FAMILIA_FONTE = "Segoe UI";
    public static final Font FONTE_LOGO = new Font(FAMILIA_FONTE, Font.BOLD, 20);
    public static final Font FONTE_TITULO_GRANDE = new Font(FAMILIA_FONTE, Font.BOLD, 28);
    public static final Font FONTE_TITULO_CARD = new Font(FAMILIA_FONTE, Font.BOLD, 15);
    public static final Font FONTE_CORPO = new Font(FAMILIA_FONTE, Font.PLAIN, 13);
    public static final Font FONTE_BOTAO = new Font(FAMILIA_FONTE, Font.BOLD, 12);
    public static final Font FONTE_PEQUENA = new Font(FAMILIA_FONTE, Font.PLAIN, 11);

    public static Color fundoJanela() {
        return modoNoturno ? new Color(18, 20, 26) : new Color(244, 246, 249);
    }

    public static Color fundoBarra() {
        return modoNoturno ? new Color(24, 27, 34) : new Color(255, 255, 255);
    }

    public static Color fundoCard() {
        return modoNoturno ? new Color(28, 32, 41) : Color.WHITE;
    }

    public static Color fundoCardConcluido() {
        return modoNoturno ? new Color(22, 25, 32) : new Color(238, 241, 245);
    }

    public static Color fundoSecundario() {
        return modoNoturno ? new Color(38, 43, 54) : new Color(228, 232, 238);
    }

    public static Color bordaSutil() {
        return modoNoturno ? new Color(46, 52, 66) : new Color(218, 223, 230);
    }

    public static Color textoPrincipal() {
        return modoNoturno ? new Color(237, 240, 245) : new Color(24, 28, 36);
    }

    public static Color textoSecundario() {
        return modoNoturno ? new Color(148, 156, 172) : new Color(100, 110, 125);
    }

    public static Color primario() {
        return modoNoturno ? new Color(99, 102, 241) : new Color(79, 70, 229);
    }

    public static Color sucesso() {
        return modoNoturno ? new Color(34, 197, 94) : new Color(22, 163, 74);
    }

    public static Color alerta() {
        return modoNoturno ? new Color(245, 158, 11) : new Color(217, 119, 6);
    }

    public static Color dourado() {
        return new Color(245, 185, 45);
    }

    public static Color perigo() {
        return modoNoturno ? new Color(239, 68, 68) : new Color(220, 38, 38);
    }
}