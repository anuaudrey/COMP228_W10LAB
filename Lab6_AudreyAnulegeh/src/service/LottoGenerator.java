package service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LottoGenerator {

    private final SecureRandom random =
            new SecureRandom();

    public String generate(int minimum,
                           int maximum,
                           int quantity) {

        List<Integer> numbers = new ArrayList<>();

        while (numbers.size() < quantity) {

            int number = random.nextInt(
                    maximum - minimum + 1
            ) + minimum;

            if (!numbers.contains(number)) {
                numbers.add(number);
            }
        }

        Collections.sort(numbers);

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < numbers.size(); i++) {

            if (i > 0) {
                result.append(", ");
            }

            result.append(numbers.get(i));
        }

        return result.toString();
    }
}