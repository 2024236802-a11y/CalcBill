package com.example.individual_assignment1;


import java.util.Locale;

public class BillCalculator {

    public static final String[] MONTHS = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    public static long totalMills(int units) {
        if (units <= 200) {
            return units * 218L;
        } else if (units <= 300) {
            return 200 * 218L + (units - 200) * 334L;
        } else if (units <= 600) {
            return 200 * 218L
                    + 100 * 334L
                    + (units - 300) * 516L;
        } else {
            return 200 * 218L
                    + 100 * 334L
                    + 300 * 516L
                    + (units - 600) * 546L;
        }
    }

    public static long finalSen(long totalMills, int rebateSteps) {
        long amountAfterRebate = totalMills * (1000 - rebateSteps);
        return (amountAfterRebate + 5000) / 10000;
    }

    public static String formatTotal(long mills) {
        if (mills % 10 == 0) {
            return formatFinal(mills / 10);
        }

        return String.format(
                Locale.US, "RM %d.%03d", mills / 1000, mills % 1000
        );
    }

    public static String formatFinal(long sen) {
        return String.format(Locale.US, "RM %d.%02d", sen / 100, sen % 100);
    }

    public static String formatRebate(int steps) {
        if (steps % 10 == 0) {
            return (steps / 10) + "%";
        }

        return (steps / 10) + "." + (steps % 10) + "%";
    }
}
