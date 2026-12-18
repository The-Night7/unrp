package com.myriam.unrp.ability;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Parses Covenant laws without any Minecraft dependency. The law grammar follows the UnOrigin model
 * (CovenantMath): "No one may run. Penalty: their Speed and their sight." One forbidden act, then up to
 * three penalty clauses. Pacts and tribute keep their own clause grammar ({@link #pen}).
 */
public final class CovenantParse {
    private CovenantParse() {}

    /** The fifteen forbidden acts, in the model's order (CovenantMath.A_RUN .. A_HOLD). */
    public enum Viol { SPRINT, JUMP, ATTACK, HARM, ABILITY, BREAK, PLACE, ARMED, OPEN, KILL, LEAVE, SPEAK, FLY, EAT, HOLD }

    public enum Kind { STAT, MOVE, BRANCH, SENSE, MEMORY, SOUL, LIFE, ABILITY, NONE, FOOTING, ITEM, WHEREABOUTS, FREEDOM }

    /** Most penalty clauses one law can carry (CovenantMath.PER_LAW). */
    public static final int PER_LAW = 3;

    /**
     * key: STAT = "0".."4" (Power, Defense, Recovery, Trick, Speed); MOVE = sprint|jump|walk; SENSE =
     * sight|hearing|touch; ITEM = weapon|held; otherwise empty.
     */
    public record Pen(Kind kind, String key) {
        public String label() {
            return switch (kind) {
                case STAT ->
                    "stat "
                        + new String[] {
                            "Power", "Defense", "Recovery", "Trick", "Speed"}[Integer.parseInt(key)];
                case MOVE ->
                    "movement ("
                        + (key.equals("sprint")      ? "sprint"
                                : key.equals("jump") ? "jump"
                                                     : "walk")
                        + ")";
                case BRANCH -> "ability branch";
                case SENSE ->
                    "sense ("
                        + (key.equals("sight")          ? "sight"
                                : key.equals("hearing") ? "hearing"
                                                        : "touch")
                        + ")";
                case MEMORY -> "a night's memory";
                case SOUL -> "soul";
                case LIFE -> "life";
                case ABILITY -> "whole power";
                case NONE -> "no consideration";
                case FOOTING -> "footing";
                case ITEM -> key.equals("weapon") ? "weapon" : "held item";
                case WHEREABOUTS -> "whereabouts";
                case FREEDOM -> "freedom";
            };
        }
    }

    /**
     * One forbidden act and up to three penalty clauses. For {@link Viol#HOLD}, {@code item} is the
     * registry id of the forbidden item and {@code itemName} the name written in the law.
     */
    public record Law(Viol viol, List<Pen> pens, String item, String itemName) {
        public Law {
            pens = pens == null ? null : List.copyOf(pens);
        }
        public Law(Viol viol, List<Pen> pens) {
            this(viol, pens, null, null);
        }
        public Law withItem(String id, String name) {
            return new Law(viol, pens, id, name);
        }
    }

    public enum Term { WEAPONS, ARMOR, ELYTRA, PEARLS, ALL }

    public static String norm(String s) {
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.toLowerCase(Locale.ROOT).replace('’', '\'');
    }

    private static boolean has(String s, String... keys) {
        for (String k : keys)
            if (s.contains(k))
                return true;
        return false;
    }

    /** Split the trigger and penalty at the first marker; the right clause is empty when absent. */
    public static String[] split(String text) {
        String n = norm(text);
        int cut = -1;
        for (String m : new String[] {"penalty", "punishment", "|", "->", "=>"}) {
            int i = n.indexOf(m);
            if (i >= 0 && (cut < 0 || i < cut))
                cut = i;
        }
        if (cut < 0)
            return new String[] {n, ""};
        return new String[] {n.substring(0, cut), n.substring(cut)};
    }

    public static Viol viol(String left) {
        String s = norm(left);
        if (s.contains("sovereign") && has(s, "harm", "hurt", "attack", "strike", "hit", "wound"))
            return Viol.HARM;
        if (has(s, "weapon", "armed"))
            return Viol.ARMED;
        if (s.matches(".*\\b(hold|holding|carry|carrying)\\b.*"))
            return Viol.HOLD;
        if (s.matches(".*\\b(kill|killing|murder|slay)\\b.*"))
            return Viol.KILL;
        if (has(s, "container", "chest") || s.matches(".*\\b(open|opening)\\b.*"))
            return Viol.OPEN;
        if (s.matches(".*\\b(eat|eating|food)\\b.*"))
            return Viol.EAT;
        if (has(s, "sprint", "run"))
            return Viol.SPRINT;
        if (has(s, "jump"))
            return Viol.JUMP;
        if (has(s, "ability", "power", "magic", "cast"))
            return Viol.ABILITY;
        if (has(s, "attack", "fight", "hit", "strike", "violen", "combat", "harm"))
            return Viol.ATTACK;
        if (has(s, "speak", "talk", "silence", "chat", "voice") || s.matches(".*\\b(lie|lies|lying)\\b.*"))
            return Viol.SPEAK;
        if (has(s, "fly", "flight"))
            return Viol.FLY;
        if (has(s, "break", "mine", "dig", "destroy"))
            return Viol.BREAK;
        if (has(s, "place", "build"))
            return Viol.PLACE;
        if (has(s, "leav", "exit", "flee", "escape", "depart"))
            return Viol.LEAVE;
        return null;
    }

    /** One law penalty clause: only the model's fifteen penalties are recognised. */
    public static Pen lawPen(String clause) {
        String s = norm(clause).replaceAll("^\\s*(penalty|punishment)\\s*:?", "").trim();
        if (s.isEmpty())
            return null;
        if (has(s, "whole ability", "entire ability", "whole power", "entire power", "forfeit"))
            return new Pen(Kind.ABILITY, "");
        if (has(s, "branch"))
            return new Pen(Kind.BRANCH, branchKey(s));
        if (s.matches(".*\\b(soul)\\b.*"))
            return new Pen(Kind.SOUL, "");
        if (has(s, "memor", "night", "recollection"))
            return new Pen(Kind.MEMORY, "");
        if (has(s, "whereabout", "location"))
            return new Pen(Kind.WHEREABOUTS, "");
        if (has(s, "freedom"))
            return new Pen(Kind.FREEDOM, "");
        if (has(s, "footing"))
            return new Pen(Kind.FOOTING, "");
        if (has(s, "weapon"))
            return new Pen(Kind.ITEM, "weapon");
        if (has(s, "what they hold", "held item", "in hand") || s.matches(".*\\b(hold|held)\\b.*"))
            return new Pen(Kind.ITEM, "held");
        if (has(s, "ability"))
            return new Pen(Kind.BRANCH, "");
        if (has(s, "sight", "vision", "eyes", "blind"))
            return new Pen(Kind.SENSE, "sight");
        if (has(s, "recover", "regen"))
            return new Pen(Kind.STAT, "2");
        if (has(s, "defen"))
            return new Pen(Kind.STAT, "1");
        if (has(s, "trick", "cunning"))
            return new Pen(Kind.STAT, "3");
        if (has(s, "speed", "swift"))
            return new Pen(Kind.STAT, "4");
        if (has(s, "power", "strength", "force"))
            return new Pen(Kind.STAT, "0");
        return null;
    }

    /**
     * The penalty clauses of a law, deduplicated and capped at {@link #PER_LAW} like the model's
     * cleanPenalties. Returns null when any clause is unrecognised.
     */
    public static List<Pen> lawPens(String right) {
        String s = norm(right).replaceAll("^\\s*(penalty|punishment)\\s*:?", "").trim();
        if (s.isEmpty())
            return null;
        List<Pen> out = new ArrayList<>();
        for (String clause : s.split(",|\\band\\b|&|\\+")) {
            String c = clause.replaceAll("[.!;]+\\s*$", "").trim();
            if (c.isEmpty())
                continue;
            Pen p = lawPen(c);
            if (p == null)
                return null;
            if (!out.contains(p) && out.size() < PER_LAW)
                out.add(p);
        }
        return out.isEmpty() ? null : out;
    }

    /** Pact and tribute clauses keep the original clause vocabulary. */
    public static Pen pen(String right) {
        String s = norm(right);
        if (s.isEmpty())
            return null;
        if (has(s, "whole ability", "entire ability", "whole power", "entire power", "total forfeit"))
            return new Pen(Kind.ABILITY, "");
        if (has(s, "nothing", "no consideration"))
            return new Pen(Kind.NONE, "");
        if (has(s, "branch"))
            return new Pen(Kind.BRANCH, branchKey(s));
        if (s.matches(".*\\b(soul)\\b.*"))
            return new Pen(Kind.SOUL, "");
        if (has(s, "memor", "recollection", "night"))
            return new Pen(Kind.MEMORY, "");
        if (has(s, "ability"))
            return new Pen(Kind.BRANCH, "");
        if (has(s, "hearing", "sound", "audition"))
            return new Pen(Kind.SENSE, "hearing");
        if (has(s, "sight", "vision", "eyes"))
            return new Pen(Kind.SENSE, "sight");
        if (has(s, "touch", "feeling"))
            return new Pen(Kind.SENSE, "touch");
        if (has(s, "jump"))
            return new Pen(Kind.MOVE, "jump");
        if (has(s, "sprint", "running"))
            return new Pen(Kind.MOVE, "sprint");
        if (has(s, "movement", "walk", "legs"))
            return new Pen(Kind.MOVE, "walk");
        if (has(s, "recover", "regen"))
            return new Pen(Kind.STAT, "2");
        if (has(s, "defen", "defense"))
            return new Pen(Kind.STAT, "1");
        if (has(s, "trick", "cunning"))
            return new Pen(Kind.STAT, "3");
        if (has(s, "speed", "swift"))
            return new Pen(Kind.STAT, "4");
        if (has(s, "power", "strength", "force"))
            return new Pen(Kind.STAT, "0");
        if (has(s, "life"))
            return new Pen(Kind.LIFE, "");
        return null;
    }

    private static String branchKey(String text) {
        int at = text.indexOf("branch");
        String after = text.substring(at).replaceFirst("^branch", "").trim();
        String value = after.isBlank() ? text.substring(0, at) : after;
        return value
            .replaceAll("\\b(penalty|punishment|their|your|his|her|the|a|an|ability|power|of|i|give)\\b", " ")
            .replaceAll("[^a-z0-9 _-]", " ")
            .trim()
            .replaceAll("\\s+", " ");
    }

    private static final java.util.regex.Pattern HELD = java.util.regex.Pattern.compile(
        "(?i)\\b(?:hold|holding|carry|carrying)\\s+(.*?)\\s*(?:[.!;:|]|->|=>|\\bpenalty\\b|\\bpunishment\\b|$)");

    /** The item name written after "hold" in a {@link Viol#HOLD} law, or "" when none is given. */
    public static String heldItemName(String text) {
        var m = HELD.matcher(text == null ? "" : text);
        return m.find() ? m.group(1).replaceAll("(?i)^(a|an|the)\\s+", "").trim() : "";
    }

    /** Return a complete law, or null if its act or any penalty clause is unsupported. */
    public static Law law(String text) {
        String[] lr = split(text);
        Viol v = viol(lr[0]);
        List<Pen> p = lawPens(lr[1]);
        if (v == null || p == null)
            return null;
        Law law = new Law(v, p);
        return v == Viol.HOLD ? law.withItem(null, heldItemName(text)) : law;
    }

    public static Set<Term> terms(String text) {
        String s = norm(text);
        Set<Term> out = EnumSet.noneOf(Term.class);
        if (has(s, "everything", "all item", "inventory"))
            out.add(Term.ALL);
        if (has(s, "weapon", "sword"))
            out.add(Term.WEAPONS);
        if (has(s, "armor", "armour"))
            out.add(Term.ARMOR);
        if (has(s, "elytra", "wings"))
            out.add(Term.ELYTRA);
        if (has(s, "pearl"))
            out.add(Term.PEARLS);
        return out;
    }

    /** Parse "X for Y" into two penalties, or return null when unsupported. */
    public static Pen[] pact(String text) {
        String s = norm(text);
        int i = -1, len = 0;
        for (String sep : new String[] {" for ", " against "}) {
            int k = s.indexOf(sep);
            if (k >= 0) {
                i = k;
                len = sep.length();
                break;
            }
        }
        if (i < 0)
            return null;
        Pen a = pen(s.substring(0, i)), b = pen(s.substring(i + len));
        return a == null || b == null ? null : new Pen[] {a, b};
    }
}
