package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name="Mecanum Power", group="Linear Opmode")
public class MecanumPower extends LinearOpMode {

    // Declare motors
    private DcMotor frontLeft = null;
    private DcMotor frontRight = null;
    private DcMotor backLeft = null;
    private DcMotor backRight = null;
    private DcMotor intake = null;
    private DcMotor spinner = null;
    
    // Declare servos
    private Servo servo1 = null;
    
    // Servo position variable
    private double servo1Position = 0.5;

    @Override
    public void runOpMode() {
        
        // Initialize hardware
        frontLeft = hardwareMap.get(DcMotor.class, "front_left");
        frontRight = hardwareMap.get(DcMotor.class, "front_right");
        backLeft = hardwareMap.get(DcMotor.class, "back_left");
        backRight = hardwareMap.get(DcMotor.class, "back_right");
        intake = hardwareMap.get(DcMotor.class, "intake");
        spinner = hardwareMap.get(DcMotor.class, "spinner");
        servo1 = hardwareMap.get(Servo.class, "servo1");

        // Set motor directions
        frontLeft.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.REVERSE);
        frontRight.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.FORWARD);
        intake.setDirection(DcMotor.Direction.FORWARD);
        spinner.setDirection(DcMotor.Direction.FORWARD);

        // Set zero power behavior
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        spinner.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); // updated from FLOAT to BRAKE

        // Set initial servo position
        servo1.setPosition(servo1Position);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Gamepad 1: Mecanum drive
            double drive = Math.pow(-gamepad1.left_stick_y, 3);
            double strafe = Math.pow(gamepad1.left_stick_x, 3);
            double turn = Math.pow(gamepad1.right_stick_x, 3);

            double frontLeftPower = drive + strafe + turn;
            double frontRightPower = drive - strafe - turn;
            double backLeftPower = drive - strafe + turn;
            double backRightPower = drive + strafe - turn;

            double max = Math.max(Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                                  Math.max(Math.abs(backLeftPower), Math.abs(backRightPower)));
            if (max > 1.0) {
                frontLeftPower /= max;
                frontRightPower /= max;
                backLeftPower /= max;
                backRightPower /= max;
            }

            frontLeft.setPower(frontLeftPower);
            frontRight.setPower(frontRightPower);
            backLeft.setPower(backLeftPower);
            backRight.setPower(backRightPower);

            // Gamepad 2: Intake control
            if (gamepad2.right_bumper) {
                intake.setPower(1.0);
            } else if (gamepad2.left_bumper) {
                intake.setPower(-1.0);
            } else {
                intake.setPower(0.0);
            }

            // Gamepad 2: Spinner control — stops immediately when buttons are released
            if (gamepad2.a) {
                spinner.setPower(0.48);
            } else if (gamepad2.b) {
                spinner.setPower(-0.48);
            } else {
                spinner.setPower(0.0); // spinner stops with BRAKE behavior
            }

            // Gamepad 2: Servo preset positions using D-pad
            if (gamepad2.dpad_left) {
                servo1Position = 0.27;
            } else if (gamepad2.dpad_up) {
                servo1Position = 0.5;
            } else if (gamepad2.dpad_right) {
                servo1Position = 0.6;
            }
            servo1.setPosition(servo1Position);

            // Telemetry
            telemetry.addData("Status", "Running");
            telemetry.addData("Front Left Power", "%.2f", frontLeftPower);
            telemetry.addData("Front Right Power", "%.2f", frontRightPower);
            telemetry.addData("Back Left Power", "%.2f", backLeftPower);
            telemetry.addData("Back Right Power", "%.2f", backRightPower);
            telemetry.addData("Intake Power", "%.2f", intake.getPower());
            telemetry.addData("Spinner Power", "%.2f", spinner.getPower());
            telemetry.addData("Servo Position", "%.2f", servo1Position);
            telemetry.update();
        }
    }
}
