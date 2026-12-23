package lostfound.ui;

import java.awt.Color;
import java.awt.Dimension;
import lostfound.Status;

// Coloured label that says Lost, Found or Returned
class StatusLabel extends RoundLabel {

    StatusLabel() {
        super("", Theme.TEXT, Color.WHITE);
        setFont(Theme.STRONG.deriveFont(13f));
        setPreferredSize(new Dimension(84, 26));
    }

    void setStatus(Status status) {
        setText(status.toString());
        setForeground(Theme.textColor(status));
        setBackground(Theme.backColor(status));
    }
}
