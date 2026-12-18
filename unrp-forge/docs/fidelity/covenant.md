# Covenant — implementation comparison

Authoritative design: [COVENANT_SPEC.md](../COVENANT_SPEC.md); laws, tiers and ranges follow the UnOrigin model (`CovenantMath`, `modèle/UnOrigin-1.6.3.1`). Controls, code and practical mappings: [COVENANT.md](../COVENANT.md).

| Requirement | Implementation |
| --- | --- |
| Tier progression and Court range | Model boundaries at levels 2.5 / 5.0 / 7.0 / 9.0 (power_level 25/50/70/90); 10/24/48/72/100 m; 2/5/8/10/12 laws. |
| Laws | The model's fifteen acts and fifteen penalties, up to three penalties per law, 20 aura, three-second grace, one collection per signer and law every five seconds; timed footing/freedom/sight, ten-minute whereabouts, one-hour stat/soul/item/bed collateral, tiered ability seizure. Stat amounts are rounded to whole points. |
| Enact, Terms, Fine Print, Foreclosure, Exile | Model law sentences (form or typed); entry confiscation; one hidden law; unpaid collateral plus 25%; exile after three breaches. |
| Pact, Endowment, Proxy, Appropriation | Persistent accepted transfers; revocable loans; wound forwarding; indexed branch access using the source's recorded stats, without unrelated power passives. |
| Sovereign Immunity, Indemnity, Escrow, Arbitration | Voluntary self-binding; six-second Indemnity below 5.0 and untimed coverage from 5.0; protected stat/branch; debt-linked suspension. |
| Level-five passive and souls | Private signature/debt markers and registry; permanent Pact souls and cross-dimension summoning of their online owners. |
| High-level permanent building Court | World-saved stationary Court continues while its owner is absent. |
| High-level soul burden | More than ten held souls, including loaned souls, causes a self-signature and daily self-law below God tier. |
| God tier | No soul burden; unilateral `nothing` consideration is allowed. Following the model, law collateral keeps its return timers and the caps stay tiered (5 held branches, 2 wielded). |
| Jurisdiction and sight signatures | Persistent 24-hour districts; line-of-sight seal recognition creates week-long global signatures. |
| Constitutions | Five maximum; permanent signed-person enforcement, author-only repeal, gold body runes with full readable text. |
| Retroactive Law | Court-local recorded actions from the last hour; outside actions are not included. |
| Total Forfeit and Class Action | Entire-ability access is blocked while held; one collection per debtor in a class action, including known offline signers. |
| Sovereign Pacts, daily tribute, remote communication | Private remote offers, refused-Pact immunity, scheduled tribute and queued hand mail; contract state survives saves. |
| Visual identity | Gold native icon set, ground seal effects, hand signatures, Constitution markings, private parchment cards and owner-only registry markers. |

## Explicit game representations

- Participants are player profiles. Ordinary mobs/NPCs are not contracted.
- Laws use the documented supported action/penalty grammar; arbitrary natural-language rules are rejected.
- Sight/touch/hearing map to Minecraft effects and sound suppression. Memories map to recorded public chat and effects; real memories and third-party voice chat are outside this system.
- Soul collateral is a persistent ownership token with a max-health effect. Offline people retain their ledger state; summoning requires their avatar to be online.
- Constitution text is read through a targeted display; body rendering uses compact gold rune strokes.
- Durations advance with server game time, not while the server process is stopped. The prototype's aura costs remain balancing values.

Automated regression tests cover rules, parsing, persistence, world-state isolation, branch restrictions, move definitions and networking. This is not a claim of completed multiplayer or visual playtesting; those interactions still need an in-game check.
