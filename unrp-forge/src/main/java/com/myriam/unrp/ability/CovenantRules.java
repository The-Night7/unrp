package com.myriam.unrp.ability;

/**
 * Covenant's tier rules, taken from the UnOrigin model (CovenantMath). The model reads tiers from
 * power_level (LEVEL_AT 25/50/70/90); the port's power_level is the effective level × 10, so the tier
 * boundaries are levels 2.5 / 5.0 / 7.0 / 9.0. Tier index: 0 Low, 1 Mid, 2 Elite, 3 High, 4 God.
 * All durations use server ticks (20 ticks per second).
 */
public final class CovenantRules {
    public static final long HOUR = 72_000, DAY = 24 * HOUR, WEEK = 7 * DAY;
    public static final double MID = 2.5, ELITE = 5.0, HIGH = 7.0, GOD = 9.0;
    /** Author clarification kept from the original port: Indemnity is untimed from level 5.0. */
    public static final double INDEMNITY_PERMANENT = 5.0;

    // CovenantMath tables, indexed by tier 0..4 (the model's tiers 1..5).
    static final int[] RADIUS = {10, 24, 48, 72, 100};
    static final int[] LAWS = {2, 5, 8, 10, 12};
    static final int[] BRANCHES = {0, 3, 3, 4, 5};
    static final int[] WIELDS = {0, 0, 1, 1, 2};
    /** Stat taken per clause, in tenths of a stat point. */
    static final int[] STAT_TAKE = {5, 8, 12, 16, 20};
    static final int[] FOOTING_TICKS = {200, 300, 400, 500, 600};
    static final int[] FREEDOM_TICKS = {0, 100, 160, 200, 240};
    static final int[] SIGHT_TICKS = {0, 0, 200, 300, 400};
    static final int[] ABILITY_TICKS = {0, 1200, 6000, 12000, 72000};
    /** A law's clauses can lower one stat by at most 3.0 in total (CovenantMath.STAT_FLOOR). */
    public static final int STAT_FLOOR_TENTHS = 30;
    /** Whereabouts stay known to the Sovereign for ten minutes (COORDS_TICKS). */
    public static final int COORDS_TICKS = 12_000;
    /** One collection per signer and law every five seconds (BREACH_GAP). */
    public static final int BREACH_GAP = 100;
    /** A new law starts counting three seconds after it is written (GRACE_TICKS). */
    public static final int GRACE_TICKS = 60;
    public static final int LAW_AURA = 20;
    public static final int CONSTITUTIONS = 5;

    private CovenantRules() {}
    public static int tier(double level) {
        return level < MID ? 0 : level < ELITE ? 1 : level < HIGH ? 2 : level < GOD ? 3 : 4;
    }
    private static int clamp(int tier) {
        return Math.max(0, Math.min(4, tier));
    }
    public static int radius(double level) {
        return RADIUS[tier(level)];
    }
    public static int radiusOfTier(int tier) {
        return RADIUS[clamp(tier)];
    }
    public static int lawCap(double level) {
        return LAWS[tier(level)];
    }
    public static int lawCapOfTier(int tier) {
        return LAWS[clamp(tier)];
    }
    public static int branchCap(double level) {
        return BRANCHES[tier(level)];
    }
    public static int branchCapOfTier(int tier) {
        return BRANCHES[clamp(tier)];
    }
    public static int wieldCap(double level) {
        return WIELDS[tier(level)];
    }
    /** Whole stat points taken per clause: the model's tenths rounded to the port's integer stats. */
    public static int statTake(int tier) {
        return Math.max(1, Math.round(STAT_TAKE[clamp(tier)] / 10f));
    }
    public static int statFloor() {
        return STAT_FLOOR_TENTHS / 10;
    }
    public static int footingTicks(int tier) {
        return FOOTING_TICKS[clamp(tier)];
    }
    public static int freedomTicks(int tier) {
        return FREEDOM_TICKS[clamp(tier)];
    }
    public static int sightTicks(int tier) {
        return SIGHT_TICKS[clamp(tier)];
    }
    /** A seized branch or whole power is held this long; half as long from a higher-level person. */
    public static int abilityTicks(int tier, boolean higher) {
        int ticks = ABILITY_TICKS[clamp(tier)];
        return Math.max(0, higher ? ticks / 2 : ticks);
    }
    public static boolean soulBurden(double level, long souls) {
        return level >= HIGH && level < GOD && souls > 10;
    }
    public static long indemnityExpiry(double level, long now) {
        return level >= INDEMNITY_PERMANENT ? Long.MAX_VALUE : now + 120;
    }
    /** Tier index from which a law penalty can be written (CovenantMath.PEN_TIER). */
    public static int penaltyTier(CovenantParse.Kind kind) {
        return switch (kind) {
            case STAT, MOVE, FOOTING, ITEM, WHEREABOUTS -> 0;
            case FREEDOM, BRANCH -> 1;
            case SENSE, SOUL -> 2;
            case MEMORY -> 3;
            case ABILITY, NONE -> 4;
            case LIFE -> Integer.MAX_VALUE;
        };
    }
    public static boolean allowedAtTier(int tier, CovenantParse.Kind kind) {
        return tier >= penaltyTier(kind);
    }
    public static boolean allowed(double level, CovenantParse.Kind kind) {
        return allowedAtTier(tier(level), kind);
    }
    /** Tier index from which an act can be forbidden (CovenantMath.ACT_TIER): holding a named item is High. */
    public static int actTier(CovenantParse.Viol viol) {
        return viol == CovenantParse.Viol.HOLD ? 3 : 0;
    }
    public static boolean branchAllowed(boolean previouslyOwned, boolean entireAbility,
        java.util.Set<Integer> leasedMoves, int requestedMove) {
        return previouslyOwned || entireAbility || leasedMoves.contains(requestedMove);
    }
    public static boolean retroactiveEligible(long now, long actionAt, boolean physicallyInsideAtTheTime) {
        return physicallyInsideAtTheTime && actionAt <= now && actionAt >= now - HOUR;
    }
    public static double minimum(String special) {
        if (special == null)
            return 0;
        return switch (special) {
            case "cv_fine", "cv_pact", "cv_endow", "cv_terms", "cv_arbitrate" -> MID;
            case "cv_foreclose", "cv_exile", "cv_proxy", "cv_appropriate", "cv_escrow" -> ELITE;
            case "cv_constitution", "cv_retroactive", "cv_forfeit", "cv_class_action", "cv_sovereign_pact",
                "cv_due", "cv_jurisdiction", "cv_message" ->
                GOD;
            case "cv_summon" -> HIGH;
            default -> 0;
        };
    }
}
