package com.myriam.unrp.ability;

import static com.myriam.unrp.ability.CovenantParse.Kind.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CovenantRulesTest {
    @Test
    void tierBoundariesFollowTheModelsPowerLevel() {
        // UnOrigin LEVEL_AT 25/50/70/90 on power_level, which the port writes as level × 10.
        assertEquals(0, CovenantRules.tier(2.4));
        assertEquals(1, CovenantRules.tier(2.5));
        assertEquals(2, CovenantRules.tier(5.0));
        assertEquals(3, CovenantRules.tier(7.0));
        assertEquals(4, CovenantRules.tier(9.0));
    }
    @Test
    void courtTablesMatchCovenantMath() {
        assertEquals(10, CovenantRules.radius(1));
        assertEquals(24, CovenantRules.radius(2.5));
        assertEquals(48, CovenantRules.radius(5));
        assertEquals(72, CovenantRules.radius(7));
        assertEquals(100, CovenantRules.radius(10));
        assertEquals(2, CovenantRules.lawCap(1));
        assertEquals(5, CovenantRules.lawCap(2.5));
        assertEquals(8, CovenantRules.lawCap(5));
        assertEquals(10, CovenantRules.lawCap(7));
        assertEquals(12, CovenantRules.lawCap(9));
        assertEquals(3, CovenantRules.branchCap(2.5));
        assertEquals(5, CovenantRules.branchCap(9));
        assertEquals(1, CovenantRules.wieldCap(5));
        assertEquals(2, CovenantRules.wieldCap(9));
    }
    @Test
    void penaltyTiersMatchPenTier() {
        for (var kind : new CovenantParse.Kind[] {STAT, FOOTING, ITEM, WHEREABOUTS})
            assertTrue(CovenantRules.allowed(1, kind), kind.name());
        assertFalse(CovenantRules.allowed(2.4, FREEDOM));
        assertTrue(CovenantRules.allowed(2.5, FREEDOM));
        assertTrue(CovenantRules.allowed(2.5, BRANCH));
        assertFalse(CovenantRules.allowed(4.9, SENSE));
        assertTrue(CovenantRules.allowed(5, SOUL));
        assertFalse(CovenantRules.allowed(6.9, MEMORY));
        assertTrue(CovenantRules.allowed(7, MEMORY));
        assertFalse(CovenantRules.allowed(8.9, ABILITY));
        assertTrue(CovenantRules.allowed(9, ABILITY));
        assertEquals(3, CovenantRules.actTier(CovenantParse.Viol.HOLD));
    }
    @Test
    void penaltyAmountsAndDurationsMatchCovenantMath() {
        // 0.5 / 0.8 / 1.2 / 1.6 / 2.0 rounded to whole stat points; at most 3.0 taken from one stat.
        assertArrayEquals(new int[] {1, 1, 1, 2, 2},
            java.util.stream.IntStream.range(0, 5).map(CovenantRules::statTake).toArray());
        assertEquals(3, CovenantRules.statFloor());
        assertEquals(200, CovenantRules.footingTicks(0));
        assertEquals(600, CovenantRules.footingTicks(4));
        assertEquals(0, CovenantRules.freedomTicks(0));
        assertEquals(240, CovenantRules.freedomTicks(4));
        assertEquals(0, CovenantRules.sightTicks(1));
        assertEquals(400, CovenantRules.sightTicks(4));
        assertEquals(1200, CovenantRules.abilityTicks(1, false));
        assertEquals(72000, CovenantRules.abilityTicks(4, false));
        assertEquals(3000, CovenantRules.abilityTicks(2, true));
        assertEquals(100, CovenantRules.BREACH_GAP);
        assertEquals(60, CovenantRules.GRACE_TICKS);
        assertEquals(20, CovenantRules.LAW_AURA);
    }
    @Test
    void indemnityBecomesPermanentAtFiveRatherThanAtGodTier() {
        assertEquals(1120, CovenantRules.indemnityExpiry(4.9, 1000));
        assertEquals(Long.MAX_VALUE, CovenantRules.indemnityExpiry(5, 1000));
    }
    @Test
    void godTierRemovesSoulConsequences() {
        assertFalse(CovenantRules.soulBurden(7, 10));
        assertTrue(CovenantRules.soulBurden(7, 11));
        assertFalse(CovenantRules.soulBurden(9, 11));
    }
    @Test
    void movesUnlockAtTheModelsTiers() {
        assertEquals(20L * 60 * 60, CovenantRules.HOUR);
        assertEquals(24 * CovenantRules.HOUR, CovenantRules.DAY);
        assertEquals(7 * CovenantRules.DAY, CovenantRules.WEEK);
        assertEquals(9, CovenantRules.minimum("cv_constitution"));
        assertEquals(9, CovenantRules.minimum("cv_retroactive"));
        assertEquals(2.5, CovenantRules.minimum("cv_pact"));
        assertEquals(2.5, CovenantRules.minimum("cv_terms"));
        assertEquals(2.5, CovenantRules.minimum("cv_arbitrate"));
        assertEquals(5, CovenantRules.minimum("cv_escrow"));
        assertEquals(5, CovenantRules.minimum("cv_proxy"));
    }
    @Test
    void retroactiveLawsNeverReachOutsideTheCourtOrPastOneHour() {
        long now = 100000;
        assertTrue(CovenantRules.retroactiveEligible(now, now - CovenantRules.HOUR, true));
        assertFalse(CovenantRules.retroactiveEligible(now, now - CovenantRules.HOUR - 1, true));
        assertFalse(CovenantRules.retroactiveEligible(now, now - 1, false));
        assertFalse(CovenantRules.retroactiveEligible(now, now + 1, true));
    }
}
