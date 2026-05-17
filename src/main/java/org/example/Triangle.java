package org.example;

import java.awt.*;

public class Triangle {
    int x, y, angle;
    Color color;

    public Triangle() {
    }

    public Triangle(int x, int y, int angle, Color color) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.color = color;
    }

    public Polygon getPolygon() {
        int x1, y1, x2, y2, x3, y3, bigOffset, smallOffset;

        bigOffset = 33; // 50 * 2/3
        smallOffset = 16; // 50 * 1/3

        // build triangle
        x1 = 0;
        y1 = -bigOffset;

        x2 = smallOffset;
        y2 = smallOffset;

        x3 = -smallOffset;
        y3 = smallOffset;

        // rotate points
        double rad = angle * Math.PI / 180;
        Polygon polygon = new Polygon();
        polygon.addPoint((int) Math.round(x1 * Math.cos(rad) - y1 * Math.sin(rad)),
                         (int) Math.round(y1 * Math.cos(rad) + x1 * Math.sin(rad)));
        polygon.addPoint((int) Math.round(x2 * Math.cos(rad) - y2 * Math.sin(rad)),
                         (int) Math.round(y2 * Math.cos(rad) + x2 * Math.sin(rad)));
        polygon.addPoint((int) Math.round(x3 * Math.cos(rad) - y3 * Math.sin(rad)),
                         (int) Math.round(y3 * Math.cos(rad) + x3 * Math.sin(rad)));

        // translate
        for (int i = 0; i < 3; i++) {
            polygon.xpoints[i] += x;
            polygon.ypoints[i] += y;
        }
        return polygon;
    }

    @Override
    public String toString() {
        return "Triangle{" +
                "x=" + x +
                ", y=" + y +
                ", angle=" + angle +
                ", color=" + color +
                '}';
    }
}
