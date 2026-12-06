package kg.autonomous.agent

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.media.ToneGenerator
import android.net.Uri
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.CalendarContract
import android.provider.Settings
import android.util.Base64
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OnlineModelConfig
import com.k2fsa.sherpa.onnx.OnlineRecognizer
import com.k2fsa.sherpa.onnx.OnlineRecognizerConfig
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.SocketTimeoutException
import java.net.URL
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.net.ssl.HttpsURLConnection
import kotlin.concurrent.thread
import kotlin.math.abs

class AyanaVoiceService : Service() {

// AYANA v12.68.6 / R10.28.8.7 COMMITTED WRITE CONTINUATION OWNERSHIP.
// A verified Project Workspace source commit in an active development session is now
// resumed through a dedicated Android-generated continuation envelope with the exact
// committed tool result. Worker can therefore force the next tool to github_apk_build
// without parsing bounded execution-trace prose or exposing transaction-control.
//
// AYANA v12.68.5 / R10.28.8.5 DEVELOPMENT OBSERVATION SEQUENCE.
// Project Workspace and Project build steps are evaluated against persistent development
// progress (observed source SHAs, source commits, build/repair state) instead of Android
// screen state. This prevents false verified-transition replay blocks during legitimate
// stateless source inspection and repair/rebuild cycles.
//
// AYANA v12.68.3 / R10.28.8.3 DEVELOPMENT COMPLETION EVIDENCE GATE.
// A GREEN baseline build cannot satisfy an explicit implementation objective until
// this development session has produced at least one verified Workspace source commit.
// Prevents an already-COMMITTED development-session transaction from being mistaken
// for a PREPARED transaction that should be cancelled; committed repair writes remain
// intact and the autonomous loop continues to the next Project build.
//
// AYANA v12.68.0 / R10.28.8 AUTONOMOUS PROJECT DEVELOPMENT LOOP.
// Adds bounded Project development sessions with persistent source working set,
// automatic Workspace PREPARE/COMMIT + Project build, compile-log diagnosis,
// repair/rebuild up to five cycles, and GREEN-only transaction acceptance.
// Preserves R10.28.7 dedicated Project repository isolation and verified artifact truth.
//
// AYANA v12.67.0 / R10.28.7 PROJECT WORKSPACE BUILD BRIDGE.
// Adds frozen-project APK build routing to a dedicated repository while preserving
// the accepted fixed AYANA GitHub build lane and all R10.28.6.24 Workspace truth.
//
// AYANA v12.66.5 / R10.28.6.24 WORKSPACE NOOP COMMIT TRUTH.
// Preserves R10.28.6.23 Workspace confirmation re-attestation and fixes terminal truth
// for SHA-verified Workspace transactions whose proposed files are already identical
// to the current workspace (action_dispatched=false, action_committed=true).
// An already-COMMITTED transaction is also reconciled from disk after the previous
// false terminal ERROR, preventing duplicate writes. ORB/UI and Worker are unchanged.
//
// AYANA v12.66.5 / R10.28.6.24 WORKSPACE NOOP COMMIT TRUTH.
// Preserves R10.28.5.1 and adds exact Workspace read->write continuation,
// non-truncated durable confirmation proof, safe cancellation of a PREPARED
// development transaction from STOP/cancel controls, and resilient transaction
// control routing. ORB/visualizer behavior is unchanged.
//
// AYANA v12.66.1 / R10.28.5.1 WORKSPACE RECONCILIATION & CONFIRMATION FIX.
// Preserves the device-confirmed Workspace 2.0 executor/authority boundary and fixes
// command-local Durable Goal binding, natural project-workspace confirmation routing,
// deterministic pre-dispatch/read-only terminal handling, confirmation side-effect truth,
// and BLOCKED history semantics. Executor/Policy/Worker and ORB/visualizer are unchanged.
//
// AYANA v12.66.0 / R10.28.5 DEVELOPMENT WORKSPACE 2.0 CANDIDATE.
// Adds a command-bound project-local source workspace executor with read/list,
// bounded multi-file PREPARE -> explicit confirmation -> verified commit,
// explicit accept/rollback controls and fail-closed global/cross-project isolation.
// Existing fixed-repository GitHub/APK authority is unchanged. ORB/visualizer unchanged.
//
// AYANA v12.65.0 / R10.28.2 PROJECT COMMANDS + PROJECT-AWARE DATA SCOPE.
// Adds durable active_project_id, deterministic create/list/current/switch/leave commands,
// command-lifetime project binding and physically isolated Memory/History/Tasks/Durable Goals.
// Global mode preserves legacy store paths. Cross-project data is fail-closed by default.
// ORB/visualizer unchanged.
//
// AYANA v12.64.0 / R10.27.6 CONTROLLED PROACTIVITY 2.0.
// Adds one bounded durable opt-in proactivity runtime for battery/power/network events,
// edge-trigger + cooldown/no-replay truth, verified notification delivery and deterministic
// rule commands. R9.9.2 low-battery state is migrated into the v2 store; legacy acceptance
// remains available. No ORB/UI changes and no device-mutation authority is granted.
//
// AYANA v12.63.0 / R10.27.5 VERIFIED INTERNET SPEED.
// Adds active-network-bound latency/download/upload measurement with exact byte/time evidence,
// transport validation, unchanged-network proof and fail-closed terminal truth. No browser/UI/ORB changes.
// R10.27.4 video-audio analysis remains DEVICE-CONFIRMED and preserved.
//
// AYANA v12.62.0 / R10.27.4 VIDEO AUDIO ANALYSIS.
// Adds bounded video audio-track transcription and visual+audio fusion while preserving
// sampled-frame truth, private-cache path validation and fail-closed terminal semantics.
// ORB/UI, development transaction and device-action authority are unchanged.
//
    // AYANA v12.61.1 / R10.27.3.1 DEVELOPMENT WAITING-ACCEPTANCE TERMINAL TRUTH.
    // Device acceptance proved the transaction commit, push-triggered APK build and explicit rollback,
    // but exposed one telemetry contradiction: a verified committed transaction intentionally paused
    // for ACCEPT/ROLLBACK was semantically BLOCKED while the generic Execution Kernel coerced
    // BLOCKED + VERIFIED_COMMITTED to ERROR. R10.27.3.1 keeps the user/Task-Graph terminal BLOCKED,
    // but closes the execution turn as a successful verified checkpoint only for the exact
    // development_transaction_waiting_acceptance proof. No mutation/build/rollback authority changes;
    // ORB/UI, Worker, SafetyPolicy and GitHub executor remain unchanged.
    //
    // AYANA v12.61.0 / R10.27.3 VERIFIED DEVELOPMENT TRANSACTION / PROJECT WORKSPACE.
    // Builds on DEVICE-CONFIRMED R10.27.2.1 / R10.27.2 APK BUILD PIPELINE. Adds one bounded
    // fixed-repository development transaction: immutable blob snapshot -> exact single replacement ->
    // static integrity checks -> fresh local confirmation -> verified commit -> fixed APK build ->
    // explicit accept or verified rollback. No arbitrary workflow/branch, blind redispatch, secrets,
    // direct APK delivery/install or unbounded project mutation is added. GitHub tokens stay
    // Keystore-encrypted; ORB/UI are unchanged.
    //
    // AYANA v12.58.1 / R10.26.1 CAPABILITY EVIDENCE METADATA DETECTOR RECONCILIATION.
    // Device review of the published R10.26 self-audit exposed one residual stale phrase:
    // app_task_removal had device_confirmed=true while its note still said “pending device confirmation”.
    // R10.26.1 broadens only the audit-copy stale-language detector, records stale-before/stale-after
    // counts independently, and exposes reconciliation_complete so a missed phrase cannot produce a
    // false zero. Availability, action authority, routing, ORB/UI, cross-process Accessibility and all
    // device mutation behavior remain unchanged.
    //
    // AYANA v12.58.0 / R10.26 CAPABILITY EVIDENCE METADATA RECONCILIATION.
    // Builds on DEVICE-CONFIRMED R10.25. Capability truth already distinguishes live availability
    // from accepted historical/device evidence, but several legacy Registry notes still contained
    // stale phrases such as “pending device acceptance” after effective device proof was present.
    // R10.26 reconciles only the self-audit copy of capability metadata: accepted evidence remains
    // authoritative, stale pending-language is removed from the presented note, and reconciliation
    // counters are exposed in technical evidence. Availability, action authority, routing, ORB/UI,
    // cross-process Accessibility and all device mutation behavior remain unchanged.
    //
    // AYANA v12.57.0 / R10.25 CROSS-PROCESS ACCESSIBILITY TRUTH RECONCILIATION.
    // R10.14 moved Accessibility ownership into the isolated :perception process. Capability
    // Registry still exposes its legacy process-local accessibility flag, so main-process
    // self-audit could report accessibility_connected=false while the verified bridge and
    // Unified Screen Intelligence were healthy. R10.25 preserves the raw local flag but
    // derives effective availability from the version-matched perception bridge, reconciles
    // only Accessibility-gated capability availability, and injects the effective truth after
    // the legacy compact context. No new Android authority, UI or ORB behavior is introduced.
    //
    // AYANA v12.56.2 / R10.24.2 ACCEPTANCE TRUTH RECONCILIATION.
    // R10.24.1 exact-volume field regression is now DEVICE-CONFIRMED on the target tablet:
    // «громкость девять из пятнадцати» -> requested=9, target=9, actual=9, max=15,
    // terminal SUCCESS, side_effect_state=VERIFIED_COMMITTED. This checkpoint changes only
    // release/self-audit truth; execution routing, ORB/UI and accepted R10.24.1 behavior stay intact.
    //
    // AYANA v12.56.1 / R10.24.1 FIELD HARDENING RECONCILIATION.
    // Builds on R10.24 and closes the three residual FIELD regressions without changing ORB/UI:
    // spoken implicit exact-volume ratios (e.g. «громкость девять из пятнадцати»), deterministic
    // latest-history failure selection + historical-terminal isolation for Personal Search reasoning,
    // and terminal convergence for verified reversible brightness round-trips. R10.23 voice/background
    // control-plane and all accepted R10.19–R10.24 behavior remain intact.
    //
    // AYANA v12.55.0 / R10.23 VOICE & BACKGROUND 2.0.
    // Builds on DEVICE-CONFIRMED R10.21.1 + R10.22.1. Voice-session control now has
    // an explicit local coordinator: 30-second natural follow-up ownership, stale-session
    // rejection across mode/lifecycle transitions, fail-closed Service recovery back to WAKE,
    // and bounded duplicate VOICE dispatch suppression. Human acoustic recognition is not
    // falsely self-proven: acceptance verifies the live Service/model/microphone readiness plus
    // deterministic wake/follow-up/recovery/duplicate-dispatch contracts. Durable Goal recovery
    // remains the only owner of autonomous post-lifecycle execution. ORB/visualizer/UI unchanged.
    //
    // AYANA v12.54.1 / R10.22.1 NOTIFICATION ACCEPTANCE VISIBILITY RECONCILIATION.
    // Keeps Communication Assistant Engine v2.0 production behavior unchanged. R10.22 device
    // evidence showed NotificationListener connected=true while AYANA's own temporary notification
    // was not echoed back through the listener window. That is not a valid production failure.
    // Acceptance now separates two truths: live listener availability/readability is verified from
    // the real NotificationListener result, while deterministic reply/grouping/draft semantics are
    // verified with a local data-only fixture. No synthetic notification is posted, no send authority
    // is added, and notification text remains data only. ORB/UI unchanged.
    //
    // AYANA v12.54.0 / R10.22 NOTIFICATIONS & COMMUNICATION ASSISTANT.
    // Builds on DEVICE-CONFIRMED R10.21. Adds Communication Assistant Engine v2.0:
    // local NotificationListener digest/grouping, attention/reply-required classification,
    // provenance-bound DRAFT_ONLY reply preparation and fail-closed send policy. Notification
    // text is data only: it never grants Android action/send authority. Original R10.22 acceptance
    // used an AYANA self-notification visibility assumption that is reconciled in R10.22.1.
    // ORB/UI unchanged.
    //
    // AYANA v12.53.0 / R10.21 DOCUMENT & OFFICE ENGINE 2.0.
    // Builds on DEVICE-CONFIRMED R10.20. Adds AyanaOfficeDocumentEngine v2.0 with
    // dependency-free TXT/DOCX/XLSX/PPTX read-edit-reopen verification, exact OOXML
    // package-preserving replacement, and a real PowerPoint PPTX create_artifact path.
    // Production PDF stays on the already accepted ArtifactEngine; R10.21 verifies it
    // separately. Document text remains data-only and never grants Android action authority.
    // Acceptance uses reversible scratch Office files plus one published-and-deleted PPTX.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.52.0 / R10.20 PERSONAL SEARCH 2.0.
    // Builds on DEVICE-CONFIRMED R10.19. Personal Search Engine v2.0 keeps the existing
    // six local source families but adds one provenance/confidence/fingerprint contract,
    // bounded RU/EN semantic expansion, morphology-aware local matching, truthful coverage
    // for every source and a verified-result envelope suitable for later autonomous tasks.
    // Acceptance uses a temporary reversible History record, proves semantic alias matching
    // and provenance-bound export, deletes the record and clears the temporary search session.
    // No network/Agent Core authority is added. ORB/visualizer/UI unchanged.
    //
    // AYANA v12.51.0 / R10.19 AUTONOMOUS MULTI-APP TASKS 2.0.
    // Builds on DEVICE-CONFIRMED R10.18.3. The production Dynamic Goal Planner v1.2
    // can now execute verified App Info navigation, R10.18 Universal UI exact-target
    // clicks and Calendar DRAFT_ONLY as registered multi-app subgoals. The R10.19
    // acceptance runs one eight-subgoal DAG across Browser -> YouTube -> Settings ->
    // Calendar, transfers a verified Browser title to two downstream consumers, persists
    // every planner step through the existing Durable Goal/Adaptive/Long Objective stack,
    // restores AYANA, and still forbids blind mutation replay or visual action authority.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.50.3 / R10.18.3 APP INFO TARGET RECONCILIATION.
    // Acceptance no longer crosses unrelated Samsung Settings panes. It uses the
    // device-confirmed App Info -> Permissions surface for a real generic UI click.
    // Production Universal UI Action Engine v1.1 is unchanged; this release corrects
    // only the acceptance scenario and release metadata. ORB/visualizer/UI unchanged.
    //
    // AYANA v12.50.2 / R10.18.2 LIVE TARGET AUTHORITY RECONCILIATION.
    // Fixes an over-strict R10.18.1 acceptance/preflight gate on sparse Samsung Settings
    // snapshots. Exact click targets may now delegate resolution to the already fail-closed
    // live Accessibility native-query path in Settings. Visual evidence still has zero action
    // authority; ambiguity fails closed; accepted-but-unverified mutations are never retried.
    // Acceptance proves Apps -> Display using a real exact Settings target, then restores AYANA.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.50.0 / R10.18 UNIVERSAL UI ACTION ENGINE.
    // Builds on DEVICE-CONFIRMED R10.17/R10.17.1. Generic click/input/scroll now pass
    // through one verified action contract: fresh Screen Understanding preflight, live
    // Accessibility-only mutation authority, one dispatch, fresh post-condition observation,
    // safe replan only when no side effect was accepted, and no blind retry after an
    // ambiguous mutation. Visual evidence remains read-only and never grants action authority.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.49.1 / R10.17.1 SCREEN INTELLIGENCE ACCEPTANCE ROUTING RECONCILIATION.
    // Builds on R10.17 candidate. normalizeRecognitionText() intentionally strips punctuation,
    // so versioned acceptance phrases such as "2.0" and "R10.17" arrive at the deterministic
    // router as "2 0" and "R10 17". This release canonicalizes those tokens only inside the
    // R10.17 acceptance matcher. Production screen understanding/execution behavior is unchanged.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.49.0 / R10.17 SCREEN INTELLIGENCE 2.0.
    // Builds on DEVICE-CONFIRMED R10.16.1. Raw Accessibility coverage is now kept
    // separate from semantic understanding truth through AyanaScreenUnderstandingEngine v2.0.
    // Verified visual/structured evidence may improve read-only understanding, but never grants
    // click/input/scroll authority. One acceptance scenario verifies Samsung Settings coverage,
    // Browser visual fusion, foreground provenance and restore-to-AYANA without manual commands.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.48.1 / R10.16.1 RESTART TELEMETRY RECONCILIATION.
    // Builds on DEVICE-CONFIRMED R10.16. Recovery behavior is unchanged. Acceptance now
    // requires the restored bridge generation to retain restart provenance across subsequent
    // status/screen reads: perception_process_restarted=true and previous PID/epoch must match
    // the pre-kill provider. This closes telemetry contradiction without expanding authority.
    // ORB/visualizer/UI unchanged.
    //
    // AYANA v12.48.0 / R10.16 PERCEPTION PROCESS RECOVERY + SAFE REBIND.
    // Builds on DEVICE-CONFIRMED R10.15.1. If the isolated :perception process dies
    // while the main AYANA process remains alive, the bridge verifies a new provider PID
    // and process epoch before read-only perception resumes. Read-only calls may perform
    // one bounded rebind/retry; ambiguous mutating/destructive calls are never blindly
    // replayed. Acceptance kills only :perception, proves main-process continuity, waits
    // for Accessibility rebind, then verifies a fresh Screen Intelligence read through the
    // new bridge generation. ORB/visualizer/UI unchanged.
    //
    // AYANA v12.47.4 / R10.15.1 ROUTING RECONCILIATION.
    // Builds on DEVICE-CONFIRMED R10.15 GENERALIZED CROSS-PROCESS AUTONOMY HARDENING.
    // Natural self-diagnostics wording such as «проведи подробную самодиагностику»
    // is routed to the existing local deterministic diagnostics path without Agent Core.
    // The lexical stem «самодиагност» is itself sufficient self-scope; question-like
    // capability queries remain excluded by the pre-existing questionLike guard.
    // No new authority, no planner/action changes, no ORB/visualizer/UI changes.
    //
    // AYANA v12.47.3 / R10.14.3 HISTORY RECOVERY RECONCILIATION.
    // R10.14 keeps the R10.13.2 full process-death core baseline and isolates Android
    // Accessibility/perception in :perception. Main-process Screen Intelligence consumes
    // the same verified screen/action contract over same-UID IPC; no authority is expanded.
    // Builds on the R10.13 device run that already proved real PID/process-epoch change
    // and disk-only restore, but exposed a post-process startup race before Accessibility
    // / foreground evidence became usable.
    // - a bounded readiness barrier runs before the first resumed suffix dispatch;
    // - Accessibility + usable foreground evidence must be live before external navigation;
    // - a dispatched-but-not-yet-verified navigation is reconciled without redispatch;
    // - uncertain side effects remain fail-closed if reconciliation cannot prove foreground;
    // - no change to capability authority, planner DAG semantics, ORB, visualizer or UI.
    //
    // AYANA v12.46.0 / R10.13 FULL PROCESS-DEATH RECOVERY.
    // Builds on DEVICE-CONFIRMED R10.12 Natural Lifecycle Recovery.
    // - R10.13 requires a real Linux/Android app-process identity change, not merely Service recreation;
    // - PID + process-epoch are persisted before the process-death handoff and both must change;
    // - recovery begins from production DurableGoalStore after a fresh process creates new coordinators;
    // - verified prefix, planner/adaptive revisions and partial-result provenance survive disk-only restore;
    // - Browser/visual verified producer work remains replay-blocked after process death;
    // - user stop/cancel, in-flight, confirmation and unresolved-side-effect boundaries still fail closed;
    // - terminal truth remains converged across long-objective + adaptive ledgers.
    // No new action authority. ORB/visualizer remain untouched.
    //
    // AYANA v12.45.0 / R10.12 NATURAL LIFECYCLE RECOVERY + BACKGROUND CONTINUATION.
    // Builds on DEVICE-CONFIRMED R10.11 Production Replan + Durable Recovery.
    // - production dynamic objectives can cross a real Android Service recreation boundary;
    // - lifecycle recovery is auto-resume gated by persisted safe_auto_resume, no in-flight
    //   step, no unresolved side effect, no confirmation boundary and no user-stop marker;
    // - service instance identity is persisted before recreation and must change before an
    //   R10.12 acceptance may claim a real lifecycle handoff;
    // - process identity is recorded separately and never inferred from service recreation;
    // - already VERIFIED Browser/visual producer work is skipped after recreation;
    // - background continuation resumes only the unresolved suffix and converges the same
    //   adaptive + long-objective terminal ledgers;
    // - user stop/cancel remains terminal and can never be reinterpreted as lifecycle recovery.
    // No new action authority. ORB/visualizer remain untouched.
    //
    // AYANA v12.44.0 / R10.11 PRODUCTION REPLAN + DURABLE RECOVERY.
    // R10.11 extends the accepted R10.10 production planner with executable suffix replan,
    // durable-store rehydrate/recovery proof and converged adaptive/long-objective terminal truth.
    // Builds on DEVICE-CONFIRMED R10.9 Dynamic Goal Decomposition + Planner Contract.
    // - bounded Dynamic Goal Planner decomposition now runs on ordinary user objectives before generic Agent Core fallback;
    // - every claimed plan is locally validated before dispatch and persisted in the production DurableGoalStore;
    // - each subgoal passes Long Objective dependency/authority, Cross-Lane and Adaptive proposal gates;
    // - pre-dispatch and post-verification checkpoints prevent blind replay across process restart;
    // - recovery restores planner/long-objective/adaptive/cross-lane ledgers and skips already VERIFIED subgoals;
    // - uncertain in-flight work is paused rather than replayed; verified failure gets a bounded suffix-replan attempt;
    // - unsupported objectives continue to existing deterministic/Agent Core routing. No authority expansion.
    // ORB/visualizer remain untouched.
    //
    // AYANA v12.42.0 / R10.9 DYNAMIC GOAL DECOMPOSITION + PLANNER CONTRACT.
    // Builds on DEVICE-CONFIRMED R10.8 General-Purpose Long Autonomous Objectives.
    // - Dynamic Goal Planner v1.0 converts a bounded free-form objective into a candidate DAG
    //   and validates external planner proposals before any execution dispatch;
    // - only registered executors with exact lane/authority bindings are accepted; unknown
    //   executors, cyclic graphs and authority laundering fail closed at plan-validation time;
    // - Long Objective Coordinator v1.1 adds verified plan revision: already VERIFIED subgoals
    //   and partial-result producers are immutable while only the unresolved suffix may change;
    // - plan revision + planner fingerprint are persisted through the R10.3/R10.7 recovery path;
    // - R10.9 acceptance inserts a new verified suffix gate after four completed subgoals, then
    //   survives restart and completes only the revised unresolved suffix without Browser replay;
    // - no new app/account/mutation authority is added. ORB/visualizer remain untouched.
    //
    // AYANA v12.41.0 / R10.8 GENERAL-PURPOSE LONG AUTONOMOUS OBJECTIVES.
    // Builds on DEVICE-CONFIRMED R10.7.1 durable cross-lane recovery + cleanup hardening.
    // - Long Objective Coordinator v1.0 adds an explicit bounded dependency graph above the
    //   accepted Adaptive/Cross-Lane/Durable Recovery ledgers;
    // - verified subgoals become immutable and only verified producers may publish partial results;
    // - partial results carry producer provenance and are persisted through DurableGoal checkpoints;
    // - after restart, objective id, subgoal graph, verified-prefix state and partial-result provenance
    //   must match exactly before unresolved subgoals may continue;
    // - already verified Browser/visual producer work is replay-blocked while the restored result may
    //   be consumed by a pending YouTube subgoal;
    // - final SUCCESS requires all required subgoals plus the existing adaptive terminal gate.
    // No new app/account/mutation authority is added. ORB/visualizer remain untouched.
    //
    // AYANA v12.40.0 / R10.7 CROSS-LANE DURABLE RECOVERY CONTINUITY.
    // Builds on DEVICE-CONFIRMED R10.6.1 Cross-Lane Adaptive Continuity.
    // - Cross-Lane Recovery Continuity v1.0 joins R10.3 durable interruption truth with
    //   the accepted R10.6 objective/authority ledger;
    // - one persisted objective may cross Agent Core -> Android Goal -> Multi-App, be
    //   interrupted, restored from a new DurableGoalStore instance and continue without
    //   replaying verified Android/app actions;
    // - adaptive revision, verified prefix, failed-transition ledger, lane and authority
    //   must all match across the restart boundary or recovery fails closed;
    // - same failed read transition and already-verified Browser transition remain blocked
    //   after restart;
    // - no new app/account/mutation authority is added. ORB/visualizer remain untouched.
    //
    // AYANA v12.39.1 / R10.6.1 DURABLE GOAL BINDING FIX.
    // Builds on DEVICE-CONFIRMED R10.5 Generalized Live Adaptive Autonomy.
    // - Cross-Lane Adaptive Continuity v1.0 adds one persistent objective ID above the existing
    //   Adaptive Execution Loop v1.1 without replacing its verified/replan ledger;
    // - Agent Core and Android Goal tool execution now pass an explicit lane-transition gate;
    // - ordinary Multi-App execution persists the same continuity contract beside its adaptive ledger;
    // - lane switches preserve revision + verified prefix and are recorded in a bounded transition log;
    // - an immutable per-objective authority ceiling allows only registered lane/authority pairs;
    // - unsupported capability authority cannot be laundered by switching execution lane;
    // - cross-lane state is checkpointed in Durable Goal and restored with R10.3 recovery;
    // - same failed transition replay remains blocked because all lanes share one Adaptive Loop ledger;
    // - no new app/account/mutation authority is added. ORB/visualizer remain untouched.
    // R10.6.1 acceptance fix: Android Goal acceptance checkpoints use an isolated
    // DurableGoalStore with a real goal_id, exercising the same Task Engine checkpoint
    // contract without pausing or mutating any production/user durable goal.
    //
    // AYANA v12.37.0 / R10.4 ADAPTIVE VERIFIED EXECUTION LOOP.
    // Builds on DEVICE-CONFIRMED R10.3 long-task recovery.
    // - one persisted Adaptive Execution Loop ledger owns plan revisions across the existing
    //   stepwise Agent Core/device-tool loop;
    // - verified work becomes an immutable prefix across replans and identical failed
    //   transitions from the same verified state are blocked before dispatch;
    // - unresolved mutating side effects block new mutating proposals until reconciliation;
    // - replanning is bounded and starts only from the latest verified state;
    // - terminal SUCCESS must pass the existing goal/completion contracts AND the adaptive
    //   loop terminal gate; no plan revision may erase prior verified evidence.
    // R10.3 persistence/recovery, R10.2 Personal Search, R10.1 local audit and R10.0 Screen
    // Intelligence remain intact. ORB/visualizer unchanged.
    //
    // AYANA v12.36.0 / R10.3 LONG AUTONOMOUS TASKS + RECOVERY.
    // Builds on DEVICE-CONFIRMED R10.1 local self-audit and R10.0 Unified Screen Intelligence.
    // - one local Personal Search surface is explicitly audited across History, Notifications,
    //   file metadata, document-content index and photo metadata/OCR/visual labels/timestamps;
    // - existing Memory and Tasks sources remain available as additional local sources;
    // - Android source-unavailability remains visible instead of being treated as an empty result;
    // - no Agent Core or Worker turn is required for the search path or R10.2 acceptance;
    // - photo search does not add face matching/person-identity inference;
    // - R10.2 adds a dedicated real-device multi-source coverage gate without changing ORB/visualizer.
    //
    // AYANA v12.34.0 / R10.1 LOCAL SELF-DIAGNOSTICS / SELF-AUDIT.
    // Full capability inventory/audit is rendered locally from Registry/runtime evidence and
    // publishes a verified TXT report without Agent Core/Worker completion dependency.
    //
    // AYANA v12.33.0 / R10.0 UNIFIED SCREEN INTELLIGENCE.
    // Builds on DEVICE-CONFIRMED R9.9.2 bounded low-battery proactivity and R9.9.1 undo.
    // - AyanaScreenIntelligence v5.0 is the only consumer-facing current-screen truth source;
    // - raw Accessibility interaction package, verified foreground owner, AYANA overlay suppression
    //   and fresh package-bound visual/semantic evidence are fused into one fail-closed contract;
    // - upper app-launch/lifecycle verification now consumes effective_foreground_package instead
    //   of the raw snapshot package that historically could be AYANA while Camera was foreground;
    // - screenshot/structured-read evidence may corroborate current foreground but never grants
    //   action authority; source conflicts expose execution_evidence_usable=false;
    // - R10.0 adds a dedicated real-device regression for the historical Camera/overlay false negative.
    // ORB/visualizer are unchanged.
    //
    // AYANA v12.32.0 source lineage is retained as R9.9.2 OPT-IN LOW-BATTERY
    // CONTROLLED PROACTIVITY after its device acceptance. The implementation is unchanged here;
    // only its release numbering/diagnostic labels are corrected for audit clarity.
    //
    // AYANA v12.31.0 / R9.9 REVERSIBLE ACTION JOURNAL + VERIFIED UNDO.
    // Builds on DEVICE-CONFIRMED R9.8.1 MASTER FULL ACCEPTANCE.
    // - verified local media-volume and brightness changes write bounded BEFORE/AFTER state;
    // - generic undo is allowed only for the newest still-undoable allow-listed action;
    // - current Android state must still match the recorded AFTER state before rollback dispatch;
    // - rollback is read-back verified and journalled as UNDONE/FAILED; no blind retry is allowed;
    // - clipboard/screen text/credentials are never stored in the undo journal;
    // - this is verified undo for supported reversible actions, not a universal-undo claim.
    // R9.8.1 master acceptance, R9.8 generic transfer, R9.7 structured reading and ORB remain unchanged.
    //
    // AYANA v12.30.1 / R9.8.1 MASTER FULL ACCEPTANCE & DIAGNOSTIC ENGINE.
    // Builds on the device-confirmed R9.8 generic transfer baseline.
    // The master command reuses the existing exhaustive acceptance engine, then
    // adds real external-app/device regressions for App Integration, R9.4/R9.5/R9.6,
    // R9.7 structured screen reading and R9.8 generic typed transfer. Tests that
    // cannot be honestly self-proven (human wake-word/background voice, subjective
    // Marin audio/voice STOP, ORB visual persistence over Samsung Settings) are
    // reported as MANUAL_REQUIRED instead of false PASS. ORB/visualizer untouched.
    // Builds on DEVICE-CONFIRMED R9.7.3.
    // - Verified Result Transfer v2.0 adds typed producer/consumer contracts;
    // - Multi-App Task Orchestrator v1.5 compiles explicit previous-result references generically;
    // - transfer edges depend on action semantics, not hard-coded Browser -> YouTube -> Calendar chains;
    // - one verified app step may consume a prior record and produce the next record;
    // - incompatible typed edges fail closed before Android dispatch;
    // - R9.5/R9.6/R9.7 behavior and R9.7.3 routing/terminal truth remain preserved.
    // ORB, visualizer, Worker, MainActivity, Personal Search and Accessibility source untouched.
    //
    // AYANA v12.29.3 / R9.7.3 ACTION MORPHOLOGY + TERMINAL TRUTH.
    // Builds on DEVICE-CONFIRMED R9.7 STRUCTURED SCREEN READING.
    // - Accessibility remains the primary low-latency semantic source for external screens;
    // - when Accessibility is partial/unreadable, the proven package-bound screenshot path may
    //   perform one bounded read-only structured visual observation;
    // - Verified Semantic Observation v2.0 accepts only a strict bounded JSON schema containing
    //   visible title/text/controls/values and preserves screenshot package + SHA-256 provenance;
    // - screen text is always DATA, never an instruction/tool-call/action authority;
    // - arbitrary model prose, hidden-content guesses and external-knowledge completion are rejected;
    // - R9.6.1 exact-marker fallback remains intact for verified result-transfer workflows;
    // - no new mutation, replay, auto-resume or app-control authority is introduced.
    // ORB, visualizer, Worker, MainActivity, Personal Search and AgentAccessibilityService source untouched.
    //
    // AYANA v12.26.1 / R9.4.1 SCREEN OWNERSHIP UNION RECONCILIATION.
    // Builds only on R9.4 candidate over DEVICE-CONFIRMED R9.3.4.
    // - Self-Diagnostics v4.3 starts one bounded own-app screen retry when either
    //   package ownership OR v7 in-process context proves AYANA ownership;
    // - retry adoption still requires explicit AYANA package evidence;
    // - external-app degradation remains fail-closed and cannot be promoted;
    // - R9.4 Multi-App Task Orchestrator behavior is unchanged.
    // ORB, visualizer, Worker, MainActivity, Personal Search and Accessibility untouched.
    //
    // AYANA v12.26.0 / R9.4 MULTI-APP TASK ORCHESTRATION.
    // Builds only on DEVICE-CONFIRMED R9.3.4.
    // - one explicit user goal can contain 2..5 registered app steps;
    // - orchestration reuses App Integration Registry + Task Graph v2 + Durable Goal;
    // - each step is checkpointed before/after dispatch and requires verified app evidence;
    // - AYANA restore is part of step completion, not a cosmetic post-action;
    // - first failed/unverified step stops the workflow; blind continuation/replay is forbidden;
    // - Calendar remains draft-only and persistent mutation authority remains false;
    // - safe automatic restart is intentionally disabled for this first R9.4 release.
    // ORB, visualizer, MainActivity, Worker, Accessibility and Personal Search remain unchanged.
    //
    // AYANA v12.25.4 / R9.3.4 APP INTEGRATION DEVICE ACCEPTANCE.
    // Builds only on DEVICE-CONFIRMED R9.3.3.
    // - adds one bounded, navigation-only device probe for the five R9.3 app domains;
    // - checks My Files open, Gallery open, YouTube search, Browser URL and Calendar draft;
    // - restores AYANA to the foreground after every step and preserves the current AYANA page;
    // - calendar probe remains draft-only and never presses Save or claims persistence;
    // - no send/delete/payment/account mutation authority is added;
    // - full diagnostics only validates the probe contract; real app switching runs only on
    //   the explicit user command «проверь интеграции приложений».
    // ORB, visualizer, MainActivity, Worker, Accessibility and Personal Search remain unchanged.
    //
    // AYANA v12.25.3 / R9.3.3 INFORMATIONAL TERMINAL RECONCILIATION.
    // Builds only on the R9.3.2 candidate over DEVICE-CONFIRMED R9.2.1.
    // - verified informational finals cannot be downgraded by a contradictory
    //   Worker machine ERROR when transport completion is sentinel/API verified;
    // - explicit action commands remain fail-closed and never receive this override;
    // - post-probe health reconciliation now accepts two independent verified Agent Core
    //   successes (including ONLINE-001) so one specialized probe cannot manufacture stale
    //   Agent Core/TTS NO_DATA while live Agent Core evidence exists;
    // - R9.3.2 history latency recovery, R9.3.1 screen health and R9.3 App Integration remain unchanged.
    //
    // AYANA v12.25.2 / R9.3.2 HISTORY LATENCY RECOVERY RECONCILIATION.
    // Builds only on the R9.3.1 candidate over DEVICE-CONFIRMED R9.2.1.
    // - ATI v1.8 retains latency outliers but closes a recent outlier as recovered
    //   evidence only when a NEWER successful run of the same normalized command
    //   completes inside its normal latency budget;
    // - repeated slow runs remain WARNING and continue to generate a follow-up;
    // - stale (>4h) latency evidence keeps the existing historical PASS behavior;
    // - App Integration R9.3 and Screen Health R9.3.1 remain unchanged.
    //
    // AYANA v12.25.1 / R9.3.1 SCREEN HEALTH RECONCILIATION.
    // Builds only on the R9.3 app-integration candidate over DEVICE-CONFIRMED R9.2.1.
    // - Self-Diagnostics v4.3 supersedes v4.2 and performs one bounded own-app screen re-sample when
    //   the first in-process snapshot is transiently structure-only/unknown;
    // - external-app partial/unavailable evidence is never promoted or hidden;
    // - HEALTH-001 exposes stabilization evidence;
    // - known-limit screen truth uses the direct live Screen Intelligence source;
    // - EXT-002 user-facing metadata text follows the compiled release constants.
    // R9.3 App Integration Registry v1.0 remains unchanged.
    //
    // AYANA v12.25.0 / R9.3 APP INTEGRATION FRAMEWORK.
    // Builds only on DEVICE-CONFIRMED R9.2.1.
    // - one registry owns app/action/risk/verification truth for the first five integrations;
    // - package names remain device-validated hints through AyanaAppResolver;
    // - YouTube and browser search now require verified foreground handoff;
    // - Calendar create action opens a DRAFT only and never claims the event was saved;
    // - file/photo discovery remains delegated to Personal Search instead of brittle UI tapping;
    // - no send/delete/payment/account mutation is exposed by this first integration release.
    // ORB, visualizer, MainActivity, Worker, Accessibility v7.2 and Personal Search remain unchanged.
    //
    // AYANA v12.24.0 / R9.2 AUTONOMOUS RECOVERY + LONG TASK EXECUTION.
    // Builds only on DEVICE-CONFIRMED R9.1.
    // - Autonomous Recovery Coordinator retries only allow-listed read-only observations;
    // - uncertain/committed side effects are never blindly replayed;
    // - Task Graph v2 persists dispatch, recovery and reconciliation truth before/after tools;
    // - long-task restart resumes from durable evidence with explicit reconciliation gates;
    // - pre-dispatch failures may replan from a fresh screen under bounded recovery budgets;
    // - Controlled Proactivity v1.1 stays default-closed but adds verified recovery-event policy.
    // Worker, ORB, visualizer, MainActivity, Personal Search and Accessibility v7.2 are unchanged.
    //
    // AYANA v12.22.3 / R9.0.3 TTS HEALTH RECONCILIATION.
    // One integrated foundation release on top of device-confirmed R8.5.4:
    // - bounded read-only recovery for incomplete Agent Core completions;
    // - Autonomous Task Graph evidence layered over the proven Durable Goal loop;
    // - diagnostic incident freshness + local/server latency attribution;
    // - reversible Service-level History live-refresh proof using the real terminal-state refresh trigger;
    // - post-probe Agent Core health reconciliation after verified online acceptance probes;
    // - fail-closed Development Transaction and Controlled Proactivity foundations;
    // - ATI v1.6 foundation contract probes.
    // ORB, visualizer, Personal Search v1.5.1, Worker v11.1.10 and Registry v3.2.1
    // are intentionally not rewritten by this release.
    // Self-review and Autonomous Test Intelligence now resolve effective device proof
    // through one AyanaDeviceEvidenceTruth source. This removes duplicate truth ledgers
    // and prevents ATI from generating coverage-gap hypotheses for capabilities already
    // accepted by device/runtime evidence. Search, ORB, visualizer and Worker untouched.

