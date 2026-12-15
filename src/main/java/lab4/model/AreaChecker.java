package lab4.model;

import java.math.BigDecimal;

public final class AreaChecker {
    private AreaChecker() { }

    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        double u = 7 * x.doubleValue() / r.doubleValue();
        double v = 6 * y.doubleValue() / r.doubleValue();
        if (Math.abs(u) > 7) return false;
        return lower(u) <= v && v <= upper(u);
    }

    static double upper(double u) {
        u = Math.abs(u);
        if (u <= 0.5) return 2.25;
        if (u <= 0.75) return 3 * u + 0.75;
        if (u <= 1) return 9 - 8 * u;
        if (u <= 3) {
            double s = 6 * Math.sqrt(10);
            return 1.5 - 0.5 * u + s / 7 - s / 14 * Math.sqrt(Math.max(0, 4 - (u - 1) * (u - 1)));
        }
        return ellipse(u);
    }

    static double lower(double u) {
        u = Math.abs(u);
        if (u <= 4) {
            double wave = Math.abs(u - 2) - 1;
            return u / 2 - (3 * Math.sqrt(33) - 7) / 112 * u * u - 3 + Math.sqrt(Math.max(0, 1 - wave * wave));
        }
        return -ellipse(u);
    }

    private static double ellipse(double u) {
        return 3 * Math.sqrt(Math.max(0, 1 - u * u / 49));
    }
}
