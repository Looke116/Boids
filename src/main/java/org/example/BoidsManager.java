package org.example;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.FIPAAgentManagement.Envelope;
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
    ACLMessage periodicUpdate;
    ACLMessage beginUpdate;
    ACLMessage endUpdate;
    int fps = 10;

    ReceiveBoidsUpdate receiveBoidsUpdateBehaviour;
    UpdateBehaviour updateBehaviour;

    protected void setup() {
        boidsGUI = new BoidsGUI();
        boidsGUI.init();
        boids = new ArrayList<>();
        boidsDetails = new HashMap<>();
        periodicUpdate = new ACLMessage(ACLMessage.INFORM);
        beginUpdate = new ACLMessage(ACLMessage.INFORM);
        endUpdate = new ACLMessage(ACLMessage.INFORM);

        beginUpdate.setContent("beginUpdate");
        endUpdate.setContent("endUpdate");

        receiveBoidsUpdateBehaviour = new ReceiveBoidsUpdate();
        updateBehaviour = new UpdateBehaviour(this, 1000 / fps);

        boidsGUI.startButton.addActionListener(_ -> {
            boidsCount = boidsGUI.slider.getValue();
            createBoids();
        });
        boidsGUI.endButton.addActionListener(_ -> {
            deleteBoids();
            boidsDetails.clear();
            boids.clear();
        });
    }

    void createBoids() {
        PlatformController container = getContainerController();
        try {
            for (int i = 0; i < boidsCount; i++) {
                String localName = "boid_" + i;
                AgentController boid = container.createNewAgent(localName, "org.example.Boid", null);
                boid.start();
                AID aid =new AID(localName, AID.ISLOCALNAME);
                boids.add(aid);
                periodicUpdate.addReceiver(aid);
                beginUpdate.addReceiver(aid);
                endUpdate.addReceiver(aid);

                addBehaviour(receiveBoidsUpdateBehaviour);
                addBehaviour(updateBehaviour);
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

        removeBehaviour(receiveBoidsUpdateBehaviour);
        removeBehaviour(updateBehaviour);
    }

    class UpdateBehaviour extends TickerBehaviour {
        public UpdateBehaviour(Agent a, long period) {
            super(a, period);
        }

        @Override
        protected void onTick() {
            send(beginUpdate);

            for (AID aid : boidsDetails.keySet()) {
                periodicUpdate.setContent(boidsDetails.get(aid).toString());
                send(periodicUpdate);
            }

            send(endUpdate);

            boidsGUI.setTriangles(boidsDetails.values().toArray(new Triangle[0]));
            boidsGUI.updateDisplay();
        }
    }

    class ReceiveBoidsUpdate extends CyclicBehaviour {
        @Override
        public void action() {
            ACLMessage msg = receive();

            if (msg != null) {
                Pattern pattern = Pattern.compile("x=(\\d+), y=(\\d+), angle=(\\d+), color=.*r=(\\d*),g=(\\d*),b=(\\d*)");
                Matcher matcher = pattern.matcher(msg.getContent());

                if (!matcher.find()) {
                    System.out.println("manager - regex failed");
                    System.out.println(msg.getContent());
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
