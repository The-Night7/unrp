# Covenant — the UnOrigin model

*Whoever steps into your court signs your Covenant, and every law you write collects from those who break it.*

This describes the Covenant power as implemented in the reference model, `modèle/UnOrigin-1.6.3.1`. Sources:

- `data/un_origin/palladium/powers/covenant.json` — the ability tree.
- `assets/un_origin/hub/trees.json` — the descriptions shown in the tree.
- `com/sharkmos/unorigin/points/CovenantMath` — every number below.
- `events/CovenantEvents`, `events/CovenantActions`, `client/CovenantScreen` — the behaviour and messages.

Values were read directly from the compiled classes. Durations are in server ticks (20 per second).

## Overview

The user is a **Sovereign**. Opening the power opens a **Court** around them. Anyone who steps in is asked to sign the **Covenant**; a signer carries a gold mark on the back of their hand. The Sovereign writes **laws** in the **Codex**. Each law forbids one act and names up to three penalties. A signer who does the forbidden act is **in breach**, and the penalties are collected on the spot as **collateral**: stats, abilities, souls, items, a respawn point, or timed effects. What cannot be collected goes on the signer's **record** as debt.

## Tiers

The tier comes from the `power_level` score:

| Tier | power_level | Court radius | Laws | Seats | Sealed sites (radius) | Held abilities | Wielded abilities |
|---|---|---|---|---|---|---|---|
| Low | 0+ | 10 | 2 | 3 | 0 | 0 | 0 |
| Mid | 25+ | 24 | 5 | 6 | 0 | 3 | 0 |
| Elite | 50+ | 48 | 8 | 10 | 0 | 3 | 1 |
| High | 70+ | 72 | 10 | 15 | 2 (24) | 4 | 1 |
| God | 90+ | 100 | 12 | 20 | 4 (100) | 5 | 2 |

Other limits: 5 Constitutions, 32 held souls, a 54-slot vault.

## The ability tree

| Ability | Description (from the model) | Unlock |
|---|---|---|
| **Court** | Open your court. Whoever steps in is asked to sign your Covenant, and your laws bind all who sign. | Toggle |
| **Codex** | Open the Codex to write laws with their penalties and keep track of everyone who signed. | After Court |
| **Indemnity** | For a few seconds, harm done to you is void, and a signer who strikes you anyway is in breach. | Skill 2 |
| **Pact** | Offer a private deal to someone in your court. Once they accept, neither side can break it. From Mid tier. | Skill 3 |
| **Foreclosure** | Take everything a debtor in your court owes at once, plus a quarter on top. From Elite tier. | Skill 4 |
| Fine Print | Write a law that holds without showing on the page. Reveal it whenever you like. From Mid tier. | Variant of Codex |
| Terms of Entry | Set what anyone gives up the moment they sign, like their weapon or some Speed. From Mid tier. | Variant of Codex |
| Proxy | Bind a signer to you. Half of every wound you take lands on them instead. From Elite tier. | Variant of Indemnity |
| Appropriation | Spend an ability you hold as collateral and wield it yourself for a minute. From Elite tier. | Variant of Pact |
| Exile | Throw out a signer with three breaches for an hour, or until your court closes. From Elite tier. | Variant of Foreclosure |
| Class Action | Sneak + Foreclosure: foreclose on every debtor in your courts at once. From God tier. | Variant of Foreclosure |

Costs and timings:

| Action | Aura | Timing |
|---|---|---|
| Writing a law | 20 | Counts after 3 s |
| Indemnity | 25 | Lasts 6 s, 45 s cooldown |
| Pact | 30 | Offer stays open 30 s, page closes after 10 s |
| Foreclosure | 25 | Adds 25 % interest |
| Calling a soul | 15 | 30 s cooldown |
| Appropriation | — | Wields a power for 1 min |

## Laws

A law is written as:

```text
No one may run. Penalty: their Speed and their sight.
```

- One act, up to **three** penalties, no duplicates. A law needs at least one penalty.
- It counts **3 seconds** after being written.
- A signer is collected from at most once every **5 seconds** per law.
- The same law cannot be written twice.

### Acts

| Act | Law | Tier |
|---|---|---|
| Run | No one may run. | Low |
| Jump | No one may jump. | Low |
| Strike | No one may strike. | Low |
| Harm the Sovereign | No one may harm the Sovereign. | Low |
| Use a power | No one may use their power. | Low |
| Break | No one may break a block. | Low |
| Place | No one may place a block. | Low |
| Hold a weapon | No one may hold a weapon. | Low |
| Open a container | No one may open a container. | Low |
| Kill | No one may kill. | Low |
| Leave | No one may leave the Court. | Low |
| Speak | No one may speak. | Low |
| Fly | No one may fly. | Low |
| Eat | No one may eat. | Low |
| Hold an item | No one may hold *item*. | High |

A weapon is a sword, axe, trident, bow or crossbow. For **Hold an item**, the Sovereign holds the item to forbid while writing the law. Breaking that law also confiscates the item into the vault.

### Penalties

