package src;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ToastNotificacao extends JWindow {
    public static void mostrar(JFrame pai, String titulo, String subtitulo, Color corDestaque) {
        ToastNotificacao toast = new ToastNotificacao(pai, titulo, subtitulo, corDestaque);
        toast.setVisible(true);

        Timer timerFechar = new Timer(2600, e -> toast.dispose());
        timerFechar.setRepeats(false);
        timerFechar.start();
    }

    private ToastNotificacao(JFrame pai, String titulo, String subtitulo, Color corDestaque) {
        super(pai);
        setBackground(new Color(0, 0, 0, 0));

        JPanel painel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(24, 28, 38, 245));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                g2.setStroke(new BasicStroke(2f));
                g2.setColor(corDestaque);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);

                g2.dispose();
            }
        };
        painel.setOpaque(false);
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font(Tema.FAMILIA_FONTE, Font.BOLD, 16));
        lblTitulo.setForeground(corDestaque);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(Tema.FONTE_CORPO);
        lblSub.setForeground(Color.WHITE);

        painel.add(lblTitulo);
        painel.add(Box.createVerticalStrut(3));
        painel.add(lblSub);

        add(painel);
        pack();

        if (pai != null && pai.isShowing()) {
            int x = pai.getX() + pai.getWidth() - getWidth() - 28;
            int y = pai.getY() + pai.getHeight() - getHeight() - 56;
            setLocation(x, y);
        } else {
            setLocationRelativeTo(null);
        }
    }
}