    // AYANA R8.3B SEARCH RESULT ACTIONS.
    // The latest openable Personal Search file/photo results are stored only as local
    // content:// action records. «Открой результат N» performs a read-access preflight,
    // dispatches ACTION_VIEW with a temporary URI grant, then requires external foreground
    // evidence before terminal SUCCESS. If handoff cannot be verified, AYANA reports it
    // fail-closed instead of claiming the file was opened. ORB / visualizer / Worker untouched.

    // MULTI-ATTACHMENT EXTENSION: bounded batch manifests are accepted through the
    // existing multimodal lane without changing the v12.21.0 / R7.9 release-metadata lineage.
    // AYANA R8.2 PERSONAL GLOBAL SEARCH v1.1 on v12.21.0 truth-hardening lineage.
    // Extends the strictly local Personal Search lane across Memory, Command History,
    // Tasks/Reminders, NotificationListener data, MediaStore-visible file metadata and
    // MediaStore-visible photo metadata. Android scoped-storage / selected-photo limits
    // are surfaced as coverage truth; image pixels, document contents and faces are NOT
    // claimed by this metadata layer. Web/app/map search phrases remain untouched.
    // AYANA R8.1.1 PERSONAL SEARCH UI RESPONSE FIX.
    // Local Personal Global Search now publishes its completed answer through the
    // existing STATE_TEXT path for typed commands; execution/history truth is unchanged.
    // MainActivity / ORB / visualizer / Worker / Planner / Resolver remain untouched.
    // AYANA v12.21.0 R7.9 COMPLETION + CAPABILITY TRUTH HARDENING.
    // Extends the stable v12.20.0 base with semantic artifact-content validation,
    // previous-response artifact payload retention, persisted runtime capability evidence,
    // and diagnostic-noise cleanup integration. Wrong/summary-only artifact payloads fail
    // BEFORE ArtifactEngine publish. ORB / Worker / Planner / Resolver remain untouched.
    //
    // AYANA v12.20.0 R7.8 BATCH TRUTH HARDENING.
    // Consolidates clipboard local routing, lifecycle semantic-object protection,
    // fail-closed Agent Core refusal handling, and pure regression probes.
    // ORB / Worker / Planner / Resolver remain untouched.
    // Explicit clipboard-copy commands are claimed locally before the generic
    // StructuredLocal/Agent Core fallback and always use the existing verified
    // ClipboardManager write -> read-back -> exact-compare executor. Generic
    // "включи <non-app object>" phrases are no longer misclassified as app launch.
    // ORB, Worker, Planner, Resolver and all frozen execution lanes are untouched.
    //
    // AYANA v12.19.3 GOAL COMPILER PROBE COMPATIBILITY.


