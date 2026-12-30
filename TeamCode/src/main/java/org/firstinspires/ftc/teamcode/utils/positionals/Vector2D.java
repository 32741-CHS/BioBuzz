package org.firstinspires.ftc.teamcode.utils.positionals;

public class Vector2D extends Coordinate2D {
    private double mag;

    public Vector2D(double x, double y, double mag) {
        super(x, y);
        this.mag = mag;
    }

    public double getMag() {
        return mag;
    }

    public void setMag(double mag) {
        this.mag = mag;
    }

}
