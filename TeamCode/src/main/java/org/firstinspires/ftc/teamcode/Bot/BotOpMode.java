package org.firstinspires.ftc.teamcode.Bot;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.infinite;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

public abstract class BotOpMode extends OpMode {
    protected Bot bot;

    @Override
    public void init() {
        Scheduler.reset();
        bot = new Bot(this);
        bot.gate.close();

        schedule(
                bot.limelight.periodic(),
                bot.armHinge.periodic(),
                bot.flipper.periodic(),
                bot.shooter.periodic(),
                infinite(bot.follower::update),
                infinite(bot::updateRunningAverages),
                infinite(bot::updateBotposeStorage)
        );
    }

    @Override
    public void start() {
        resetRuntime();
    }

    @Override
    public void init_loop() {
        Scheduler.execute();
        bot.telemetry.update();
    }

    @Override
    public void loop() {
        Scheduler.execute();
    }
}
