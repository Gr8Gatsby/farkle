---
name: visual-first-usability
description: "Create, simplify, or review interfaces using clear visual explanations, familiar graphics, concise labels, and elegant composition. Use for usability passes and visual-first product design across platforms while preserving functionality and accessibility."
---

# Visual-first usability

Make the task understandable through objects, arrangement, and visible outcomes. Reduce the reading required to act confidently. Preserve every useful capability and the product's character.

Apply alongside `~/.agents/skills/dense-ui/SKILL.md` for UI work. Information density includes meaningful images, diagrams, previews, and structured facts. A screen with fewer words is successful only when it is easier to understand and use.

## Inspect before changing

1. Establish the platforms and journeys in scope. Inspect the running interface when possible and trace its controls to their behavior in the source.
2. Inventory actions, information, rules, feedback, and recovery paths. Record how each will remain available after simplification. Include secondary features, custom values, export, settings, and accessibility actions.
   Preserve user-specified details with personal or emotional meaning even when they appear redundant. Treat them as requirements, not clutter.
3. Separate a real capability from an empty promise, decorative affordance, duplicate explanation, or internal implementation detail. Fix misleading affordances; do not silently delete a feature that needs repair.
4. Critique the composition before coding: what question does the user have, what evidence answers it, what action follows, and what can be removed or combined? Prefer the smallest coherent change.
5. Prioritize task blockers, misleading behavior, lost controls, errors, and access barriers before cosmetic word reduction.

## Choose the visual language

Prefer concrete representations of the task over metaphors. For a dice game, show actual pip patterns, selected dice, point values, player portraits, and turn order. For documents, show page previews; for travel, show routes and places.

| Need | Preferred representation | Retain in text |
| --- | --- | --- |
| Recognize an object or combination | Faithful thumbnail, diagram, or grouped objects | Accessible description; short distinguishing name when useful |
| Compare values or progress | Aligned values, a common-scale bar, explicit target | Units, exact values, reference labels |
| Understand a sequence | A few visible stages with consistent objects and state changes | Short verbs and exceptional rules |
| Perform a familiar action | Platform-standard symbol in a recognizable control | Label when recognition is uncertain; accessible name always |
| Understand a result | Show the changed object, value, or next state | Concise status and any necessary consequence |
| Recover from an error | Visible affected field/state and nearby recovery action | Specific cause and action; do not encode errors only through color |

- Treat international recognition as a hypothesis to test, not a guarantee. A familiar symbol in one culture may be ambiguous elsewhere.
- Favor neutral objects, numeric quantities, and platform conventions. Avoid flags for languages, idioms, gestures, culturally specific money or banking metaphors, emoji, or decorative mascots as the sole explanation.
- Use one visual meaning consistently across screens and platforms. Respect each platform's navigation and accessibility conventions.
- Mirror directional navigation and reading order for RTL where appropriate. Preserve the correct orientation of numbers, real objects, diagrams, and data. Format numbers and dates for the locale.
- Do not invent visual evidence from a summary value. A score total does not identify which dice were rolled; a count does not establish which objects exist. Keep worked examples clearly separate from live data.
- Do not imply an absent capability. A camera symbol suggests image capture; a QR code suggests scanning; a drag handle suggests reordering. Use them only when those actions work.

## Build a visual explanation before shortening copy

For a deeper pass, use the logic of assembly instructions: inventory the objects, show their relationships, show the operation, and show its consequence. A set of icons beside shorter sentences is only an initial pass.

- Pick a representative task and carry the same objects, people, quantities, and values through every step. Show cause and effect, not unrelated illustrations.
- Establish a small visual grammar for objects, groups, selection, movement, stable/saved state, pending state, and loss. Keep shapes, stroke weights, viewpoints, and arrow meanings consistent. Use quantities and group boundaries to explain relationships.
- Show consequential branches explicitly. For a scoring app, distinguish the banked total from the turn at risk, and show which value changes after banking or busting. Explain exceptions such as thresholds, ties, all-items-used states, and disconnected versus ended.
- Start with a mostly visual explanation, then restore the shortest necessary labels where the meaning is uncertain. Avoid inventing metaphors the user must learn just to understand the diagram.
- Preserve a high-end finish through the product's actual typography, a disciplined spacing rhythm, aligned numbers, coherent drawing craft, restrained materials, and clear states. Do not equate luxury with oversized art, tiny labels, excessive empty space, or ornamental chrome.
- Compare equivalent current/proposed states side by side at a readable scale. Keep removed copy next to the exact graphic or interaction that replaces its meaning. Identify reconstruction, sample data, and implementation status.
- Critique the complete task, including mistakes and recovery, before calling the design finished. Inspect a meaningful diagram and normal, narrow, and enlarged-text states when tools permit; state any rendering or interaction limits.

