package lab4.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class PointValidator {
    public static final List<String> X_VALUES = List.of("-5", "-4", "-3", "-2", "-1", "0", "1", "2", "3");
    public static final List<String> R_VALUES = List.of("1", "1.5", "2", "2.5", "3");

    private static final String NUMBER = "-?\\d+(\\.\\d+)?";
    private static final int MAX_LENGTH = 30;
    private static final BigDecimal X_MIN = new BigDecimal("-5");
    private static final BigDecimal X_MAX = new BigDecimal("3");
    private static final BigDecimal Y_MIN = new BigDecimal("-3");
    private static final BigDecimal Y_MAX = new BigDecimal("5");

    private PointValidator() { }

    public record Query(BigDecimal x, BigDecimal y, BigDecimal r) { }

    public static Query validate(Map<String, String[]> params) throws ValidationException {
        List<String> errors = new ArrayList<>();

        BigDecimal x = null;
        String xs = single(params, "x");
        if (xs == null) {
            errors.add("Выберите одно значение X.");
        } else if ((x = parse(xs)) == null) {
            errors.add("X должно быть числом.");
        } else if (x.compareTo(X_MIN) < 0 || x.compareTo(X_MAX) > 0) {
            errors.add("X должно быть в отрезке [-5; 3].");
        }

        BigDecimal y = null;
        String ys = single(params, "y");
        if (ys == null) {
            errors.add("Введите одно значение Y.");
        } else if ((y = parse(ys)) == null) {
            errors.add("Y должно быть числом, например 1.5.");
        } else if (y.compareTo(Y_MIN) <= 0 || y.compareTo(Y_MAX) >= 0) {
            errors.add("Y должно быть строго между -3 и 5.");
        }

        String rs = single(params, "r");
        if (rs == null) {
            errors.add("Выберите один радиус R.");
        } else if (!R_VALUES.contains(rs)) {
            errors.add("R должно быть одним из: 1, 1.5, 2, 2.5, 3.");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        return new Query(x, y, new BigDecimal(rs));
    }

    private static String single(Map<String, String[]> params, String name) {
        String[] values = params.get(name);
        if (values == null || values.length != 1 || values[0].isBlank()) return null;
        return values[0].trim();
    }

    private static BigDecimal parse(String s) {
        s = s.trim().replace(',', '.');
        if (s.length() > MAX_LENGTH || !s.matches(NUMBER)) return null;
        return new BigDecimal(s);
    }
}
