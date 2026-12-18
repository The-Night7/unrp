package com.myriam.unrp.ability;

import com.myriam.unrp.ability.CovenantParse.Kind;
import com.myriam.unrp.ability.CovenantParse.Pen;
import com.myriam.unrp.ability.CovenantParse.Viol;
import java.util.ArrayList;
import java.util.List;

/**
 * The law form's choices, copied from the UnOrigin model (CovenantMath ACT_NAMES / ACT_LINES /
 * PEN_NAMES / PEN_PHRASES). Each law is one act and up to three penalties.
 */
public final class CovenantLawChoices {
    public record Action(String label, String sentence, Viol violation) {}
    public record Penalty(String label, String clause, Pen pen) {
        public Kind kind() {
            return pen.kind();
        }
    }
    public static final List<Action> ACTIONS = List.of(
        new Action("Run", "No one may run.", Viol.SPRINT),
        new Action("Jump", "No one may jump.", Viol.JUMP),
        new Action("Strike", "No one may strike.", Viol.ATTACK),
        new Action("Harm the Sovereign", "No one may harm the Sovereign.", Viol.HARM),
        new Action("Use a power", "No one may use their power.", Viol.ABILITY),
        new Action("Break", "No one may break a block.", Viol.BREAK),
        new Action("Place", "No one may place a block.", Viol.PLACE),
        new Action("Hold a weapon", "No one may hold a weapon.", Viol.ARMED),
        new Action("Open a container", "No one may open a container.", Viol.OPEN),
        new Action("Kill", "No one may kill.", Viol.KILL),
        new Action("Leave", "No one may leave the Court.", Viol.LEAVE),
        new Action("Speak", "No one may speak.", Viol.SPEAK),
        new Action("Fly", "No one may fly.", Viol.FLY),
        new Action("Eat", "No one may eat.", Viol.EAT),
        new Action("Hold an item", "No one may hold ", Viol.HOLD));
    public static final List<Penalty> PENALTIES = List.of(
        new Penalty("Power", "their Power", new Pen(Kind.STAT, "0")),
        new Penalty("Speed", "their Speed", new Pen(Kind.STAT, "4")),
        new Penalty("Trick", "their Trick", new Pen(Kind.STAT, "3")),
        new Penalty("Recovery", "their Recovery", new Pen(Kind.STAT, "2")),
        new Penalty("Defense", "their Defense", new Pen(Kind.STAT, "1")),
        new Penalty("Footing", "their footing", new Pen(Kind.FOOTING, "")),
        new Penalty("Weapon", "their weapon", new Pen(Kind.ITEM, "weapon")),
        new Penalty("Held item", "what they hold", new Pen(Kind.ITEM, "held")),
        new Penalty("Whereabouts", "their whereabouts", new Pen(Kind.WHEREABOUTS, "")),
        new Penalty("Freedom", "their freedom", new Pen(Kind.FREEDOM, "")),
        new Penalty("Ability", "their ability", new Pen(Kind.BRANCH, "")),
        new Penalty("Sight", "their sight", new Pen(Kind.SENSE, "sight")),
        new Penalty("Soul", "their soul", new Pen(Kind.SOUL, "")),
        new Penalty("Memory", "a night's memory", new Pen(Kind.MEMORY, "")),
        new Penalty("Forfeit", "their whole power", new Pen(Kind.ABILITY, "")));
    private CovenantLawChoices() {}

    public static List<Penalty> available(double level) {
        return PENALTIES.stream().filter(p -> CovenantRules.allowed(level, p.kind())).toList();
    }
    public static List<Action> availableActions(double level) {
        int tier = CovenantRules.tier(level);
        return ACTIONS.stream().filter(a -> tier >= CovenantRules.actTier(a.violation())).toList();
    }
    public static Penalty of(Pen pen) {
        for (Penalty p : PENALTIES)
            if (p.pen().equals(pen))
                return p;
        return null;
    }
    public static Action of(Viol viol) {
        for (Action a : ACTIONS)
            if (a.violation() == viol)
                return a;
        return null;
    }

    /** "A", "A and B", "A, B and C" (CovenantMath.join). */
    public static String join(List<String> parts) {
        if (parts.isEmpty())
            return "";
        StringBuilder b = new StringBuilder(parts.get(0));
        for (int i = 1; i < parts.size(); i++) b.append(i == parts.size() - 1 ? " and " : ", ").append(parts.get(i));
        return b.toString();
    }
    public static String actLine(Action action, String itemName) {
        if (action.violation() != Viol.HOLD)
            return action.sentence();
        return action.sentence() + (itemName == null || itemName.isBlank() ? "that item" : itemName) + ".";
    }
    /** The model's lawLine: "No one may run. Penalty: their Speed and their sight." */
    public static String text(Action action, List<Penalty> penalties, String itemName) {
        List<String> phrases = new ArrayList<>();
        for (Penalty p : penalties) phrases.add(p.clause());
        String line = actLine(action, itemName);
        return phrases.isEmpty() ? line : line + " Penalty: " + join(phrases) + ".";
    }
    public static String text(Action action, Penalty penalty) {
        return text(action, List.of(penalty), null);
    }
    /** The canonical sentence of a parsed law, or null when a clause is outside the form's choices. */
    public static String text(CovenantParse.Law law) {
        Action action = of(law.viol());
        if (action == null || law.pens() == null)
            return null;
        List<Penalty> penalties = new ArrayList<>();
        for (Pen pen : law.pens()) {
            Penalty p = of(pen);
            if (p == null)
                return null;
            penalties.add(p);
        }
        return text(action, penalties, law.itemName());
    }
    /** A registry edit must be one of the form's laws, written exactly as the form writes it. */
    public static CovenantParse.Law supportedLaw(String text) {
        CovenantParse.Law law = CovenantParse.law(text);
        if (law == null)
            return null;
        String canonical = text(law);
        return canonical != null && canonical.equalsIgnoreCase(text.trim()) ? law : null;
    }
}
