package lab4.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lab4.model.AreaChecker;
import lab4.model.Point;
import lab4.model.PointStore;
import lab4.model.PointValidator;
import lab4.model.ValidationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Controller
public class CheckController {
    private static final String SESSION_KEY = "results";

    private final PointStore store;

    public CheckController(PointStore store) {
        this.store = store;
    }

    @GetMapping("/check")
    public String page(HttpSession session, Model model) {
        List<Point> results = results(session);

        results.removeIf(p -> !store.contains(p));

        model.addAttribute("results", results);
        model.addAttribute("xValues", PointValidator.X_VALUES);
        model.addAttribute("rValues", PointValidator.R_VALUES);
        model.addAttribute("lastR", results.isEmpty() ? "" : results.get(results.size() - 1).getR());
        return "check";
    }

    @PostMapping("/check")
    public String check(HttpServletRequest request, HttpSession session, RedirectAttributes redirect) {
        long start = System.nanoTime();
        try {
            PointValidator.Query q = PointValidator.validate(request.getParameterMap());
            boolean hit = AreaChecker.isHit(q.x(), q.y(), q.r());
            long execMicros = (System.nanoTime() - start) / 1000;

            Point p = new Point(q.x().toPlainString(), q.y().toPlainString(), q.r().toPlainString(),
                    hit, LocalDateTime.now().format(PointStore.TIME), execMicros);
            store.add(p);
            results(session).add(p);
            redirect.addFlashAttribute("last", p);
        } catch (ValidationException e) {
            redirect.addFlashAttribute("errors", e.getErrors());
        }
        return "redirect:/check";
    }

    @SuppressWarnings("unchecked")
    private static List<Point> results(HttpSession session) {
        List<Point> results = (List<Point>) session.getAttribute(SESSION_KEY);
        if (results == null) {
            results = new CopyOnWriteArrayList<>();
            session.setAttribute(SESSION_KEY, results);
        }
        return results;
    }
}
