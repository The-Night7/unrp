package com.myriam.unrp.ability;

import static org.junit.jupiter.api.Assertions.*;

import com.myriam.unrp.ability.CovenantParse.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class CovenantParseTest {
    @Test
    void modelLawWithSeveralPenalties() {
        Law l = CovenantParse.law("No one may run. Penalty: their Speed and their sight.");
        assertEquals(Viol.SPRINT, l.viol());
        assertEquals(List.of(new Pen(Kind.STAT, "4"), new Pen(Kind.SENSE, "sight")), l.pens());
    }

    @Test
    void penaltiesAreDeduplicatedAndCappedAtThree() {
        Law l = CovenantParse.law(
            "No one may jump. Penalty: their Power, their Power, their footing, their freedom and their soul.");
        assertEquals(List.of(new Pen(Kind.STAT, "0"), new Pen(Kind.FOOTING, ""), new Pen(Kind.FREEDOM, "")),
            l.pens());
    }

    @Test
    void everyModelPenaltyPhraseIsRead() {
        assertEquals(new Pen(Kind.ITEM, "weapon"), CovenantParse.lawPen("their weapon"));
        assertEquals(new Pen(Kind.ITEM, "held"), CovenantParse.lawPen("what they hold"));
        assertEquals(new Pen(Kind.WHEREABOUTS, ""), CovenantParse.lawPen("their whereabouts"));
        assertEquals(new Pen(Kind.BRANCH, ""), CovenantParse.lawPen("their ability"));
        assertEquals(new Pen(Kind.MEMORY, ""), CovenantParse.lawPen("a night’s memory"));
        assertEquals(new Pen(Kind.ABILITY, ""), CovenantParse.lawPen("their whole power"));
        assertEquals(new Pen(Kind.STAT, "0"), CovenantParse.lawPen("their Power"));
        assertEquals("fire", CovenantParse.lawPen("branch fire").key());
    }

    @Test
    void penaltiesOutsideTheModelAreRejected() {
        assertNull(CovenantParse.law("No one may run. Penalty: their hearing"));
        assertNull(CovenantParse.law("No one may run. Penalty: their Speed and their jump"));
        assertNull(CovenantParse.law("Be kind"));
        assertNull(CovenantParse.law("No one may run"));
    }

    @Test
    void modelActsAreDistinguished() {
        assertEquals(Viol.HARM, CovenantParse.viol("No one may harm the Sovereign."));
        assertEquals(Viol.ATTACK, CovenantParse.viol("No one may strike."));
        assertEquals(Viol.ARMED, CovenantParse.viol("No one may hold a weapon."));
        assertEquals(Viol.OPEN, CovenantParse.viol("No one may open a container."));
        assertEquals(Viol.KILL, CovenantParse.viol("No one may kill."));
        assertEquals(Viol.EAT, CovenantParse.viol("No one may eat."));
        assertEquals(Viol.LEAVE, CovenantParse.viol("No one may leave the Court."));
        assertEquals(Viol.ABILITY, CovenantParse.viol("No one may use their power."));
        assertEquals(Viol.HOLD, CovenantParse.viol("No one may hold Diamond Sword."));
        assertNull(CovenantParse.viol("No one may crouch."));
    }

    @Test
    void holdLawKeepsTheWrittenItemName() {
        Law l = CovenantParse.law("No one may hold Golden Apple. Penalty: their Defense.");
        assertEquals(Viol.HOLD, l.viol());
        assertEquals("Golden Apple", l.itemName());
        assertEquals("that item", CovenantParse.heldItemName("No one may hold that item. Penalty: their Trick."));
    }

    @Test
    void entryTerms() {
        var t = CovenantParse.terms("Whoever enters gives up their weapons and armor");
        assertTrue(t.contains(Term.WEAPONS) && t.contains(Term.ARMOR) && !t.contains(Term.ALL));
        assertTrue(CovenantParse.terms("everything in the inventory").contains(Term.ALL));
    }

    @Test
    void pactClausesKeepTheirOwnVocabulary() {
        Pen[] p = CovenantParse.pact("my life for your branch");
        assertEquals(Kind.LIFE, p[0].kind());
        assertEquals(Kind.BRANCH, p[1].kind());
        assertNull(CovenantParse.pact("just a gift"));
        assertEquals(Kind.NONE, CovenantParse.pact("nothing for your whole ability")[0].kind());
        assertEquals("hearing", CovenantParse.pen("hearing").key());
        assertEquals("2", CovenantParse.pen("branch: 2").key());
    }
}
