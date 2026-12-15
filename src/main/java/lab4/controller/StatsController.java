package lab4.controller;

import lab4.model.PointStore;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StatsController {
    private final PointStore store;

    public StatsController(PointStore store) {
        this.store = store;
    }

    @GetMapping("/")
    public String stats(Model model) {
        model.addAttribute("total", store.total());
        model.addAttribute("hits", store.hits());
        model.addAttribute("misses", store.misses());
        model.addAttribute("lastClear", store.getLastClear());
        return "stats";
    }

    @PostMapping("/clear")
    public String clear() {
        store.clear();
        return "redirect:/";
    }
}
