package lab4.model;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class PointStore {
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final List<Point> points = new CopyOnWriteArrayList<>();
    private volatile String lastClear;

    public void add(Point p) {
        points.add(p);
    }

    public boolean contains(Point p) {
        return points.contains(p);
    }

    public long total() {
        return points.size();
    }

    public long hits() {
        return points.stream().filter(Point::isHit).count();
    }

    public long misses() {
        return total() - hits();
    }

    public String getLastClear() {
        return lastClear;
    }

    public void clear() {
        points.clear();
        lastClear = LocalDateTime.now().format(TIME);
    }
}
