package org.firstinspires.ftc.teamcode.utils.positionals;

public class Coordinate3D extends Coordinate2D {

    private double z;

    public Coordinate3D(double x, double y, double z) {
        super(x, y);
        this.z = z;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

}
