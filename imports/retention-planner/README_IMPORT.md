# RIO Retention Planner — Import Contract

**Status:** PENDING. The real Retention Planner source has not yet been supplied to this workspace.  
This folder is the import drop location. When the user adds the real planner, RIO will detect it,
ingest it, run the merge, show a concise import report, and run regression tests — without
destroying the original planner.

## Drop location
Place the Retention Planner source file(s) here:
- `imports/retention-planner/`  (this directory)

Accepted forms: a single structured file (JSON/YAML/MD/TOML) or a small bundle of related files.
Do not paste planner rules into this README. The adapter reads the actual source file(s).

## What RIO will do (not yet implemented against real data)
1. Detect a new file in this folder (or via the Knowledge & Skills import flow).
2. Identify the file type by content inspection (not extension alone).
3. Validate against a typed `RetentionPlannerSource` contract.
4. Normalize into a versioned, source-preserving representation (original file left untouched).
5. Map overlapping concepts with the Reference Training Pack; resolve conflicts per the merge rules
   (factual integrity > platform > comprehension > retention > aesthetic).
6. Produce a source-traceable merge report + regression tests.
7. Expose a concise import report in the RIO Studio UI.

## What RIO will NOT do
- Invent the planner's contents or rules.
- Claim the merge is complete before both real source sets are read, mapped, tested and validated.
- Overwrite the original planner file.
- Let retention override factual integrity.

## Contract to implement (`com.riostudio.app.knowledge.retention`)
- `RetentionPlannerSource` — typed representation of the imported planner (hooks, open loops,
  payoff timing, pacing, platform structures, CTA logic, …).
- `RetentionPlannerAdapter` — reads the real source, normalizes, reports conflicts.
- `RetentionImportValidator` — schema validation + migration routine.
- Synthetic test fixtures here are clearly labelled as examples, never misrepresented as real.
