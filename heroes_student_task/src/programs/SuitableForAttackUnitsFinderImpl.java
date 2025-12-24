package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl
        implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow,
                                       boolean isLeftArmyTarget) {

        List<Unit> result = new ArrayList<>();

        for (List<Unit> row : unitsByRow) {

            Unit[] line = new Unit[27];

            for (Unit u : row) {
                if (u.isAlive()) {
                    line[u.getyCoordinate()] = u;
                }
            }

            for (Unit u : row) {
                if (!u.isAlive()) continue;

                int y = u.getyCoordinate();

                boolean blocked;

                if (isLeftArmyTarget) {
                    blocked = (y + 1 < line.length && line[y + 1] != null);
                } else {

                    blocked = (y - 1 >= 0 && line[y - 1] != null);
                }

                if (!blocked) {
                    result.add(u);
                }
            }
        }
        return result;
    }
}
