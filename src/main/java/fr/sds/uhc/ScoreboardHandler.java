package fr.sds.uhc;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Sidebar personnelle de chaque joueur, mise à jour sans clignotement. */
public class ScoreboardHandler {

    private static final String OBJECTIVE = "sds";
    private final Map<UUID, Scoreboard> boards = new HashMap<UUID, Scoreboard>();
    private final Map<UUID, List<String>> lines = new HashMap<UUID, List<String>>();

    public void update(Player p, List<String> newLines) {
        UUID id = p.getUniqueId();
        Scoreboard sb = boards.get(id);
        if (sb == null) {
            sb = Bukkit.getScoreboardManager().getNewScoreboard();
            Objective o = sb.registerNewObjective(OBJECTIVE, "dummy");
            o.setDisplayName("§6§lSEVEN DEADLY SINS");
            o.setDisplaySlot(DisplaySlot.SIDEBAR);
            boards.put(id, sb);
        }
        if (p.getScoreboard() != sb) {
            p.setScoreboard(sb);
        }
        Objective o = sb.getObjective(OBJECTIVE);
        List<String> old = lines.containsKey(id) ? lines.get(id) : Collections.<String>emptyList();
        List<String> clean = new ArrayList<String>();
        for (String s : newLines) {
            clean.add(s.length() > 40 ? s.substring(0, 40) : s);
        }
        for (String s : old) {
            if (!clean.contains(s)) {
                sb.resetScores(s);
            }
        }
        int score = clean.size();
        for (String s : clean) {
            o.getScore(s).setScore(score--);
        }
        lines.put(id, clean);
    }

    public void clear(Player p) {
        p.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        boards.remove(p.getUniqueId());
        lines.remove(p.getUniqueId());
    }
}
