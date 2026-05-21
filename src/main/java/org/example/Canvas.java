package org.example;

import javax.swing.*;
import java.awt.*;

public class Canvas extends JPanel {
    Triangle[] triangles;

    public void paintComponent(Graphics g) {
        if (triangles == null) return;

        g.clearRect(0, 0, getWidth(), getHeight());
        for (Triangle triangle : triangles) {
            g.setColor(triangle.color);
            g.fillPolygon(triangle.getPolygon());

//            int distance = 25;
//            double angle = triangle.angle * Math.PI / 180;
//            int x = (distance * Math.sin(angle)) + triangle.x;
//            int y = (distance * -Math.cos(angle)) + triangle.y;
//            g.drawLine(triangle.x,triangle.y, x,y);
        }
    }
}
