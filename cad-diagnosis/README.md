# Cad Diagnosis

A Fabric client-side diagnostic mod for Minecraft 26.4.

## First milestone
This first milestone establishes a trustworthy baseline:
- Current FPS
- Java heap usage and maximum heap
- JVM garbage-collection count and cumulative time
- Client tick-gap observations
- Explicit limits: no invented CPU/GPU bottleneck, true frame-time percentiles, or per-mod cost claims

## Command
- `/cdiag report` — print the current diagnostic snapshot in chat

## Build
Requires Java 25. From this directory, run `gradle build` (or use the repository wrapper from the repository root with `-p cad-diagnosis`).

## Roadmap
1. Frame-time distribution and profiler-overhead checks.
2. Tick, chunk, entity, rendering, memory and GC profiling.
3. Mod compatibility observations with evidence levels: confirmed, suspected, unknown.
4. Versioned JSON report export shared with Cad Optimizer.
5. Self-diagnostics for exceptions, sampling delays and lost measurements.

Cad Diagnosis is a measurement tool first. Findings must distinguish measured facts from hypotheses.

Builds are checked automatically by the Cad Diagnosis GitHub Actions workflow.
