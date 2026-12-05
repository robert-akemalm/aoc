package aoc2026;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day5 {
    private static void a(Input input) {
        Set<Integer> possible = new HashSet<>();
        for (Button b1 : input.buttons) {
            possible.add(b1.press(0));
            for (Button b2 : input.buttons) {
                possible.add(b2.press(b1.press(0)));
                for (Button b3 : input.buttons) {
                    possible.add(b3.press(b2.press(b1.press(0))));
                }
            }
        }
        System.out.println(possible.stream().mapToInt(i -> i).sum());
    }

    private static void b(Input input) {
        Set<Integer> possible = new HashSet<>();
        Set<Integer> toCheck = Set.of(1);
        while (!toCheck.isEmpty()) {
            Set<Integer> next = new HashSet<>();
            for (Integer display : toCheck) {
                for (Button b : input.buttons) {
                    int d2 = b.press(display);
                    if (d2 < 10000 && !possible.contains(d2)) {
                        if (possible.add(d2)) {
                            next.add(d2);
                        }
                    }
                }
            }
            toCheck = next;
        }
        System.out.println(possible.stream().mapToInt(i -> i).sum());
    }

    enum Operation {
        APPEND,
        MUL,
        DIV,
        SWAP,
        OCT,
        BKSP
    }

    record Button(Operation op, int[] digits) {
        int press(int display) {
            return switch (op) {
                case APPEND -> display * 10 + digits[0];
                case MUL -> display * digits[0];
                case DIV -> display / digits[0];
                case SWAP -> Integer.parseInt(String.valueOf(display).replaceAll(""+digits[0], "" + digits[1]));
                case OCT -> Integer.parseInt(Integer.toOctalString(display));
                case BKSP -> display / 10;
            };
        }
    }

    record Input(List<Button> buttons) {
        static Input parse(String input) {
            List<Button> buttons = new ArrayList<>();
            String[] in = input.split(" ");
            for (String s : in) {
                int[] digits = Util.extractInts(s);
                if (s.contains("*")) {
                    buttons.add(new Button(Operation.MUL, digits));
                } else if (s.contains("/")) {
                    buttons.add(new Button(Operation.DIV, digits));
                } else if (s.contains("->")) {
                    buttons.add(new Button(Operation.SWAP, digits));
                } else if (s.contains("oct")) {
                    buttons.add(new Button(Operation.OCT, digits));
                } else if (s.contains("bksp")) {
                    buttons.add(new Button(Operation.BKSP, digits));
                } else {
                    buttons.add(new Button(Operation.APPEND, digits));                }
            }
            return new Input(buttons);
        }
    }

    private static final String TEST_INPUT = "[9] [*9] [/2] [1->9] [oct] [bksp]";

    private static final String INPUT = "[*9] [bksp] [1->9] [9] [0->6] [*8] [2] [/3] [oct]";

    public static void main(String[] args) {
        Util.time(() -> a(Input.parse(TEST_INPUT)));
        Util.time(() -> a(Input.parse(INPUT)));
        Util.time(() -> b(Input.parse(TEST_INPUT)));
        Util.time(() -> b(Input.parse(INPUT)));
    }
}
