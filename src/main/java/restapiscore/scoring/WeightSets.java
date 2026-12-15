package restapiscore.scoring;

import restapiscore.rules.Dimension;

import java.util.EnumMap;
import java.util.Map;

/**
 * The predefined weight sets of the thesis.
 */
public class WeightSets {
    /**
     * The baseline raw values from the thesis survey
     */
    private static final EnumMap<Dimension, Double> BASELINE_RAW = new EnumMap<>(Map.of(
            Dimension.D1, 4.01,
            Dimension.D2, 4.44,
            Dimension.D3, 4.20,
            Dimension.D4, 3.66,
            Dimension.D5, 3.94,
            Dimension.D6, 1.83,
            Dimension.D7, 1.83,
            Dimension.D8, 1.83,
            Dimension.D9, 0.92
    ));

    /**
     * Calculates the normalized weight for each dimension of the baseline variant from the thesis survey.
     * The weights are the raw survey values divided by their sum.
     *
     * @return the normalized weight for each dimension based on the baseline variant
     */
    public static Map<Dimension, Double> baseline() {
        Double[] weightsRaw = BASELINE_RAW.values().toArray(new Double[0]);
        double sum = sum(weightsRaw);

        Map<Dimension, Double> normalized = new EnumMap<>(Dimension.class);
        for (Dimension dim : Dimension.values()) {
            normalized.put(dim, BASELINE_RAW.get(dim) / sum);
        }
        return normalized;
    }

    private static double sum(Double[] numbers) {
        double sum = 0.0;
        for (double raw : numbers) {
            sum += raw;
        }
        return sum;
    }
}
