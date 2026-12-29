package minios.vue;

import java.awt.*;
import javax.swing.Icon;

/** Pictogrammes du bureau, dessinés dans un carré commun de 20 pixels. */
class IconeMenu implements Icon {
    private final int numero;

    IconeMenu(int numero) { this.numero = numero; }
    public int getIconWidth() { return 20; }
    public int getIconHeight() { return 20; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D d = (Graphics2D) g.create();
        d.translate(x, y);
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        d.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        d.setColor(new Color(152, 200, 255));
        switch (numero) {
            case 0:
                d.drawRoundRect(4, 2, 12, 16, 3, 3);
                d.drawLine(7, 7, 13, 7);
                d.drawLine(7, 11, 12, 11);
                break;
            case 1:
                d.drawRoundRect(3, 2, 14, 16, 3, 3);
                d.drawLine(6, 7, 14, 7);
                for (int i = 6; i <= 14; i += 4) {
                    d.fillOval(i-1, 10, 2, 2);
                    d.fillOval(i-1, 14, 2, 2);
                }
                break;
            case 2:
                d.drawRoundRect(2, 3, 16, 14, 3, 3);
                d.drawPolyline(new int[]{4, 7, 9, 12, 14, 16}, new int[]{11, 11, 7, 13, 9, 9}, 6);
                break;
            case 3:
                d.drawRoundRect(5, 6, 10, 12, 3, 3);
                d.drawLine(3, 5, 17, 5);
                d.drawLine(8, 2, 12, 2);
                d.drawLine(10, 9, 10, 14);
                break;
            default:
                d.drawOval(2, 2, 16, 16);
                d.drawLine(10, 5, 10, 10);
                d.drawLine(10, 10, 14, 12);
        }
        d.dispose();
    }
}
