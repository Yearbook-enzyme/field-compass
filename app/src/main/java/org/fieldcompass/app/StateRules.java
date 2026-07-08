package org.fieldcompass.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public final class StateRules {
    private StateRules() {}

    public static List<String> evidence(StateContext ctx, List<String> baseEvidence) {
        ArrayList<String> evidence = new ArrayList<>();
        evidence.add("Manual signal summary: " + ctx.signals.compactSummary());

        if (ctx.hasNote()) {
            evidence.add("Reality asking note: " + ctx.dailyNote);
        }

        evidence.addAll(ctx.passiveEvidence());
        evidence.addAll(baseEvidence);
        return evidence;
    }

    abstract static class BaseRule implements StateRule {
        @Override
        public String toString() {
            return id() + " — " + title();
        }

        protected OperatingState state(
                String name,
                String confidence,
                List<String> evidence,
                List<String> missingData,
                String doorway
        ) {
            return new OperatingState(id(), title(), reason(), name, confidence, evidence, missingData, doorway);
        }
    }

    public static final class RestRule extends BaseRule {
        public String id() { return "rule.rest.002"; }
        public String title() { return "Rest hint overrides expansion"; }
        public String reason() { return "A direct rest signal or custom rest hint should prevent the app from pushing harder."; }
        public boolean matches(StateContext ctx) { return ctx.restRequested(); }

        public OperatingState build(StateContext ctx) {
            ManualSignals signals = ctx.signals;
            return state(
                    "Rest Is Legitimate",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            signals.needsRest ? "You manually flagged a need for rest." : "A custom check-in is mapped to rest.",
                            ctx.fuelSatisfied() ? "Fuel is at least partially accounted for." : "Food status is still not confirmed.",
                            ctx.movementSatisfied() ? "Movement is accounted for by check-in, steps, or custom hint." : "Movement has not been checked in yet."
                    )),
                    Arrays.asList(
                            ctx.fuelSatisfied() ? "Sleep/recovery data" : "Food status",
                            "Sleep/recovery data",
                            ctx.hasNote() ? "Whether the note can be reduced to maintenance only" : "What can be maintained without force"
                    ),
                    ctx.chooseDoorwayForRule(id(), "Choose maintenance or intentional rest. Avoid big life conclusions for now.")
            );
        }
    }

    public static final class HungryLowFuelRule extends BaseRule {
        public String id() { return "rule.low_fuel.003"; }
        public String title() { return "Hungry without fuel evidence"; }
        public String reason() { return "A hunger signal plus no fuel evidence makes body fuel the first honest missing data."; }
        public boolean matches(StateContext ctx) { return ctx.signals.hungry && !ctx.fuelSatisfied(); }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Low Fuel Possible",
                    "high",
                    evidence(ctx, Arrays.asList(
                            "You flagged hunger.",
                            "Food/fuel has not been checked in by manual or custom signal.",
                            ctx.movementSatisfied() ? "Movement is already accounted for, which may increase fuel demand." : "Movement is not yet accounted for."
                    )),
                    Arrays.asList("Food status", "Hydration", "Recent exertion"),
                    ctx.chooseDoorwayForRule(id(), "Eat something dense or hydrate, then reassess before judging your energy.")
            );
        }
    }

    public static final class InputSaturationRule extends BaseRule {
        public String id() { return "rule.input_saturation.002"; }
        public String title() { return "Input saturation detected"; }
        public String reason() { return "Manual input flags, custom hints, or high recent usage should resolve toward reducing input before analysis."; }
        public boolean matches(StateContext ctx) { return ctx.inputSaturated(); }

        public OperatingState build(StateContext ctx) {
            ManualSignals signals = ctx.signals;
            return state(
                    "Input Saturation",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            signals.tooMuchInput ? "You flagged too much input." : "Input saturation came from passive/custom signals.",
                            signals.overstimulated ? "You flagged overstimulation." : "Overstimulation was not manually flagged.",
                            ctx.movementSatisfied() ? "Movement is already accounted for." : "Movement is not yet accounted for."
                    )),
                    Arrays.asList("Recent input loop", "Body arousal level", "Whether the next task is too vague"),
                    ctx.chooseDoorwayForRule(id(), ctx.movementSatisfied()
                            ? "Reduce input and write one next physical action."
                            : "Put the phone down and walk eight minutes.")
            );
        }
    }

    public static final class AvoidanceRule extends BaseRule {
        public String id() { return "rule.avoidance.003"; }
        public String title() { return "Avoidance is specific enough to shrink"; }
        public String reason() { return "Avoidance is more useful when split into vague-task, scary-task, or custom avoidance friction."; }
        public boolean matches(StateContext ctx) { return ctx.avoidancePresent(); }

        public OperatingState build(StateContext ctx) {
            ManualSignals signals = ctx.signals;
            String name = signals.scaryTask ? "Scary Task Avoidance" : signals.vagueTask ? "Vague Task Avoidance" : "Avoidance Loop";

            return state(
                    name,
                    "medium",
                    evidence(ctx, Arrays.asList(
                            signals.scaryTask ? "You flagged the task as scary." : signals.vagueTask ? "You flagged the task as vague." : "Avoidance came from manual or custom signal.",
                            ctx.fuelSatisfied() ? "Food/fuel is not the first obvious missing lever." : "Food status is still missing.",
                            ctx.movementSatisfied() ? "Movement is already accounted for." : "Movement is not yet accounted for."
                    )),
                    Arrays.asList(
                            ctx.fuelSatisfied() ? "Concrete next task" : "Food status",
                            ctx.movementSatisfied() ? "Real task friction" : "Movement status",
                            ctx.hasNote() ? "Whether the note is too large" : "What reality is asking in one sentence"
                    ),
                    ctx.chooseDoorwayForRule(id(), signals.scaryTask
                            ? "Make the task safer: do a harmless 2-minute version."
                            : signals.vagueTask
                            ? "Name the next physical action, then do only that."
                            : ctx.movementSatisfied()
                            ? "Write the next concrete step and do only that."
                            : "Move for eight minutes, then write the next concrete step.")
            );
        }
    }

    public static final class UnderstimulatedRule extends BaseRule {
        public String id() { return "rule.understimulated.002"; }
        public String title() { return "Understimulation needs embodied momentum"; }
        public String reason() { return "Understimulation without manual, passive, or custom movement evidence needs a physical doorway first."; }
        public boolean matches(StateContext ctx) { return ctx.signals.understimulated && !ctx.movementSatisfied(); }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Understimulated / Needs Momentum",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "You flagged understimulation.",
                            "Movement is not accounted for by check-in, steps, or custom hint.",
                            "A small embodied action may create enough signal to choose the next move."
                    )),
                    Arrays.asList("Movement status", "Environment friction", "Task clarity"),
                    ctx.chooseDoorwayForRule(id(), "Walk eight minutes or clean one visible surface.")
            );
        }
    }

    public static final class MomentumRule extends BaseRule {
        public String id() { return "rule.momentum.002"; }
        public String title() { return "Doorway completion created momentum"; }
        public String reason() { return "A completed doorway without active warning flags should be treated as local momentum, not a demand to escalate."; }
        public boolean matches(StateContext ctx) {
            ManualSignals s = ctx.signals;
            return s.doorwayDone && !s.scattered && !ctx.inputSaturated() && !ctx.restRequested();
        }

        public OperatingState build(StateContext ctx) {
            ManualSignals signals = ctx.signals;
            return state(
                    "Participation Momentum",
                    "high",
                    evidence(ctx, Arrays.asList(
                            "You marked a doorway complete.",
                            "No scattered-attention, input-saturation, or rest-warning override is active.",
                            signals.doorwayDoneCount > 1
                                    ? "Multiple doorway completions are stored locally."
                                    : "One doorway completion is stored locally."
                    )),
                    Arrays.asList("Which doorway helped most", "Whether momentum should continue or integrate", "Doorway feedback"),
                    ctx.chooseDoorwayForRule(id(), "Keep it small: do one more concrete action, or pause and integrate.")
            );
        }
    }

    public static final class LaunchRule extends BaseRule {
        public String id() { return "rule.launch.002"; }
        public String title() { return "Fuel, movement, and clarity align"; }
        public String reason() { return "Manual, passive, or custom evidence suggests fuel, movement, and clarity are all present."; }
        public boolean matches(StateContext ctx) { return ctx.clarityPresent() && ctx.fuelSatisfied() && ctx.movementSatisfied(); }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Good Launch Window",
                    "high",
                    evidence(ctx, Arrays.asList(
                            "Clarity is present from manual or custom signal.",
                            "Fuel is accounted for by manual or custom signal.",
                            "Movement is accounted for by manual check-in, step signal, or custom hint."
                    )),
                    Arrays.asList("Calendar pressure", ctx.hasNote() ? "Exact first step from the note" : "Exact project priority"),
                    ctx.chooseDoorwayForRule(id(), ctx.hasNote()
                            ? "Turn the note into a 20-minute build block before opening feeds."
                            : "Start a 20-minute build block before opening feeds.")
            );
        }
    }

    public static final class MorningLaunchRule extends BaseRule {
        public String id() { return "rule.time.morning_launch.002"; }
        public String title() { return "Morning launch window"; }
        public String reason() { return "Earlier day windows are usually easier to shape before input loops accumulate."; }
        public boolean matches(StateContext ctx) { return !ctx.fuelSatisfied() && !ctx.signals.hasAnySignal() && hour() < 11; }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Good Launch Window",
                    "low",
                    evidence(ctx, Arrays.asList(
                            "The day is still early enough to shape.",
                            "No manual check-ins have been entered yet.",
                            "The app does not yet know food, movement, or recovery status."
                    )),
                    Arrays.asList("Food status", "Movement status", ctx.hasNote() ? "Whether the note names a first action" : "What reality is asking now"),
                    ctx.chooseDoorwayForRule(id(), ctx.hasNote()
                            ? "Check in food and movement, then answer the note before feeds."
                            : "Check in food and movement, then open the real project before feeds.")
            );
        }
    }

    public static final class EveningDockingRule extends BaseRule {
        public String id() { return "rule.time.docking.002"; }
        public String title() { return "Evening docking sequence"; }
        public String reason() { return "Late day windows are usually better for integration and setup than expansion."; }
        public boolean matches(StateContext ctx) { return !ctx.fuelSatisfied() && !ctx.signals.hasAnySignal() && hour() >= 21; }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Docking Sequence",
                    "low",
                    evidence(ctx, Arrays.asList(
                            "It is late in the day.",
                            "No manual check-ins have been entered yet.",
                            "Evening is usually better for integration than more input."
                    )),
                    Arrays.asList("Tomorrow's calendar", "Sleep pressure", ctx.hasNote() ? "Whether the note belongs to tomorrow" : "Current room state"),
                    ctx.chooseDoorwayForRule(id(), ctx.hasNote()
                            ? "Convert the note into tomorrow's first object, then reduce input."
                            : "Prepare tomorrow's first object, then reduce input.")
            );
        }
    }

    public static final class ReadyRule extends BaseRule {
        public String id() { return "rule.ready.002"; }
        public String title() { return "Waiting for reality-matching signal"; }
        public String reason() { return "No check-ins are active, so the app should ask for reality-matching signals before asserting too much."; }
        public boolean matches(StateContext ctx) { return !ctx.fuelSatisfied() && !ctx.signals.hasAnySignal(); }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Manual Compass Ready",
                    "low",
                    evidence(ctx, Arrays.asList(
                            "The app is waiting for manual check-ins.",
                            "The state engine can react to manual, passive, and custom signals.",
                            "Passive integrations remain optional and local."
                    )),
                    Arrays.asList("Food status", "Movement status", ctx.hasNote() ? "Whether the note needs shrinking" : "Avoidance/scatter status"),
                    ctx.chooseDoorwayForRule(id(), ctx.hasNote()
                            ? "Tap the check-ins that match reality, then shrink the note into one action."
                            : "Tap the check-ins that match reality right now.")
            );
        }
    }

    public static final class LowFuelMissingRule extends BaseRule {
        public String id() { return "rule.low_fuel.004"; }
        public String title() { return "Fuel status missing"; }
        public String reason() { return "Food/fuel has not been checked in, so energy judgments are low-confidence."; }
        public boolean matches(StateContext ctx) { return !ctx.fuelSatisfied(); }

        public OperatingState build(StateContext ctx) {
            ManualSignals signals = ctx.signals;
            return state(
                    "Low Fuel Possible",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Food/fuel has not been checked in by manual or custom signal.",
                            ctx.movementSatisfied() ? "Movement is accounted for, which may increase fuel demand." : "Movement is not yet accounted for.",
                            signals.hydrated ? "Hydration has been checked in." : "Hydration is still unknown."
                    )),
                    Arrays.asList("Food status", "Hydration", "Recent exertion"),
                    ctx.chooseDoorwayForRule(id(), "Eat something dense or hydrate, then reassess before judging your energy.")
            );
        }
    }

    public static final class MovementDebtRule extends BaseRule {
        public String id() { return "rule.movement_debt.002"; }
        public String title() { return "Fuel checked but movement missing"; }
        public String reason() { return "After fuel is checked in, lack of manual/passive/custom movement evidence makes embodied momentum the next safe lever."; }
        public boolean matches(StateContext ctx) { return !ctx.movementSatisfied(); }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Movement Debt Possible",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Fuel is accounted for by manual or custom signal.",
                            "Movement is not accounted for by manual check-in, step signal, or custom hint.",
                            ctx.environmentSupported() ? "Environment support is present." : "Environment friction may still be present."
                    )),
                    Arrays.asList("Steps", "Sedentary time", ctx.hasNote() ? "Whether the note needs embodied momentum" : "Recovery data"),
                    ctx.chooseDoorwayForRule(id(), ctx.hasNote()
                            ? "Walk eight minutes while holding the note lightly, then act on the smallest visible doorway."
                            : "Walk eight minutes or clean one visible surface.")
            );
        }
    }

    public static final class StableBaseRule extends BaseRule {
        public String id() { return "rule.stable_base.002"; }
        public String title() { return "Multiple stabilizers are present"; }
        public String reason() { return "Social contact, outside exposure, and environmental support suggest the base is relatively stable."; }
        public boolean matches(StateContext ctx) { return ctx.socialSatisfied() && ctx.environmentSupported() && ctx.signals.outside; }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Stable Base",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Social contact is accounted for by manual or custom signal.",
                            "Outside exposure has been checked in.",
                            "Environment support is accounted for by manual or custom signal."
                    )),
                    Arrays.asList("Exact project priority", "Recovery status", "Time pressure"),
                    ctx.chooseDoorwayForRule(id(), "Use the stable base for one deliberately small build action.")
            );
        }
    }

    public static final class ManualActiveRule extends BaseRule {
        public String id() { return "rule.manual_active.002"; }
        public String title() { return "Compass has enough signal"; }
        public String reason() { return "No override rule fired, but manual, passive, or custom signals are enough to choose a small doorway."; }
        public boolean matches(StateContext ctx) { return true; }

        public OperatingState build(StateContext ctx) {
            return state(
                    "Manual Compass Active",
                    "medium",
                    evidence(ctx, Arrays.asList(
                            "Signals are influencing the state engine.",
                            "Fuel and movement are both accounted for.",
                            "No rest, avoidance, input-saturation, or scattered-attention override is active."
                    )),
                    Arrays.asList("Calendar pressure", "Sleep/recovery data", ctx.hasNote() ? "Whether the note is still the right object" : "Current project friction"),
                    ctx.chooseDoorwayForRule(id(), ctx.hasNote()
                            ? "Choose one action that answers the note: Make, Maintain, Contact, Rest, or Capture."
                            : "Choose one verb: Make, Maintain, Contact, Rest, or Capture.")
            );
        }
    }

    private static int hour() {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    }
}
