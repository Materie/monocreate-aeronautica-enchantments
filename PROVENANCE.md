# MonoCreate enchantments — provenance

Recorded 2026-11-22. The user reports local creation of all MonoCreate code with
AI assistance. The full notice completes the existing MIT declaration using the
established "MonoCreate contributors" credit; it does not invent personal author
names or imply AI output is automatically copyrightable/original.

Inspected source implements the equipment-specific Silence enchantment, event
filtering, local tags/language data and small injection hooks into installed
Create/Better Combat classes. Sound names are identifiers used to suppress
installed sounds; no recordings, textures or models are bundled. Vanilla tag
extensions add local IDs rather than copying entire upstream tag lists.

Minecraft, NeoForge, Create, Better Combat, Supplementaries and Tide supply the
referenced APIs/items/sounds at runtime. No foreign implementation class or nested
dependency is intended to ship. Their own terms remain applicable; local MIT
does not relicense them or conclusively settle all integration-scope questions.

No unacknowledged copied implementation was identified in this bounded source/
artifact review, but AI provenance is not an exhaustive ownership guarantee.
If copied material is subsequently identified, preserve its applicable notices
and grant, or replace it before distribution. Gameplay code/data are unchanged
by this notice-only stage. Public source/build curation and live tests remain.
