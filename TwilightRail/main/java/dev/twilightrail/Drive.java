package dev.twilightrail;

import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.Train;

/** Grades are properties of the assembled carriages. Never scan the train's blocks per tick. */
public interface Drive {
    int rail$grade();
    void rail$grade(int grade);

    static int scan(CarriageContraption contraption) {
        int grade = 0;
        for (var info : contraption.getBlocks().values()) {
            var state = info.state();
            if (state.is(TwilightRail.ELECTRIC.get())) return 3;
            if (state.is(TwilightRail.DIESEL.get())) grade = 2;
            else if (state.is(TwilightRail.STEAM.get()) && grade == 0) grade = 1;
        }
        return grade;
    }

    static int grade(Train train) {
        int grade = 0;
        for (int i = 0; i < train.carriages.size() && grade < 3; i++)
            grade = Math.max(grade, ((Drive) train.carriages.get(i)).rail$grade());
        return grade;
    }

    static int kph(Train train) {
        return 40 * (1 + grade(train));
    }

    static float limit(Train train) {
        // Create stores speed in blocks per game tick (1 m, 20 ticks per second).
        return kph(train) / 72f;
    }
}
