package src;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BotaoEstilizado extends JButton {
    private Color corBase;
    private Color corHover;
    private boolean mouseEmCima = false;
    private int raio = 10;

    public BotaoEstilizado(String texto, Color corBase, Color corTexto) {
        super(texto);
        this.corBase = corBase;
        this.corHover = calcularHover(corBase);

        setFont(Tema.FONTE_BOTAO);
        setForeground(corTexto);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(8, 14, 8, 14));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                mouseEmCima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                mouseEmCima = false;
                repaint();
            }
        });
    }

    public void atualizarCores(Color novaBase, Color novoTexto) {
        this.corBase = novaBase;
        this.corHover = calcularHover(novaBase);
        setForeground(novoTexto);
        repaint();
    }

    private Color calcularHover(Color c) {
        int r = Math.min(255, Math.max(0, c.getRed() + (Tema.modoNoturno ? 18 : -15)));
        int g = Math.min(255, Math.max(0, c.getGreen() + (Tema.modoNoturno ? 18 : -15)));
        int b = Math.min(255, Math.max(0, c.getBlue() + (Tema.modoNoturno ? 18 : -15)));
        return new Color(r, g, b);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(mouseEmCima ? corHover : corBase);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), raio, raio);

        g2.dispose();
        super.paintComponent(g);
    }
}