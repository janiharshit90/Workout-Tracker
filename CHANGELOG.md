# Changelog

Newest first. Each release is a git tag (`v1.10.0`), built and published by the Release workflow,
and picked up by the app's built-in updater. Detailed notes for older rounds are in
[`docs/rounds/`](docs/rounds/).

## 2.2.0 (next): three sets, three days, and nudges that help
Feedback from a tester: one set to failure doesn't suit most bodies, 3 sets is the norm, and 72 hours is
enough rest. The app now matches that.

- **Recovery default is 3 days** (was 5): trained Monday, ready Thursday. Installs still on the old default
  of 5 are moved to 3 once; any other value you chose is left alone. Settings offers 2, 3, 4, 5 or 7.
- **"About 3 hard sets"** replaces "one set to true failure" in the Today intro, principles, the starter
  split, the share card and the first-time hint. "Several sets" is the first choice in the workout
  preview; "One set" is still there. Going to failure is optional.
- **Save what you change in the preview.** Reorder, add or remove exercises, then "Save changes to
  <workout>", or turn a custom workout into a saved one with "Save as a workout".
- **Ready-to-train reminder (optional, Settings -> Reminders).** One notification at a time you pick,
  only once your recovery is up, naming the workout you've gone longest without. It stops after 3
  unanswered nudges until you train again, and is re-armed after a reboot or update.
- **Backup reminder.** After 3 sessions, if there's been no backup in 30 days, Today shows a card with
  "Back up now" (or "Later": snoozes a week). Doing a backup resets the clock.

## 2.1.0 (next): fixes and the best of an outside review
A second AI (Gemini) built its own version of round 14. We compared it line by line and kept what was
genuinely better; everything else stayed as shipped.

- **Rest timer alert fixed on Android 12+.** The alarm call it relies on needs the "Alarms & reminders"
  permission there; it was never declared, so the "rest is over" alert silently didn't fire with the
  app closed. Now declared (GitHub edition: granted automatically; Play edition: Android 14+ asks once,
  with the reason). If it isn't allowed, a slightly less precise alarm is used, and the in-app
  countdown finishes the rest itself whenever the app is open.
- **Reorder exercises** with up/down arrows in the workout preview and the template editor (superset
  links next to a moved exercise are cleared so pairs never re-form by accident).
- **Plate calculator** on every exercise: plates per side for the weight you've typed (or today's
  target), with 45/35/15 lb or 20/15/10 kg bars.
- **Charts you can read**: progress and body-weight charts space points by real dates, and tapping or
  dragging shows that day's exact numbers.
- **Logging a past workout** now shows targets, "last time" and stall advice as they were on that day,
  and its summary shows the PRs and changes it really made back then.
- Not taken from that version: its own schema for the techniques (we already have them), switching on
  code shrinking (needs a real-phone test first), and USE_EXACT_ALARM in the Play edition (restricted by
  Google Play).

## 2.0.0 (next): the app is now **Rarelift**
- New name and a new app ID, `com.rarelift.app`, ready for Google Play and developer verification.
  "Ironset" was dropped because a strength tracker called "IronSets" already exists.
- **One-time move:** Android treats the new ID as a different app, so existing users back up, install
  Rarelift, and restore (steps in the README). Backups from the old app restore as-is.
- The release notes for 2.0.0 must carry those steps: the old app's update dialog shows them, then
  refuses to install the new ID. The updater's "different app" message is now friendlier too, for any
  future move.

## 1.11.0 (2026-10-29)

**Database v6 → v7, with a written migration.** History, templates and settings carry over. Back up
from Settings first anyway; it's a good habit before any update that touches the database.

Heavy Duty
- **Beyond failure.** Once a set is marked to failure, add forced reps, negatives, rest-pause reps or a
  static hold. They're logged on their own and never count toward reps, PRs or targets.
- **Pre-exhaust supersets.** Link an exercise to the next one in a template. During the workout it
  says "No rest, straight into…" instead of offering the rest timer.
- **Ready-made routines.** Add Mentzer's Ideal Routine or a Consolidation routine in one tap (Start
  screen → Routines, or Manage templates). It reuses exercises you already have.
- Principles screen explains both ideas.

Insights & sharing
- **Stats tab** (replaces PRs): workouts and PRs over the last 30 days, average rest between
  workouts, average session length, a 12-week consistency chart, each exercise's strength trend over
  8 weeks, a body-weight log with chart, and the PR list.
- **Share a workout as an image** from the post-workout summary or any session in History.
- Sessions now remember which workout they were, so the calendar and week strip stop guessing.
  Older sessions still fall back to matching by exercises.
- History shows each session's workout name; CSV export gains Negatives, Rest-pause and Static hold.

Under the hood
- Targets Android 15 (API 35); the app now draws edge to edge and pads for the system bars and
  keyboard itself. Android Gradle Plugin 8.7.3, Gradle 8.9.
- Repo tidy: a real README, this changelog, round notes moved to `docs/rounds/`, and the old
  PowerShell project generators removed (running them would have overwritten current code).
- New unit tests for techniques, supersets, routines, stats and session summaries.

## 1.10.0 (2026-10-26)
- **Stall detection**: flags an exercise after two sessions without beating your best, with Heavy Duty
  advice (more rest, or back off ~10% and rebuild).
- **Log a past workout** from History, on any earlier day, with no timer.
- **This week** strip on Today and a **calendar** view in History.

## 1.8.0 (2026-10-25)
- Rest timer keeps running with the app closed or the phone locked: lock-screen countdown with
  +30s / Stop, and a "Rest is over" alert.

## 1.7.0 (2026-10-25)
- Post-workout summary, notes per exercise, warm-up sets, weight jump per exercise, Send feedback and
  crash-log sharing. Database v6.

## 1.6.0 (2026-10-24)
- Preview a workout before starting it; the clock only starts when you tap Start.

## 1.5.0 (2026-10-23)
- "Iron" redesign: near-black with an acid-lime accent, Barlow Condensed, big -/+ steppers.

## 1.4.0 (2026-10-22)
- Guided workout flow: pick a workout, then one exercise at a time, then review and log.

## 1.3.0 (2026-10-20)
- Progression targets (double progression), session clock, editing failure/forced reps in History.
  Database v5.

## 1.2.0 (2026-10-17)
- Heavy Duty features: recovery badge, to-failure and forced-reps logging, Principles screen.
  Database v4.

## 1.1.x (2026-09-22)
- Reliable self-updates from GitHub Releases, signed builds, backup & restore, CSV export, PRs computed
  live from history, and many logic fixes.
