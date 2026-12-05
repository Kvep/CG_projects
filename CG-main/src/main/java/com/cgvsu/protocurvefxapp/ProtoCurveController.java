package com.cgvsu.protocurvefxapp;

import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.util.ArrayList;

public class ProtoCurveController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;

    private static final int POINT_RADIUS = 3;
    private static final int CURVE_SEGMENTS = 300;

    ArrayList<Point2D> points = new ArrayList<Point2D>();

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) -> canvas.setWidth(newValue.doubleValue()));
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) -> canvas.setHeight(newValue.doubleValue()));

        canvas.setOnMouseClicked(event ->
                handleMouseClick(canvas.getGraphicsContext2D(), event));

    }

    private void handleMouseClick(GraphicsContext graphicsContext, MouseEvent event) {
        switch (event.getButton()) {
            case PRIMARY -> handlePrimaryClick(canvas.getGraphicsContext2D(), event);
            case SECONDARY -> handleSecondaryClick(canvas.getGraphicsContext2D(), event);
        }
    }

    private void handlePrimaryClick(GraphicsContext graphicsContext, MouseEvent event) {
        final Point2D clickPoint = new Point2D(event.getX(), event.getY());
        points.add(clickPoint);
        redraw();
    }

    private void handleSecondaryClick(GraphicsContext graphicsContext, MouseEvent event) {
        if (!points.isEmpty()) {
            points.remove(points.size() - 1);
        }
        redraw();
    }

    private void redraw() {
        GraphicsContext graphicsContext = canvas.getGraphicsContext2D();
        graphicsContext.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (points.size() >= 2) {
            drawPolygon(graphicsContext);
            drawBezierCurve(graphicsContext);
        }

        drawAllPoints(graphicsContext);
    }

    private double binomialCoefficient(int n, int k) {
        double answer = 1;
        for (int i = k + 1; i <= n; i++) {
            answer *= i;
        }
        for (int i = 1; i <= n - k; i++) {
            answer /= i;
        }
        return answer;
    }

    private double calculateB(int k, int n, double t) {
        double b = binomialCoefficient(n, k) * Math.pow(t, k) * Math.pow(1 - t, n - k);
        return  b;
    }

    private Point2D calculatePointsPk(double t) {
        double x = 0, y = 0;
        for (int k = 0; k < points.size(); k++) {
            double b = calculateB(k, points.size() - 1, t);
            x += points.get(k).getX() * b;
            y+= points.get(k).getY() * b;
        }

        return new Point2D(x, y);
    }

    private void drawAllPoints(GraphicsContext graphicsContext) {
        for (int i = 0; i < points.size(); i++) {
            Point2D p = points.get(i);
            graphicsContext.fillOval(p.getX() - POINT_RADIUS, p.getY() - POINT_RADIUS,
                    2 * POINT_RADIUS, 2 * POINT_RADIUS);
        }
    }

    private void drawPolygon(GraphicsContext graphicsContext) {
        graphicsContext.setStroke(Color.GRAY);
        graphicsContext.setLineWidth(1);

        for (int i = 0; i < points.size() - 1; i++) {
            Point2D p1 = points.get(i);
            Point2D p2 = points.get(i + 1);
            graphicsContext.strokeLine(p1.getX(), p1.getY(), p2.getX(), p2.getY());
        }
    }

    private void drawBezierCurve(GraphicsContext graphicsContext) {
       graphicsContext.setStroke(Color.BLACK);
       graphicsContext.setLineWidth(1.5);

       Point2D previousPoint = calculatePointsPk(0);
       for (int i = 1; i <= CURVE_SEGMENTS; i++) {
           double t = (double) i / CURVE_SEGMENTS;
           Point2D currentPoint = calculatePointsPk(t);

           graphicsContext.strokeLine(previousPoint.getX(), previousPoint.getY(),
                   currentPoint.getX(), currentPoint.getY());

           previousPoint = currentPoint;
       }
    }

}