---
name: wireframe-analysis
description: Analyze the Book Worm wireframes and capstone slides to list entities, features, business rules and open questions before any design or code. Use at the start of the project or when requirements are unclear.
---

1. Read `docs/wireframe-analysis.md` and view images in `docs/wireframes/` (slides 4-10).
2. Extract per screen: data fields shown, user actions, and which backend call each action needs.
3. Produce or update:
   - Entity list with attributes and relationships (feeds `docs/data-model.md`).
   - Feature list grouped by module: Member, Catalog, Cart, Order, Payment, Shipping.
   - Business rules (48h cancel, totals, coupon, gift points, recommendations, delivery date).
   - Open questions / assumptions (state them explicitly, do not invent silently).
4. Trace every feature to a wireframe slide. Drop anything that has no trace.
5. Output a short summary table and stop. Do not generate code in this skill.
