import java.awt.*;
import javax.swing.*;

public class Theme {

    public static Color NAVY = new Color(20, 33, 61);
    public static Color RED = new Color(214, 40, 57);
    public static Color BACKGROUND = new Color(244, 246, 250);
    public static Color WHITE = Color.WHITE;
    public static Color GRAY = new Color(123, 132, 149);

    public static Font title = new Font("Segoe UI", Font.BOLD, 25);
    public static Font heading = new Font("Segoe UI", Font.BOLD, 18);
    public static Font normal = new Font("Segoe UI", Font.PLAIN, 14);
    public static Font button = new Font("Segoe UI", Font.BOLD, 14);

    public static JButton createButton(String text) {

        JButton btn = new JButton(text);

        btn.setBackground(RED);
        btn.setForeground(WHITE);
        btn.setFont(button);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }
}
