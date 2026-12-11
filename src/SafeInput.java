import java.util.Scanner;

public class SafeInput {
    public static String getNonZeroLenString(Scanner pipe, String prompt) {
        String answer;
        do {
            System.out.print(prompt + ": ");
            answer = pipe.nextLine();
        } while (answer.trim().isEmpty());
        return answer;
    }

    public static int getInt(Scanner pipe, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try (Scanner line = new Scanner(pipe.nextLine())) {
                if (line.hasNextInt()) {
                    int value = line.nextInt();
                    if (!line.hasNext()) {
                        return value;
                    }
                }
            }
            System.out.println("Please enter one integer.");
        }
    }

    public static double getDouble(Scanner pipe, String prompt) {
        while (true) {
            System.out.print(prompt + ": ");
            try (Scanner line = new Scanner(pipe.nextLine())) {
                if (line.hasNextDouble()) {
                    double value = line.nextDouble();
                    if (!line.hasNext() && Double.isFinite(value)) {
                        return value;
                    }
                }
            }
            System.out.println("Please enter one finite number.");
        }
    }

    public static int getRangedInt(Scanner pipe, String prompt, int low, int high) {
        int value;
        do {
            value = getInt(pipe, prompt + " [" + low + " - " + high + "]");
            if (value < low || value > high) {
                System.out.println("That value is outside the allowed range.");
            }
        } while (value < low || value > high);
        return value;
    }

    public static double getRangedDouble(Scanner pipe, String prompt, double low, double high) {
        double value;
        do {
            value = getDouble(pipe, prompt + " [" + low + " - " + high + "]");
            if (value < low || value > high) {
                System.out.println("That value is outside the allowed range.");
            }
        } while (value < low || value > high);
        return value;
    }

    public static boolean getYNConfirm(Scanner pipe, String prompt) {
        return getRegExString(pipe, prompt + " [Y/N]", "[YyNn]").equalsIgnoreCase("Y");
    }

    public static String getRegExString(Scanner pipe, String prompt, String regEx) {
        while (true) {
            System.out.print(prompt + ": ");
            String answer = pipe.nextLine().trim();
            if (answer.matches(regEx)) {
                return answer;
            }
            System.out.println("Invalid input. Try again.");
        }
    }

    public static void prettyHeader(String msg) {
        String text = msg.length() > 54 ? msg.substring(0, 54) : msg;
        int padding = 54 - text.length();
        for (int column = 0; column < 60; column++) {
            System.out.print("*");
        }
        System.out.print("\n***");
        for (int column = 0; column < padding / 2; column++) {
            System.out.print(" ");
        }
        System.out.print(text);
        for (int column = 0; column < padding - padding / 2; column++) {
            System.out.print(" ");
        }
        System.out.println("***");
        for (int column = 0; column < 60; column++) {
            System.out.print("*");
        }
        System.out.println();
    }
}
