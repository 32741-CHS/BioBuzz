package org.firstinspires.ftc.teamcode.utils.positionals;

public class Vector3D extends Vector2D {
    private double z;

    public Vector3D(double x, double y, double z, double mag) {
        super(x, y, mag);
        this.z = z;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

}
