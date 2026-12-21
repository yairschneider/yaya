package com.example.theproject.model;

import java.util.List;

// [AI] נכתב בעזרת Claude
/** חישובים על נתוני הפרויקט: אחוז התקדמות וסכומי הוצאות. */
public class ProjectCalc {

    /** אחוז ההתקדמות: שלב שהושלם = נקודה אחת, שלב בביצוע = חצי נקודה. */
    public static int progressPercent(List<Stage> stages) {
        if (stages.isEmpty()) {
            return 0;
        }
        double points = 0;
        for (Stage stage : stages) {
            if (Stage.DONE.equals(stage.getStatus())) {
                points = points + 1;
            } else if (Stage.IN_PROGRESS.equals(stage.getStatus())) {
                points = points + 0.5;
            }
        }
        return (int) Math.round(points * 100 / stages.size());
    }

    /** סכום ההוצאות שאושרו (רק הן נספרות בתקציב). */
    public static double approvedTotal(List<Expense> expenses) {
        double sum = 0;
        for (Expense e : expenses) {
            if (e.isApproved()) {
                sum = sum + e.getAmount();
            }
        }
        return sum;
    }

    /** סכום ההוצאות שעדיין ממתינות לאישור. */
    public static double pendingTotal(List<Expense> expenses) {
        double sum = 0;
        for (Expense e : expenses) {
            if (!e.isApproved()) {
                sum = sum + e.getAmount();
            }
        }
        return sum;
    }

    /** סכום ההוצאות המאושרות בכל קטגוריה, באותו סדר של Expense.CATEGORIES (בשביל הגרף). */
    public static double[] totalsByCategory(List<Expense> expenses) {
        double[] totals = new double[Expense.CATEGORIES.length];
        for (Expense e : expenses) {
            if (!e.isApproved()) {
                continue;
            }
            for (int i = 0; i < Expense.CATEGORIES.length; i++) {
                if (Expense.CATEGORIES[i].equals(e.getCategory())) {
                    totals[i] = totals[i] + e.getAmount();
                }
            }
        }
        return totals;
    }
}
