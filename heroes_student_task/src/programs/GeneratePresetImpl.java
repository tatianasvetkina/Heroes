package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;

    private static final int START_X = 24;
    private static final int END_X   = 26;
    private static final int HEIGHT  = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {

        Army army = new Army();
        List<Unit> result = new ArrayList<>();

        if (unitList == null || unitList.isEmpty()) {
            army.setUnits(result);
            army.setPoints(0);
            return army;
        }

        Map<String, Integer> typeCount = new HashMap<>();
        for (Unit u : unitList) {
            typeCount.put(u.getUnitType(), 0);
        }

        unitList.sort((a, b) ->
                Double.compare(score(b), score(a)));

        int points = 0;

        int x = START_X;
        int y = 0;

        boolean added;

        do {
            added = false;

            for (Unit template : unitList) {
                String type = template.getUnitType();

                if (typeCount.get(type) >= MAX_UNITS_PER_TYPE)
                    continue;

                if (points + template.getCost() > maxPoints)
                    continue;

                Unit copy = cloneUnit(template);

                copy.setxCoordinate(x);
                copy.setyCoordinate(y);

                result.add(copy);
                typeCount.put(type, typeCount.get(type) + 1);
                points += template.getCost();
                added = true;

                // переходим к следующей клетке
                y++;
                if (y >= HEIGHT) {
                    y = 0;
                    x++;
                    if (x > END_X) {
                        x = START_X;
                    }
                }
            }
        } while (added);

        army.setUnits(result);
        army.setPoints(points);
        return army;
    }

    private double score(Unit u) {
        double atk = (double) u.getBaseAttack() / u.getCost();
        double hp  = (double) u.getHealth() / u.getCost();

        double s = 0.65 * atk + 0.35 * hp;


        if (u.getAttackType().toUpperCase().contains("RANGE")) {
            s *= 1.15;
        }


        return s;
    }

    private Unit cloneUnit(Unit u) {
        return new Unit(
                u.getName(),
                u.getUnitType(),
                u.getHealth(),
                u.getBaseAttack(),
                u.getCost(),
                u.getAttackType(),
                u.getAttackBonuses(),
                u.getDefenceBonuses(),
                0,
                0
        );
    }
}
