package org.example;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;
import jade.wrapper.AgentController;
import jade.wrapper.PlatformController;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BoidsManager extends Agent {
    BoidsGUI boidsGUI;
    int boidsCount;
    List<AID> boids;
    Map<AID, Triangle> boidsDetails;

    protected void setup() {
        boidsGUI = new BoidsGUI();
        boidsGUI.init();
        boids = new ArrayList<>();
        boidsDetails = new HashMap<>();

        boidsGUI.startButton.addActionListener(_ -> {
            boidsCount = boidsGUI.slider.getValue();
            createBoids();
        });
        boidsGUI.endButton.addActionListener(_ -> {
            deleteBoids();
            boidsDetails.clear();
            boids.clear();
        });

        addBehaviour(new ReceiveUpdate());
        addBehaviour(new TickerBehaviour(this, 100) {
            @Override
            protected void onTick() {
//                ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
//                for (AID aid : boids) {
//                    msg.addReceiver(aid);
//                }
//
//                for (AID aid : boidsDetails.keySet()) {
//                    Envelope envelope = new Envelope();
//                    msg.setContent(boidsDetails.get(aid).toString());
//                    msg.setSender(aid);
//                    send(msg);
//                }

                boidsGUI.setTriangles(boidsDetails.values().toArray(new Triangle[0]));
                boidsGUI.updateDisplay();
            }
        });
    }

    void createBoids() {
        PlatformController container = getContainerController();
        try {
            for (int i = 0; i < boidsCount; i++) {
                String localName = "boid_" + i;
                AgentController boid = container.createNewAgent(localName, "org.example.Boid", null);
                boid.start();
                boids.add(new AID(localName, AID.ISLOCALNAME));
            }
        } catch (Exception e) {
            System.err.println("Exception while adding boids: " + e);
            e.printStackTrace();
        }
    }

    void deleteBoids() {
        ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
        msg.setContent("delete");
        for (AID aid : boids) {
            msg.addReceiver(aid);
        }
        send(msg);
    }

    class ReceiveUpdate extends CyclicBehaviour {
        @Override
        public void action() {
            ACLMessage msg = receive();

            if (msg != null) {
                Pattern pattern = Pattern.compile("x=(\\d+), y=(\\d+), angle=(\\d+), color=.*r=(\\d*),g=(\\d*),b=(\\d*)");
                Matcher matcher = pattern.matcher(msg.getContent());

                if (!matcher.find()) {
                    System.out.println("regex failed");
                    return;
                }

                Triangle triangle = new Triangle();
                triangle.x = Integer.parseInt(matcher.group(1));
                triangle.y = Integer.parseInt(matcher.group(2));
                triangle.angle = Integer.parseInt(matcher.group(3));
                int r = Integer.parseInt(matcher.group(4));
                int g = Integer.parseInt(matcher.group(5));
                int b = Integer.parseInt(matcher.group(6));
                triangle.color = new Color(r, g, b);
                boidsDetails.put(msg.getSender(), triangle);
            } else block();
        }
    }
}
