package com.kryzo.coachfitness;

/** Un exercice du catalogue. */
public final class Exercise {
    public final String name;
    public final String group;
    public final String level;
    public final int sets;
    public final String dose;
    public final Anim anim;
    public final String muscles;
    public final String steps;
    public final String mistake;
    public final String easy;
    public final String hard;
    public final String coachTip;

    public Exercise(String name, String group, String level, int sets, String dose,
                    Anim anim, String muscles, String steps, String mistake,
                    String easy, String hard, String coachTip) {
        this.name = name;
        this.group = group;
        this.level = level;
        this.sets = sets;
        this.dose = dose;
        this.anim = anim;
        this.muscles = muscles;
        this.steps = steps;
        this.mistake = mistake;
        this.easy = easy;
        this.hard = hard;
        this.coachTip = coachTip;
    }
}
