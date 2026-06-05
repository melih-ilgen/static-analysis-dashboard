package edu.hm.hafner.dashboard.usecase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Model for an Echarts pie or doughnut chart that provides the totals for given property within a set of issues.
 *
 * @author Elias Franke
 * @see <a href="https://echarts.apache.org/en/option.html#series-pie">Pie Chart Series</a>
 */
public class PieChartModel {
    private final List<PieSector> data = new ArrayList<>();

    /**
     * Creates a new instance of {@link PieChartModel}.
     *
     * @param counts
     * a mapping of properties to number of issues
     */
    public PieChartModel(final Map<String, Integer> counts) {
        this(counts.entrySet());
    }

    /**
     * Creates a new instance of {@link PieChartModel}.
     *
     * @param entry
     * a single mapping of properties to number of issues
     */
    public PieChartModel(final Map.Entry<String, Integer> entry) {
        this(List.of(entry));
    }

    /**
     * Creates a new instance of {@link PieChartModel}.
     *
     * @param entries
     * a collection that maps properties to number of issues
     */
    public PieChartModel(final Collection<Entry<String, Integer>> entries) {
        for (Entry<String, Integer> entry : entries) {
            data.add(new PieSector(entry.getKey(), entry.getValue()));
        }
    }

    public List<PieSector> getData() {
        return data;
    }

    /**
     * Single data sector of a pie chart.
     */
    public static class PieSector {
        private final String name;
        private final int value;

        /**
         * Creates a new {@link PieSector}.
         *
         * @param name
         * the name of the sector (label)
         * @param value
         * the value of the sector
         */
        public PieSector(final String name, final int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }
    }
}
