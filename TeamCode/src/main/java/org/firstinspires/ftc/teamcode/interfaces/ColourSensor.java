package org.firstinspires.ftc.teamcode.interfaces;

import org.firstinspires.ftc.teamcode.subsystems.colour_sensors.BallColor;
import org.firstinspires.ftc.teamcode.subsystems.colour_sensors.BallSize;

public interface ColourSensor {
    default BallSize ballSize() {
        BallSize returnVal = BallSize.None;
        if (isRedBall()) returnVal = BallSize.Big;
        if (isBlueBall()) returnVal = BallSize.Big;
        if (isYellowBall()) returnVal = BallSize.Small;
        return returnVal;
    }

    boolean isRedBall();

    boolean isBlueBall();

    boolean isYellowBall();

    default BallColor ballColour() {
        BallColor returnVal = BallColor.None;
        if (isRedBall()) returnVal = BallColor.Red;
        if (isYellowBall()) returnVal = BallColor.Blue;
        return returnVal;
    }


}

