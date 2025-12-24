package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int FIELD_WIDTH = 27;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit,
                                    Unit targetUnit,
                                    List<Unit> existingUnitList) {

        Edge start = new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        Edge target = new Edge(targetUnit.getxCoordinate(), targetUnit.getyCoordinate());

        Queue<Edge> queue = new ArrayDeque<>();
        List<Edge> visited = new ArrayList<>();
        List<Edge> parentKeys = new ArrayList<>();
        List<Edge> parentValues = new ArrayList<>();

        queue.add(start);
        visited.add(start);

        int[][] directions = {
                { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 },
                { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 }
        };

        while (!queue.isEmpty()) {
            Edge current = queue.poll();

            if (current.getX() == target.getX() && current.getY() == target.getY()) {
                return buildPath(parentKeys, parentValues, start, target);
            }

            for (int[] d : directions) {
                Edge next = new Edge(current.getX() + d[0], current.getY() + d[1]);

                if (isVisited(visited, next)) continue;
                if (!isValid(next, target, existingUnitList)) continue;

                visited.add(next);
                parentKeys.add(next);
                parentValues.add(current);
                queue.add(next);
            }
        }

        return Collections.emptyList();
    }

    private boolean isVisited(List<Edge> visited, Edge edge) {
        for (Edge e : visited) {
            if (e.getX() == edge.getX() && e.getY() == edge.getY()) return true;
        }
        return false;
    }

    private boolean isValid(Edge edge, Edge target, List<Unit> units) {
        if (edge.getX() < 0 || edge.getY() < 0 ||
                edge.getX() >= FIELD_WIDTH ||
                edge.getY() >= FIELD_HEIGHT) {
            return false;
        }

        if (edge.getX() == target.getX() && edge.getY() == target.getY()) return true;

        for (Unit u : units) {
            if (!u.isAlive()) continue;
            if (u.getxCoordinate() == edge.getX() && u.getyCoordinate() == edge.getY()) {
                return false;
            }
        }
        return true;
    }

    private List<Edge> buildPath(List<Edge> keys, List<Edge> values, Edge start, Edge target) {
        List<Edge> path = new ArrayList<>();
        Edge cur = target;

        while (true) {
            path.add(cur);
            if (cur.getX() == start.getX() && cur.getY() == start.getY()) break;

            int index = -1;
            for (int i = 0; i < keys.size(); i++) {
                if (keys.get(i).getX() == cur.getX() && keys.get(i).getY() == cur.getY()) {
                    index = i;
                    break;
                }
            }

            if (index == -1) break;
            cur = values.get(index);
        }

        Collections.reverse(path);
        return path;
    }
}