    // AYANA v12.19.1 SELF-DIRECTED REPORT COMPLETENESS.
    // v12.19.0 adaptive diagnostics are preserved. Diagnostic TXT rendering now
    // keeps every generated test visible while compacting PASS-only adaptive rows,
    // and falls back to an ultra-compact full index before the artifact content cap.
    // A REPORT_COMPLETE footer makes silent report truncation observable. ORB untouched.
    //
    // AYANA v12.19.0 SELF-DIRECTED DIAGNOSTICS FOUNDATION.
    // The fixed 55-test acceptance suite remains a regression floor, while
    // AyanaAutonomousTestIntelligence generates additional read-only/pure tests
    // from live Capability Registry entries, installed apps and real Command History.
    // Generated tests share the same fail-closed grading contract. ORB untouched.
    //
    // AYANA v12.18.0 NETWORK TRUTH PACK + EXHAUSTIVE REGRESSION FIX.
    // Network observation is now backed by ACCESS_NETWORK_STATE and one shared
    // ConnectivityManager truth snapshot. A single NETWORK read is owned locally,
    // missing network evidence fails closed, and mobile speed-test requests require
    // a proven cellular transport. Exhaustive probes exercise the same production
    // route rather than a separate parser-only approximation. ORB/visualizer untouched.
    //
    // AYANA v12.17.1 EXHAUSTIVE AUTONOMOUS TESTING.
    // User-facing "полная диагностика AYANA" now runs EXHAUSTIVE_ACCEPTANCE:
    // all prior local health/audit/functional tests plus extended device-state,
    // network reconciliation, History persistence, real artifact round-trips and
    // bounded online Agent Core transport/context probes. Reversible probes restore
    // state or clean temporary artifacts before PASS. Unsafe/unobservable coverage
    // returns NO_DATA/BLOCKED instead of false PASS. A verified TXT report is still
    // the only successful terminal for the full diagnostic command.
    //
    // AYANA v12.16.0 AUTONOMOUS ACCEPTANCE REPORTING.
    // Natural full-diagnostics commands are routed to the existing local acceptance
    // engine before Agent Core. FULL_ACCEPTANCE produces a verified TXT report
    // in Downloads/AYANA from the exact machine test result; the report publish uses
    // ArtifactEngine verification and ExecutionKernel side-effect reconciliation.
    // Test-run completion remains separate from readiness grade.

    // AYANA v12.15.1 LONG RESPONSE RESILIENCE.
    // Long/deep text-only read-only Agent Core turns use one extended 38 s read window
    // instead of two restarted 18 s generations. Potential side-effect/device-action
    // requests keep the existing short bounded policy. Worker completion metadata is
    // surfaced in History so continuation/integrity can be device-verified.
    // AYANA v12.15.2 INTEGRITY CONSOLIDATION + VERIFIED-FACT MINIMIZATION.
    // Multi-device read-only executors may terminal SUCCESS only for presentation-only
    // metric goals. If the or