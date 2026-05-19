package org.example;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Boid extends Agent {
    Random rand;
    int speed;
    int fov; // field of view
    int distance; // distance at which to process other boids
    int maxAngleRotation; // max angle that a boid can rotate in a frame
    Triangle triangle;
    ArrayList<Triangle> boids;

    protected void setup() {
        rand = new Random();
        boids = new ArrayList<>();
        speed = 5;
        fov = 270;
        distance = 25;
        maxAngleRotation = 5;

        Color c = new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255));
        triangle = new Triangle(rand.nextInt(800), rand.nextInt(600), rand.nextInt(360), c);

        addBehaviour(new ReceiveMessage());
    }

    class ReceiveMessage extends CyclicBehaviour {
        boolean updating = false;

        @Override
        public void action() {
            ACLMessage msg = receive();

            if (msg != null) {
                String content = msg.getContent();
                switch (content) {
                    case "delete" ->
                        doDelete();
                    case "beginUpdate" ->
                        updating = true;
                    case "endUpdate" -> {
                        updating = false;
                        addBehaviour(new UpdatePosition());
                    }
                    default -> {
                        Pattern pattern = Pattern.compile("x=(\\d+), y=(\\d+), angle=(\\d+), color=.*r=(\\d*),g=(\\d*),b=(\\d*)");
                        Matcher matcher = pattern.matcher(msg.getContent());

                        if (!matcher.find()) {
                            System.out.println("boid - regex failed");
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
                        boids.add(triangle);}
                }
            } else block();
        }
    }

    class UpdatePosition extends OneShotBehaviour {
        public void action() {
            ArrayList<Triangle> boidsToProcess = new ArrayList<>();
            for (Triangle tri : boids)
                if (getDistance(triangle.x, triangle.y, tri.x, tri.y) <= distance)
                    boidsToProcess.add(tri);

            removeSelf(boidsToProcess);
            updateAngle(boidsToProcess);
            updateTranslationAndRotation();

            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("manager", AID.ISLOCALNAME));
            msg.setContent(triangle.toString());
            send(msg);
        }

        int getDistance(int x1, int y1, int x2, int y2) {
            return (int) Math.round(Math.sqrt(Math.pow((x2 - x1), 2) + Math.pow((y2 - y1), 2)));
        }

        void removeSelf(List<Triangle> triangles) {
            for (Triangle tri : triangles) {
                if (triangle.x == tri.x && triangle.y == tri.y) {
                    triangles.remove(tri);
                    return;
                }
            }
        }

        void updateAngle(List<Triangle> triangles) {
            if (triangles.isEmpty()) return;

            int sum = triangles.stream().map(x -> x.angle).reduce(0, Integer::sum);
            int targetAngle = sum / triangles.size();

            int a = targetAngle - triangle.angle;
            if (a > 180) a -= 360;
            else if (a <= -180) a += 360;
            if (a > 0) triangle.angle -= maxAngleRotation;
            else if (a < 0) triangle.angle += maxAngleRotation;

            if (triangle.angle < 0) triangle.angle += 360;
            else if(triangle.angle > 360) triangle.angle -= 360;
        }

        void updateTranslationAndRotation() {
            double rad = triangle.angle * Math.PI / 180;
            int x = (int) Math.round(Math.sin(rad) * speed);
            int y = (int) Math.round(-Math.cos(rad) * speed);

            triangle.x += x;
            triangle.y += y;

            // clamp x y within screen bounds
            if (triangle.x > 800) triangle.x -= 800;
            else if (triangle.x < 0) triangle.x += 800;
            if (triangle.y > 500) triangle.y -= 500;
            else if (triangle.y < 0) triangle.y += 500;

        }
    }
}