## Reduce text deliberately

For every piece of visible copy, choose one:

1. **Keep:** identity, field labels, units, unfamiliar actions, consequential rules, destructive consequences, recovery guidance, or status that a graphic cannot communicate reliably.
2. **Shorten:** use a direct verb or brief factual label; replace instructions such as “Tap to resume” with “Resume.”
3. **Replace with evidence:** show the pattern, selection, comparison, or outcome that the sentence describes. Keep a short caption if interpretation needs it.
4. **Remove:** duplicate headings, repeated state descriptions, marketing filler inside a task, instructions already expressed by working affordances, and promises about unavailable features.

Never achieve brevity by hiding functions, removing labels from unfamiliar icons, shrinking text, truncating values, replacing clear words with obscure symbols, or requiring hover to learn an action. Keep optional help reachable when a concise visual overview cannot preserve a rule.

## Compose an elegant interface

- Put reference information above or beside the work and frequent controls within reach. Anchor an input pad like a keyboard; let longer reference lists scroll without moving it.
- Keep one clear primary action per task region. Group alternatives and recovery near the state they affect.
- Use aligned typography, restrained color, a small spacing system, and meaningful grouping. Remove repeated containers and decorative shadows before removing useful content.
- Give visuals enough space to be recognized. A row of unreadable miniature graphics does not replace an explanation.
- Show selection persistently through shape, outline, count, or position as well as color. Make totals and pending-versus-saved states unambiguous.
- Keep each numeric amount intact on one line. Reduce wasted control padding or reflow surrounding controls before fitting type; never split digits, truncate a score, or make one amount appear to be several values.
- Preserve the product's material, typography, and visual character where they support recognition and delight. Do not turn simplification into a generic icon grid or a sparse screen of oversized cards.

## Show the design before a broad implementation

For a substantial usability pass, create a rich, self-contained HTML review in the project's established documentation location. Include meaningful visual comparisons or interactive examples, not a wall of recommendations.

- Label actual screenshots, source-based reconstructions, and proposed mockups distinctly. Identify sample data.
- Present the current problem, the proposed visual solution, and a concise capability-preservation check together.
- Keep compared information and actions equivalent. Do not make a proposal appear better by omitting difficult states or capabilities.
- Include a compact screen/journey inventory, prioritized findings with source pointers, and platform differences.
- Distinguish implemented changes from proposals. A mockup is not a shipped feature, usability testing, or live end-to-end verification.
- Critique the proposal before implementation, especially icon ambiguity, discoverability, long labels, and small-screen behavior. Proceed within the user's authorized scope without inventing approval requirements.

For a small, unambiguous edit, work directly on the existing surface and verify it; a separate proposal is optional.

## Validate understanding and operation

- Walk through first use, the common repeated task, mistakes and undo, custom input, and completion. Check empty, loading, offline, disconnected, invalid, and destructive states where relevant.
- Check the intended viewport, a narrow viewport, large text, long names, and a crowded dataset. Reflow before clipping or shrinking. Check keyboard and safe-area interference and that transient feedback does not cover primary controls.
- Check accessible names, values, roles, selected states, focus order, touch targets, contrast, screen-reader descriptions, and reduced motion. Pair visual-only information with semantic equivalents; hide duplicate decorative graphics from assistive technology.
- Test with copy hidden to expose dependence on prose, then restore essential labels. This is a design diagnostic, not proof that the interface is understandable without text.
- When localization matters, inspect an expanded translation and RTL layout. Mark them unverified if they were not actually exercised.
- If people can test it, ask them to perform the task without coaching and explain the symbols. Record misunderstandings and task failures. Never invent comprehension scores or claim international validation from an internal review.
- Use appropriate build and behavior checks for implementation changes. Keep source inspection, fixture renders, simulator interaction, device tests, and live service verification distinct.

## Deliver

Lead with the result. Link the visual review or changed surface, identify material limitations, and state what was tested. Keep findings actionable: location, concrete trigger, user consequence, and the simplest corrective action. For coding work, preserve separation of concerns and make small commits when complete functionality is ready.
