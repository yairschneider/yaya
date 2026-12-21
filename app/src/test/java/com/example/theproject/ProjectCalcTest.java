package com.example.theproject;

import static org.junit.Assert.assertEquals;

import com.example.theproject.model.Expense;
import com.example.theproject.model.ProjectCalc;
import com.example.theproject.model.Stage;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

// [AI] נכתב בעזרת Claude
/** בדיקות לחישובים של הפרויקט (רצות במחשב, בלי טלפון). */
public class ProjectCalcTest {

    @Test
    public void progress_doneCountsOne_inProgressCountsHalf() {
        List<Stage> stages = new ArrayList<>();
        Stage done = new Stage("יסודות", 1);
        done.setStatus(Stage.DONE);
        Stage inProgress = new Stage("שלד", 2);
        inProgress.setStatus(Stage.IN_PROGRESS);
        stages.add(done);
        stages.add(inProgress);
        stages.add(new Stage("גמר", 3));
        stages.add(new Stage("פיתוח", 4));

        // (1 + 0.5 + 0 + 0) / 4 = 37.5% -> 38%
        assertEquals(38, ProjectCalc.progressPercent(stages));
    }

    @Test
    public void progress_noStages_isZero() {
        assertEquals(0, ProjectCalc.progressPercent(new ArrayList<>()));
    }

    @Test
    public void totals_onlyApprovedExpensesCount() {
        List<Expense> expenses = new ArrayList<>();
        Expense cement = new Expense("מלט", 1000, Expense.CATEGORIES[0], "u1", "אבי");
        cement.setApproved(true);
        Expense workers = new Expense("עובדים", 500, Expense.CATEGORIES[1], "u1", "אבי");
        expenses.add(cement);
        expenses.add(workers);

        assertEquals(1000, ProjectCalc.approvedTotal(expenses), 0.001);
        assertEquals(500, ProjectCalc.pendingTotal(expenses), 0.001);

        double[] byCategory = ProjectCalc.totalsByCategory(expenses);
        assertEquals(1000, byCategory[0], 0.001);
        assertEquals(0, byCategory[1], 0.001); // ההוצאה על עובדים עוד לא אושרה
    }
}
