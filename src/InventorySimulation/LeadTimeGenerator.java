package InventorySimulation;
import java.util.Random;

public class LeadTimeGenerator {
    private final int[] leadTimeValues;
    private final double[] probabilities;
    private final double[] cumulativeProbabilities;
    private final Random random;

    // Initializes the Lead Time generator and validates probability distribution
    public LeadTimeGenerator(int[] leadTimeValues, double[] probabilities, long seed) {
        if (leadTimeValues == null || probabilities == null || leadTimeValues.length == 0 || leadTimeValues.length != probabilities.length) {
            throw new IllegalArgumentException("Lead Time values and probabilities must be non-empty and of equal length.");
        }

        this.leadTimeValues = leadTimeValues.clone();
        this.probabilities = probabilities.clone();
        this.cumulativeProbabilities = new double[probabilities.length];
        this.random = new Random(seed);

        double sum = 0.0;
        for (int i = 0; i < probabilities.length; i++) {
            if (probabilities[i] < 0.0) {
                throw new IllegalArgumentException("Probability cannot be negative.");
            }
            sum += probabilities[i];
            cumulativeProbabilities[i] = Math.min(1.0, sum);
        }

        if (Math.abs(sum - 1.0) > 1e-6) {
            throw new IllegalArgumentException("Probabilities must sum to 1.0 (current sum = " + sum + ").");
        }
        cumulativeProbabilities[cumulativeProbabilities.length - 1] = 1.0;
    }

    // Maps a uniform random number u in [0.0, 1.0) to a Lead Time value using the CDF
    public int generateLeadTimeFromRandom(double u) {
        if (u < 0.0 || u >= 1.0) {
            throw new IllegalArgumentException("Random variate u must be in [0.0, 1.0).");
        }
        for (int i = 0; i < cumulativeProbabilities.length; i++) {
            if (u < cumulativeProbabilities[i]) {
                return leadTimeValues[i];
            }
        }
        return leadTimeValues[leadTimeValues.length - 1];
    }

    public double nextUniform() {
        return random.nextDouble();
    }

    public int nextLeadTime() { return generateLeadTimeFromRandom(nextUniform()); }

    public int[] getLeadTimeValues() {
        return leadTimeValues.clone();
    }

    public double[] getProbabilities() {
        return probabilities.clone();
    }

    public double[] getCumulativeProbabilities() {
        return cumulativeProbabilities.clone();
    }
}
