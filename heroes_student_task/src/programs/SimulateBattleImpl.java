package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    public SimulateBattleImpl() {
        this.printBattleLog = (attacker, target) -> {};
    }

    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerUnits = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerUnits = new ArrayList<>(computerArmy.getUnits());

        System.out.println("Игрок: " + playerUnits.size() + " юнитов.");
        System.out.println("Компьютер: " + computerUnits.size() + " юнитов.");

        while (hasAliveUnits(playerUnits) && hasAliveUnits(computerUnits)) {

            List<Unit> roundUnits = new ArrayList<>();
            for (Unit u : playerUnits) if (u.isAlive()) roundUnits.add(u);
            for (Unit u : computerUnits) if (u.isAlive()) roundUnits.add(u);

            roundUnits.sort(Comparator.comparingInt(this::getEffectiveAttack).reversed());

            for (int i = 0; i < roundUnits.size(); i++) {
                Unit attacker = roundUnits.get(i);
                if (!attacker.isAlive()) continue; // пропускаем умерших

                Unit target = attacker.getProgram().attack();

                if (target != null && target.isAlive()) {
                    printBattleLog.printBattleLog(attacker, target);

                    int damage = getEffectiveAttack(attacker);
                    target.setHealth(target.getHealth() - damage);

                    if (target.getHealth() <= 0) {
                        target.setAlive(false);
                        int targetIndex = roundUnits.indexOf(target);
                        if (targetIndex > i) {
                            roundUnits.remove(targetIndex);
                        }
                    }
                }

                Thread.sleep(100); // 0.1 сек — можно настроить
            }

            playerUnits.removeIf(u -> !u.isAlive());
            computerUnits.removeIf(u -> !u.isAlive());
        }

        if (hasAliveUnits(playerUnits)) {
            System.out.println("Игрок победил!");
        } else {
            System.out.println("Компьютер победил!");
        }
    }

    private boolean hasAliveUnits(List<Unit> units) {
        for (Unit u : units) if (u.isAlive()) return true;
        return false;
    }

    private int getEffectiveAttack(Unit unit) {
        int attack = unit.getBaseAttack();
        if (unit.getAttackBonuses() != null) {
            for (Double bonus : unit.getAttackBonuses().values()) {
                attack += bonus;
            }
        }
        return attack;
    }
}
