package fr.jee.monitor_service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.jee.monitor_service.model.PhilosopherPossibleStatus;
import fr.jee.monitor_service.model.PhilosopherStatusUpdate;

@Component
public class ConsoleDashboard {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
            .withZone(ZoneId.systemDefault());
    private static final String ROW_FORMAT = "| %-18s | %-8s | %-12s |%n";
    private static final String SEPARATOR = "+" + "-".repeat(20) + "+" + "-".repeat(10) + "+" + "-".repeat(14) + "+";

    private final boolean clearScreen;

    public ConsoleDashboard(@Value("${monitor.dashboard.clear-screen:false}") boolean clearScreen) {
        this.clearScreen = clearScreen;
    }

    public synchronized void render(List<PhilosopherStatusUpdate> latestStatuses) {
        Map<String, PhilosopherStatusUpdate> byPhilosopher = new TreeMap<>();
        for (PhilosopherStatusUpdate update : latestStatuses) {
            byPhilosopher.merge(update.getPhilosopherId(), update,
                    (a, b) -> b.getChangeTime().isAfter(a.getChangeTime()) ? b : a);
        }

        Map<PhilosopherPossibleStatus, Integer> counts = new EnumMap<>(PhilosopherPossibleStatus.class);
        for (PhilosopherPossibleStatus status : PhilosopherPossibleStatus.values()) {
            counts.put(status, 0);
        }
        byPhilosopher.values().forEach(u -> counts.merge(u.getStatus(), 1, (a, b) -> a == null ? b : a + b));

        String nl = System.lineSeparator();
        StringBuilder out = new StringBuilder();
        if (clearScreen) {
            out.append("\033[H\033[2J");
        }
        out.append(nl);
        out.append("  DINER DES PHILOSOPHES - TABLEAU DE BORD").append(nl);
        out.append(SEPARATOR).append(nl);
        out.append(String.format(ROW_FORMAT, "PHILOSOPHE", "ETAT", "DEPUIS"));
        out.append(SEPARATOR).append(nl);
        for (PhilosopherStatusUpdate u : byPhilosopher.values()) {
            out.append(String.format(ROW_FORMAT,
                    u.getPhilosopherId(), u.getStatus(), TIME_FORMAT.format(u.getChangeTime())));
        }
        out.append(SEPARATOR).append(nl);
        out.append("  ")
                .append(counts.entrySet().stream()
                        .map(e -> e.getKey() + ": " + e.getValue())
                        .collect(Collectors.joining(" | ")))
                .append(nl);

        System.out.print(out.toString());
        System.out.flush();
    }
}
