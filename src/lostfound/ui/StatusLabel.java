package lostfound.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JLabel;
import lostfound.Status;

// Coloured label that says Lost, Found or Returned
class StatusLabel extends JLabel {
    private Status status;

    StatusLabel() {
        setFont(Theme.bold(13));
        setHorizontalAlignment(CENTER);
        setPreferredSize(new Dimension(84, 26));
    }

    void setStatus(Status status) {
        this.status = status;
        setText(status.toString());
        setForeground(Theme.textColor(status));
    }

    protected void paintComponent(Graphics g) {
        Theme.smooth(g).setColor(Theme.backColor(status));
        g.fillRoundRect(0, (getHeight() - 26) / 2, getWidth(), 26, 26, 26);
        super.paintComponent(g);
    }
}
