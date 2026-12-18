package com.myriam.unrp.ability;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class CovenantLawChoicesTest {
    @Test
    void choicesAreTheModelsFifteenActsAndPenalties() {
        assertEquals(List.of("Run", "Jump", "Strike", "Harm the Sovereign", "Use a power", "Break", "Place",
                         "Hold a weapon", "Open a container", "Kill", "Leave", "Speak", "Fly", "Eat", "Hold an item"),
            CovenantLawChoices.ACTIONS.stream().map(CovenantLawChoices.Action::label).toList());
        assertEquals(List.of("Power", "Speed", "Trick", "Recovery", "Defense", "Footing", "Weapon", "Held item",
                         "Whereabouts", "Freedom", "Ability", "Sight", "Soul", "Memory", "Forfeit"),
            CovenantLawChoices.PENALTIES.stream().map(CovenantLawChoices.Penalty::label).toList());
    }

    @Test
    void everyActAndPenaltyRoundTripsThroughTheServerParser() {
        for (var action : CovenantLawChoices.ACTIONS)
            for (var penalty : CovenantLawChoices.PENALTIES) {
                var text = CovenantLawChoices.text(action, List.of(penalty), "Golden Apple");
                var parsed = CovenantParse.law(text);
                assertNotNull(parsed, text);
                assertEquals(action.violation(), parsed.viol(), text);
                assertEquals(List.of(penalty.pen()), parsed.pens(), text);
                assertEquals(text, CovenantLawChoices.text(parsed), text);
            }
    }

    @Test
    void lawLineMatchesTheModel() {
        var run = CovenantLawChoices.ACTIONS.get(0);
        var speed = CovenantLawChoices.PENALTIES.get(1);
        var sight = CovenantLawChoices.PENALTIES.get(11);
        var soul = CovenantLawChoices.PENALTIES.get(12);
        // Same output as UnOrigin's CovenantMath.lawLine(0, "Diamond", {1, 11, -1}).
        assertEquals("No one may run. Penalty: their Speed and their sight.",
            CovenantLawChoices.text(run, List.of(speed, sight), null));
        assertEquals("No one may run. Penalty: their Speed, their sight and their soul.",
            CovenantLawChoices.text(run, List.of(speed, sight, soul), null));
        assertEquals("No one may hold that item.",
            CovenantLawChoices.actLine(CovenantLawChoices.ACTIONS.get(14), ""));
    }

    @Test
    void formChoicesFollowTheModelsPenaltyTiers() {
        assertEquals(9, CovenantLawChoices.available(1).size()); // Low
        assertEquals(11, CovenantLawChoices.available(2.5).size()); // Mid: + freedom, ability
        assertEquals(13, CovenantLawChoices.available(5).size()); // Elite: + sight, soul
        assertEquals(14, CovenantLawChoices.available(7).size()); // High: + memory
        assertEquals(15, CovenantLawChoices.available(9).size()); // God: + forfeit
        assertEquals(14, CovenantLawChoices.availableActions(6.9).size());
        assertEquals(15, CovenantLawChoices.availableActions(7).size());
    }

    @Test
    void registryDoesNotTreatArbitraryTextAsAnImplementedLaw() {
        assertNull(CovenantLawChoices.supportedLaw(
            "No running unless you give me your home and all your weapons. Penalty: Speed"));
        assertNull(CovenantLawChoices.supportedLaw("No one may run. Penalty: Speed"));
        assertNotNull(CovenantLawChoices.supportedLaw("No one may run. Penalty: their Speed and their sight."));
    }
}
