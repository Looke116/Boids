package org.example;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

import java.awt.*;
import java.util.Random;

public class Boid extends Agent {
    Random rand;
    int speed;
    Triangle triangle;

    protected void setup() {
        rand = new Random();
        speed = 10;

        Color c = new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255));
        triangle = new Triangle(rand.nextInt(800), rand.nextInt(600), rand.nextInt(360), c);

        addBehaviour(new ProcessInformation());
        addBehaviour(new TickerBehaviour(this, 100) {
            @Override
            protected void onTick() {
                double rad = triangle.angle * Math.PI / 180;
                int x = (int) Math.round(Math.sin(rad)* speed);
                int y = (int) Math.round(-Math.cos(rad)* speed);

                triangle.x += x;
                triangle.y += y;

                // clamp x y within screen bounds
                if (triangle.x > 800) triangle.x -= 800;
                else if (triangle.x < 0) triangle.x += 800;
                if (triangle.y > 500) triangle.y -= 500;
                else if (triangle.y < 0) triangle.y += 500;

                ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
                msg.addReceiver(new AID("manager", AID.ISLOCALNAME));
                msg.setContent(triangle.toString());
                send(msg);
            }
        });
    }

    class ProcessInformation extends CyclicBehaviour {
        @Override
        public void action() {
            ACLMessage msg = receive();

            if (msg != null) {
                if (msg.getContent().equals("delete")) {
                    doDelete();
                }
            } else block();
        }
    }
}
