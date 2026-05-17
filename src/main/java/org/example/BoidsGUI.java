package org.example;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class BoidsGUI extends JFrame{
    JPanel toolbar = new JPanel();
    Canvas display = new Canvas();

    void init () {
        JLabel label = new JLabel("500 Boids");
        JFormattedTextField textField = new JFormattedTextField(500);
        JButton startButton = new JButton("Start");
        JSlider slider = new JSlider(JSlider.HORIZONTAL, 0, 1000, 500);

        textField.addActionListener(_ -> slider.setValue(Integer.parseInt(textField.getText())));
        slider.addChangeListener(_ -> {
            label.setText(slider.getValue() + " Boids");
            textField.setText(String.valueOf(slider.getValue()));
        });
        startButton.addActionListener(_ -> {
            display.triangle.angle += 15;
            display.update(display.getGraphics());
        });

        toolbar.setBorder(new LineBorder(new Color(0,0,255),4));
        toolbar.add(startButton);
        toolbar.add(slider);
        toolbar.add(textField);
        toolbar.add(label);
        toolbar.setSize(800, 100);

        display.setBorder(new LineBorder(new Color(0,255,0),4));
        display.setSize(800, 500);

        this.setTitle("Boids GUI");
        this.setLayout(new BorderLayout());
        this.add(toolbar, BorderLayout.NORTH);
        this.add(display, BorderLayout.CENTER);
        this.setSize(800, 600);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        this.setVisible(true);
    }

    public static void main(String[] args) {
        BoidsGUI boidsGUI = new BoidsGUI();
        boidsGUI.init();
    }
}