| Penalty | Phrase | Tier | Effect |
|---|---|---|---|
| Power, Speed, Trick, Recovery, Defense | their Power … | Low | Takes 0.5 / 0.8 / 1.2 / 1.6 / 2.0 of the stat by tier. A law can lower one stat by 3.0 at most. Held 1 hour. |
| Footing | their footing | Low | No sprint or jump, with Slowness, for 10 / 15 / 20 / 25 / 30 s. |
| Weapon | their weapon | Low | A weapon goes into the vault. |
| Held item | what they hold | Low | The held item goes into the vault. |
| Whereabouts | their whereabouts | Low | The Sovereign sees their position for 10 minutes. |
| Freedom | their freedom | Mid | Rooted in place (movement speed ×0) for 5 / 8 / 10 / 12 s. |
| Ability | their ability | Mid | Takes one of their abilities: 1 min (Mid), 5 min (Elite), 10 min (High), 1 h (God). Shorter when the signer outranks the Sovereign. |
| Sight | their sight | Elite | Blindness and Darkness for 10 / 15 / 20 s. |
| Soul | their soul | Elite | Their soul is held for 1 hour and can be called to the Sovereign. |
| Memory | a night's memory | High | Takes their respawn point (bed) for 1 hour. On return: "Your bed is yours again." |
| Forfeit | their whole power | God | Takes their whole power. |

When a clause can't be collected, it is owed: *"Breach: … It's on your record."* Debts last 1 hour. Collateral returns on its own once its time is up, unless its owner is in breach.

## Signing and the mark

- Entering the Court opens a page: **THE COVENANT** — *Sign* / *Refuse*. *"Your signature goes on the back of your hand."*
- The mark stays 10 seconds after leaving the Court.
- **God tier:** anyone who has signed stays marked for **one week**, at any distance.
- The Sovereign is never bound by their own laws.
- A signer who receives *Ten minutes free* through a Pact is exempt from the laws for that time.

## The Codex

The Codex has four tabs.

**Laws.** Write a law: choose the act, then up to three penalties. Each penalty is a cycle button: left click for the next choice, right click for the one before. Writing costs 20 aura. From this tab the Sovereign can also:

- set Fine Print (one hidden law),
- strike out a law,
- write a Constitution (God),
- write a Retroactive Law (God).

**Court.** Everyone who signed, with their breaches, debts, whether they are in the Court or away, and (God) where they are. Actions on a signer:

- Foreclose,
- Exile (3 breaches; out for 1 hour),
- Arbitrate (Mid: their ability is suspended until they pay),
- Make proxy / Release proxy (Elite),
- Pardon (forgive the debt),
- Offer a seat / Unseat,
- Write on hand (God; 60 letters in gold on their hand),
- Inspect (God).

**Holdings.** Everything collected. Actions:

- Give back,
- Lend (to a marked signer),
- Wield it (Appropriation, 1 minute),
- Call the soul,
- Write it off,
- Put in escrow (Elite; your own stat or ability can't be stolen, sealed or copied),
- Put what you hold in the vault / Take it out.

**Realm.**

- **Terms of Entry** (Mid): what anyone gives up when they sign.
- **Territory** (Elite): bind your group's land as a Court. Needs the group owner or the *Manage* permission. Paused during a claim war.
- **Sealed sites** (High): seal a Court where you stand. Its laws stay while you're away.
- **Sovereign's Due** (God): a daily tribute from every signer, either 0.2 of a stat or a night's memory.

## Seats

The Sovereign can **offer a seat** in the court to someone, who takes it from a page (*A SEAT IN THE COURT — Take the seat*). Members stay marked for as long as they sit. Each member adds 2 % to the Sovereign's strength, up to 10 members (+20 %). The number of seats follows the tier (3 to 20).

## Pacts

A Pact is a private deal offered to one person in the Court. The target reads it on a page and chooses *Accept* or *Refuse*. Once accepted, neither side can break it.

| The Pact takes | Tier |
|---|---|
| A stat (twice a law's amount) | Mid |
| Their ability | Mid |
| What they hold | Mid |
| Their soul | Elite |

| The Pact gives (it must offer something real) |
|---|
| A holding from the Sovereign's collateral |
| A seat in the court |
| Ten minutes free of the laws |

Refusing a Pact protects the target from the Sovereign's Pacts for one hour. Leaving the Court makes a pending pact fade.

## God tier

- Court of 100 blocks, 12 laws, 20 seats, 4 sealed sites of radius 100.
- **Constitutions:** up to 5 permanent laws, written in gold on the Sovereign's body; anyone who reads them learns the full text.
- **Retroactive Law:** a new law reaches back one hour to acts done inside the Court. *"The new law reaches back to what you did."*
- **Class Action:** sneak + Foreclosure collects from every debtor in all your Courts.
- **Signature by sight:** the mark lasts a week.
- **Sovereign's Due, Writing on the hand, Inspection.**
- Two wielded abilities and five held.

## Other properties

| Property | Value |
|---|---|
| Base aura | 140 |
| Aura regeneration value | 11 |
| Roll weight | 8 (one of the rarest rollable powers) |
| Power | 4.0–5.0 |
| Speed | 4.0–5.0 |
| Trick | 8.5–9.5 |
| Recovery | 5.5–6.5 |
| Defense | 6.0–7.0 |

- The Rewriter serum does not work on a Covenant holder: *"The serum can't take hold while you hold the Covenant."*
- A contract's *Curse of Restriction* can keep the Court closed.
- Visuals: a gold law seal on the ground, a *Hand of the Law*, gold marks on signers' hands, and a HUD showing the Court, the laws and the breaches on your record.
