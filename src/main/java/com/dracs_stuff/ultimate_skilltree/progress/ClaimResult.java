package com.dracs_stuff.ultimate_skilltree.progress;

public enum ClaimResult {
    SUCCESS("Node unlocked."),
    UNKNOWN_NODE("Unknwon node."),
    COOLDOWN("Too many attempts, try again in a moment."),
    ALREADY_UNLOCKED("Node already unlocked."),
    PARENTS_NOT_STATISFIED("Parents not satisfied."),
    CONDITIONS_NOT_MET("Conditions not met."),
    NOT_ENOUGH_POINTS("Not enough points."),
    UNKNOWN_OPTION("Unknown cost option."),
    REWARDS_CANCELLED("Rewards cancelled.");

    private final String message;

    ClaimResult(String message) {this.message = message;}

    public String message() {return message;}
}
