package ru.socol.learning.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import ru.socol.learning.components.CityComponent;
import ru.socol.learning.components.QuarryComponent;
import ru.socol.learning.components.TransformComponent;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.Gdx;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Comparator;

/**
 * NavigationSystem: builds a simple graph of nodes (cities / quarries) and finds paths using A*.
 * Nodes are created from entities that have CityComponent or QuarryComponent and a TransformComponent.
 * Edges are created between nodes closer than maxConnectDistance. Edge cost equals euclidean distance.
 */
public class NavigationSystem extends EntitySystem {
    private Engine engine;
    private final float maxConnectDistance;

    private final List<Node> nodes = new ArrayList<>();

    public NavigationSystem(float maxConnectDistance) {
        this.maxConnectDistance = maxConnectDistance;
    }

    private static class Node {
        final int id;
        final String name;
        final Vector2 pos;
        Node(int id, String name, Vector2 pos) { this.id = id; this.name = name; this.pos = pos; }
    }

    @Override
    public void addedToEngine(Engine engine) {
        this.engine = engine;
        rebuildGraph();
    }

    public void rebuildGraph() {
        nodes.clear();
        if (engine == null) return;

        ImmutableArray<Entity> cities = engine.getEntitiesFor(Family.one(CityComponent.class, QuarryComponent.class).get());
        int idx = 0;
        for (int i = 0; i < cities.size(); i++) {
            Entity e = cities.get(i);
            TransformComponent t = e.getComponent(TransformComponent.class);
            String name = null;
            CityComponent cc = e.getComponent(CityComponent.class);
            QuarryComponent qc = e.getComponent(QuarryComponent.class);
            if (cc != null) name = cc.name;
            if (qc != null) name = qc.name;
            if (t == null) continue;
            Vector2 p = new Vector2(t.position.x + t.width * 0.5f, t.position.y + t.height * 0.5f);
            nodes.add(new Node(idx++, name != null ? name : ("node_" + idx), p));
        }
        Gdx.app.log("NavigationSystem", "Built graph with " + nodes.size() + " nodes (maxConnectDistance=" + maxConnectDistance + ")");
    }

    private int nearestNodeIndex(Vector2 worldPos) {
        if (nodes.isEmpty()) return -1;
        int best = -1;
        float bestD = Float.MAX_VALUE;
        for (int i = 0; i < nodes.size(); i++) {
            float d = nodes.get(i).pos.dst2(worldPos);
            if (d < bestD) { bestD = d; best = i; }
        }
        return best;
    }

    /**
     * Find a path from world 'from' to world 'to'. Returns list of world positions along nodes (including start and goal node positions), or null if none.
     */
    public List<Vector2> findPath(Vector2 from, Vector2 to) {
        if (nodes.size() == 0) return null;
        int start = nearestNodeIndex(from);
        int goal = nearestNodeIndex(to);
        if (start == -1 || goal == -1) return null;
        if (start == goal) {
            List<Vector2> res = new ArrayList<>();
            res.add(new Vector2(nodes.get(goal).pos));
            return res;
        }

        // A* on implicit graph: neighbors are nodes within maxConnectDistance
        final int N = nodes.size();
        float[] g = new float[N];
        int[] parent = new int[N];
        boolean[] closed = new boolean[N];
        for (int i = 0; i < N; i++) { g[i] = Float.MAX_VALUE; parent[i] = -1; closed[i] = false; }

        PriorityQueue<Integer> open = new PriorityQueue<>(Comparator.comparingDouble(i -> g[i] + heuristic(nodes.get(i).pos, nodes.get(goal).pos)));
        g[start] = 0f;
        open.add(start);

        while (!open.isEmpty()) {
            int current = open.poll();
            if (closed[current]) continue;
            if (current == goal) break;
            closed[current] = true;

            Node curN = nodes.get(current);
            for (int nb = 0; nb < N; nb++) {
                if (nb == current) continue;
                Node nbN = nodes.get(nb);
                float dist = curN.pos.dst(nbN.pos);
                if (dist > maxConnectDistance) continue;
                float tentative = g[current] + dist; // cost = distance
                if (tentative < g[nb]) {
                    g[nb] = tentative;
                    parent[nb] = current;
                    open.add(nb);
                }
            }
        }

        if (parent[goal] == -1) return null; // no path
        // reconstruct
        List<Vector2> rev = new ArrayList<>();
        int cur = goal;
        while (cur != -1) {
            rev.add(new Vector2(nodes.get(cur).pos));
            cur = parent[cur];
        }
        // reverse
        List<Vector2> path = new ArrayList<>();
        for (int i = rev.size() - 1; i >= 0; i--) path.add(rev.get(i));
        // optionally add final target exact position
        path.add(new Vector2(to));
        return path;
    }

    private float heuristic(Vector2 a, Vector2 b) {
        return a.dst(b);
    }
}
