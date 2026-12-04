package aoc2026;

import java.util.HashMap;
import java.util.Map;

public class Day2 {
    private static void a(Input input) {
        String colors = "roygbv";
        String repeated = colors.repeat(2);
        long steps = 0;
        int currentColorIx = 0;
        for (int i = 0; i < input.path.length(); i++) {
            char toFind = input.path.charAt(i);
            int foundIx = repeated.indexOf(toFind, currentColorIx + 1);
            steps += foundIx - currentColorIx;
            currentColorIx = foundIx % colors.length();
        }
        System.out.println(steps);
    }

    private static void b(Input input) {
        String colors = "roygbv";
        String repeated = colors.repeat(2);
        Map<Character, Integer> colorsLeft = new HashMap<>();
        for (char c : input.path.toCharArray()) {
            colorsLeft.compute(c, (_, count) -> count == null ? 1 : count + 1);
        }
        long steps = 0;
        int currentColorIx = 0;
        for (int i = 0; i < input.path.length(); i++) {
            int maxSteps = 0;
            Character best = null;
            for (Map.Entry<Character, Integer> e : colorsLeft.entrySet()) {
                Character toFind = e.getKey();
                int foundIx = repeated.indexOf(toFind, currentColorIx + 1);
                int stepsForE = foundIx - currentColorIx;
                if (stepsForE > maxSteps) {
                    maxSteps = stepsForE;
                    best = toFind;
                }
            }
            Integer count = colorsLeft.get(best);
            if (count == 1) {
                colorsLeft.remove(best);
            } else {
                colorsLeft.put(best, count - 1);
            }
            steps += maxSteps;
            currentColorIx = (currentColorIx + maxSteps) % colors.length();
        }
        System.out.println(steps);

    }

    record Input(String path) {
        static Input parse(String input) {
            return new Input(input);
        }
    }

    private static final String TEST_INPUT = "obbvb";

    private static final String TEST_INPUT_2 = "rybryb";

    private static final String INPUT = "borgvbrgorgvgvovorbbbrvbvbooogooogrorgbbrrbgrrgrvogobgrggogbvvobrrgrorbrvrrbogvrvgbrovbvobogbrgbrvrrgoggvrbgvrvbrrbogorggvogvgrgrrbgbggrgvgvbgoggrggrgogogovogrobgvggrgrrvororboggbgbrrgrbbbrrovvbggoorogvogvorvbovorrbgvooobgrgbvggvvgobgvgrgvgrrrrogovbrgvgbggovbgrbogobvvbvggobobrrgoorvgbbovorrvgggogbgrrobrbboggbgrvvobgvrbrrvbbggogvogggvrooogbbooogbbbrgbgvbgrgggvgrggogrrggrorrvoobboggogvbrbrrgrrgvgggbrgrobvobvgbroobbvrrogroggovvogrvgvgboggggvbgvvvogoborggrvvorbovrrgggogggvroovoobvobbrbrbvrovvvgvgggorrobgrgrbgvovogbgogogggbbrrbrrvgbbrgbbbgrgvoovobovggggrrgbbbvgrrbgorvoboobvroggrggorovrrorgvbvgvggvgooogggorvbogbgroggovgogrorvvvgrgbvbogrrgbrgvoobggrgbbgoggbbgrgogrboorggggbvgovrvoobvbgggvogborvgvrgooobooovgggroogrggovrgbgoorgvovgroobgbgovgbgrvvgrbbbooogorvrrrvorbroovobobogvoorgrrrrorrgrggorovgvobrrrrooorobobgrrvgggobvbgrvbbroobvooroobggbooobrbobogbbbggbvrrogbgvbgvrorborgrvvvbrooogovrgbrggrrorboobbrbgrbgrgbgorrgbvobvoborbbgrgvorbvgvggrbbobrggorbrvggrogvrgbgoobvbgovvoggggbvbrbvbgbobvorvbggb";

    public static void main(String[] args) {
        Util.time(() -> a(Input.parse(TEST_INPUT)));
        Util.time(() -> a(Input.parse(INPUT)));
        Util.time(() -> b(Input.parse(TEST_INPUT_2)));
        Util.time(() -> b(Input.parse(INPUT)));
    }
}
