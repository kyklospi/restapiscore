package restapiscore.scoring;

import org.junit.jupiter.api.Test;
import restapiscore.rules.Dimension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WeightSetsTest {

    @Test
    void baselineWeightSetTest() {
        Map<Dimension, Double> weights = WeightSets.baseline();

        double sum = 0;
        for (Double weight : weights.values()) {
            sum += weight;
        }

        assertEquals(9, weights.size());
        assertEquals(0.150, weights.get(Dimension.D1), 0.001);
        assertEquals(0.167, weights.get(Dimension.D2), 0.001);
        assertEquals(0.158, weights.get(Dimension.D3), 0.001);
        assertEquals(0.137, weights.get(Dimension.D4), 0.001);
        assertEquals(0.148, weights.get(Dimension.D5), 0.001);
        assertEquals(0.069, weights.get(Dimension.D6), 0.001);
        assertEquals(0.069, weights.get(Dimension.D7), 0.001);
        assertEquals(0.069, weights.get(Dimension.D8), 0.001);
        assertEquals(0.034, weights.get(Dimension.D9), 0.001);

        assertEquals(1.0, sum, 0.001);
    }
}