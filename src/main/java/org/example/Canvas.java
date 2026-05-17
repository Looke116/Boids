package org.example;

import javax.swing.*;
import java.awt.*;

public class Canvas extends JPanel {
    Triangle[] triangles;
    Triangle triangle = new Triangle(50, 50, 0, new Color(0, 0, 0));

    public void paintComponent(Graphics g) {
//        if (triangles == null) return;

        g.clearRect(0, 0, getWidth(), getHeight());
//        for (Triangle triangle : triangles) {
        g.setColor(triangle.color);
        g.drawPolygon(triangle.getPolygon());
//        }
    }
}
