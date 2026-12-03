# RIO Retention Planner — Import Contract

**Status:** IMPORTED. A real Retention Planner source is present at `rio_retention_planner.json`.
RIO will detect it, ingest it, run validation, and produce an import report.

## Drop location
Retention Planner source files go here:
- `imports/retention-planner/`  (this directory)

Accepted forms: a single structured file (JSON/YAML/MD/TOML) or a small bundle of related files.
Do not paste planner rules into this README. The adapter reads the actual source file(s).

## Currently imported
- `rio_retention_planner.json` — RIO Retention Planner v1.0.0
  - 4 hooks, 3 open loops, 3 payoffs, 3 attention resets, 3 risks
  - Platform structures for YouTube (16:9, 600–900s) and Reel (9:16, 55–65s)
  - CTA logic and information density targets per platform

## What RIO does
1. Detects files in this folder (excluding `.md` and `README_IMPORT.md`).
2. Identifies file type by content inspection (magic bytes, not extension alone).
3. Validates against the typed `RetentionPlannerSource` contract.
4. Normalizes into a versioned, source-preserving representation (original file untouched).
5. Maps overlapping concepts with the Reference Training Pack; reports conflicts.
6. Produces an import report with rule counts (hooks, open loops, payoffs, risks).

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
