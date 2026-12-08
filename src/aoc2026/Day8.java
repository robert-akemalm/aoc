package aoc2026;

public class Day8 {
    private static void a(Input input) {
        int limit = input.pwdStart + input.pwdLength;
        StringBuilder sb = new StringBuilder(limit);
        sb.append(input.seed);
        for (int steps = 1; sb.length() < limit; steps++) {
            for (int ix = steps - 1 + steps; ix >= steps; ix--) {
                sb.append(sb.charAt(ix - 1));
            }
        }
        System.out.println(sb.subSequence(input.pwdStart - 1, input.pwdStart - 1 + input.pwdLength));
    }

    private static void b(Input input) {
        long start = 100000000000000L + input.pwdStart;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.pwdLength; i++) {
            sb.append(findCharacter(start + i, input.seed));
        }
        System.out.println(sb);
    }

    private static char findCharacter(long ix, final String seed) {
        long step = findStep(seed, ix);

        while (step != 0) {
            long prevLength = seed.length() + step * (step - 1) / 2L;

            if (ix <= prevLength) {
                step--;
            } else {
                ix = prevLength + 2 * step - ix;
                step--;
            }
        }

        return seed.charAt((int) ix - 1);
    }

    private static long findStep(String seed, long start) {
        long steps = 0;
        long length = seed.length();
        while (length < start) {
            steps++;
            length += steps;
        }
        return steps;
    }

    record Input(String seed, int pwdStart, int pwdLength) {
        static Input parse(String input) {
            int[] numbers = Util.extractInts(input);
            return new Input(input.substring(input.indexOf(" ") + 1, input.indexOf("\n")), numbers[0], numbers[1]);
        }
    }

    private static final String TEST_INPUT =
            "Seed: abcde\n" +
                    "Password start: 60\n" +
                    "Password length: 8";

    private static final String INPUT =
            "Seed: vnjqwtdb\n" +
                    "Password start: 1683\n" +
                    "Password length: 16";

    public static void main(String[] args) {
        Util.time(() -> a(Input.parse(TEST_INPUT)));
        Util.time(() -> a(Input.parse(INPUT)));
        Util.time(() -> b(Input.parse(TEST_INPUT)));
        Util.time(() -> b(Input.parse(INPUT)));
    }
}
