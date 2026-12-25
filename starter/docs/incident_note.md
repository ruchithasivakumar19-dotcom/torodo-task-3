# Incident note: the telemetry hub cannot be trusted

**From:** Cold-chain operations desk, Dhenugiri Milk Producers' Co-operative (fictional)
**To:** Software intern
**Date:** 24 November 2026

Hello,

The telemetry hub was written last year by a previous intern. It replays a day of cooler files with six threads so the morning report is ready quickly. We stopped trusting it this month. Here is what we see when we replay **the same folder** (`data/2026-11-21`) again and again:

1. **It claims it read almost nothing.** The summary says something like `lines=6 readings=0 coolers=0`, but the six files hold more than 11,000 lines.
2. **Our quick fix made it worse.** One of us added a wait for the thread pool at the end of `replay`. After that the numbers changed on every run (one run said 785 lines, the next 1,099), always far below the real total.
3. **Sometimes it freezes.** No error, no output, the process just sits there. We kill it and run again.
4. **Sometimes it crashes** with `ConcurrentModificationException`, `ArrayIndexOutOfBoundsException` or `NullPointerException`, always from a different place.
5. **BMC-21 never appears** in any report, even though its gateway file is full of its readings.
6. **BMC-09** sometimes has about half the readings it should.
7. **It found no real alerts.** We know 21 November well: there was a long power cut at BMC-17 in the late morning, and the technician says the compressors at BMC-04 and BMC-15 were weak until he repaired them at 15:30. The hub reported none of this. It only lists "silent coolers", and a different number every run.
8. The duplicate count in the summary is always 0, but gateway 5 definitely re-sent readings.

What we need from you:

- Find **every** thread-safety problem in the hub and fix it properly. Please do not just make everything run on one thread, and do not "fix" it by adding sleeps. The six-thread replay must give exactly the same result every time, and the same result as a one-thread replay.
- For each problem, tell us in plain words what went wrong, why it only happened sometimes, and how you fixed it. We want to learn from this.
- Make the parser follow `telemetry_format.md` fully (including BMC-21 and gateway 5).
- Write the three missing alert rules from `alert_rules.md`, with tests.

Keep the public parts the tests use: `new Hub(Path)`, `replay(int)`, `RunResult`, `RunSummary.format()`, `Reading`, `Alert` and the `AlertRule` interface.

Thank you,
Cold-chain operations desk
