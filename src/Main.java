package src;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("OptionPane.messageFont", Tema.FONTE_CORPO);
            UIManager.put("OptionPane.buttonFont", Tema.FONTE_BOTAO);
            UIManager.put("TextField.font", Tema.FONTE_CORPO);
            UIManager.put("Label.font", Tema.FONTE_CORPO);
        } catch (Exception ignored) {}
        
        GerenciadorJson.carregarConfig();

        SwingUtilities.invokeLater(() -> {
            new TelaPerfis().setVisible(true);
        });
    }
}
