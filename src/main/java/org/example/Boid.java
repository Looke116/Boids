package org.example;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.lang.acl.ACLMessage;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Boid extends Agent {
    Random rand;
    int speed;
    int fov; // field of view
    int distance; // distance at which to process other boids
    int maxAngleRotation; // max angle that a boid can rotate in a frame
    int crowdingDistance;
    int edgeAvoidDistance;
    float nextX, nextY;
    Triangle triangle;
    Map<AID, Triangle> boids;

    protected void setup() {
        rand = new Random();
        boids = new HashMap<>();
        speed = 5;
        fov = 270;
        distance = 50;
        maxAngleRotation = 10;
        crowdingDistance = distance;
        edgeAvoidDistance = distance /2;

        Color c = new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255));
        triangle = new Triangle(rand.nextInt(800), rand.nextInt(500), rand.nextInt(360), c);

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
                    case "delete" -> doDelete();
                    case "beginUpdate" -> updating = true;
                    case "endUpdate" -> {
                        updating = false;
                        addBehaviour(new UpdatePosition());
                    }
                    default -> {
                        Pattern pattern = Pattern.compile("x=(-*\\d+\\.\\d+), y=(-*\\d+\\.\\d+), angle=(-*\\d+\\.\\d+), color=.*r=(\\d+),g=(\\d+),b=(\\d+)");
                        Matcher matcher = pattern.matcher(msg.getContent());

                        if (!matcher.find()) {
                            System.out.println("boid - regex failed");
                            System.out.println(msg.getContent());
                            return;
                        }

                        Triangle triangle = new Triangle();
                        triangle.x = Float.parseFloat(matcher.group(1));
                        triangle.y = Float.parseFloat(matcher.group(2));
                        triangle.angle = Float.parseFloat(matcher.group(3));
                        int r = Integer.parseInt(matcher.group(4));
                        int g = Integer.parseInt(matcher.group(5));
                        int b = Integer.parseInt(matcher.group(6));
                        triangle.color = new Color(r, g, b);
                        boids.put(msg.getSender(), triangle);
                    }
                }
            } else block();
        }
    }

    class UpdatePosition extends OneShotBehaviour {
        public void action() {
            List<Triangle> localBoids = getLocalBoids();

            nextX = 0;
            nextY = 0;
            if (!localBoids.isEmpty()) {
                float angleAverage = 0, xAverage = 0, yAverage = 0;
                for (Triangle triangle : localBoids) {
                    xAverage += triangle.x;
                    yAverage += triangle.y;
                    angleAverage += triangle.angle;
                }

                xAverage /= localBoids.size();
                yAverage /= localBoids.size();
                angleAverage /= localBoids.size();

                alignToOthers(angleAverage, maxAngleRotation);
                avoidEdges();
                moveToCenter(xAverage, yAverage);
                avoidOthers(localBoids);
            }
            updateTranslationAndRotation();

            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(new AID("manager", AID.ISLOCALNAME));
            msg.setContent(triangle.toString());
            send(msg);
        }

        List<Triangle> getLocalBoids() {
            List<Triangle> boidsToProcess = new ArrayList<>();
            for (Triangle tri : boids.values()) {
                if (triangle.x == tri.x && triangle.y == tri.y) continue; // && triangle.angle == tri.angle

                double dist = Math.sqrt(Math.pow((tri.x - triangle.x), 2) + Math.pow((tri.y - triangle.y), 2));

                if ((dist <= distance) /*&& (isWithinView(triangle, tri))*/)
                    boidsToProcess.add(tri);
            }
            return boidsToProcess;
        }

        boolean isWithinView(Triangle self, Triangle target) {
            float x = target.x - self.x, y = target.y - self.y;
            float targetAngle = (float) Math.atan2(x, -y);
            float a = targetAngle - self.angle;
            if (a > 180) a -= 360;
            else if (a <= -180) a += 360;

            return a < fov / 2f;
        }

        void alignToOthers(float averageAngle, int maxAngleRotation) {
            float a = averageAngle - triangle.angle;
            if (a > 180) a -= 360;
            else if (a <= -180) a += 360;

            if (Math.abs(a) < maxAngleRotation) triangle.angle += a;
            else if (a > 0) triangle.angle += maxAngleRotation;
            else if (a < 0) triangle.angle -= maxAngleRotation;

            if (triangle.angle < 0) triangle.angle += 360;
            else if (triangle.angle > 360) triangle.angle -= 360;
        }

        void avoidEdges() {
            double frontAngleRadians = triangle.angle * Math.PI / 180;
            float x = (float) (Math.sin(frontAngleRadians) * speed);
            float y = (float) (-Math.cos(frontAngleRadians) * speed);

            int maxRot = maxAngleRotation + maxAngleRotation /2;

            if (triangle.x + x < edgeAvoidDistance) // left wall
                alignToOthers(90, maxRot);
            else if (triangle.x + x > 800 - edgeAvoidDistance) // right wall
                alignToOthers(270, maxRot);

            if (triangle.y + y < edgeAvoidDistance)
                alignToOthers(180, maxRot);
            else if (triangle.y + y > 500 - edgeAvoidDistance)
                alignToOthers(0, maxRot);
        }

        void moveToCenter(float averageX, float averageY) {
            // Translate to relative coordinates
            averageX -= triangle.x;
            averageY -= triangle.y;

            // Normalize vector
            double length = Math.sqrt(averageX * averageX + averageY * averageY);
            if (length == 0) return;
            averageX /= (float) length;
            averageY /= (float) length;

            nextX += averageX;
            nextY += averageY;
        }

        void avoidOthers(List<Triangle> triangles) {
            for (Triangle tri : triangles) {
                float dist = (float) Math.sqrt(Math.pow((tri.x - triangle.x), 2) + Math.pow((tri.y - triangle.y), 2));

                if (dist > crowdingDistance) continue;

                nextX += (triangle.x - tri.x) / dist * 2;
                nextY += (triangle.y - tri.y) / dist * 2;
            }
        }

        void updateTranslationAndRotation() {
            double frontAngleRadians = triangle.angle * Math.PI / 180;
            nextX += (float) (Math.sin(frontAngleRadians) * speed);
            nextY += (float) (-Math.cos(frontAngleRadians) * speed);

            triangle.x += nextX;
            triangle.y += nextY;

            // clamp x y within screen bounds
            if (triangle.x > 1000) triangle.x -= 1000;
            else if (triangle.x < 0) triangle.x += 1000;
            if (triangle.y > 700) triangle.y -= 700;
            else if (triangle.y < 0) triangle.y += 700;
        }
    }
}
