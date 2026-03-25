package edu.hm.hafner.dashboard.usecase;

import edu.hm.hafner.analysis.Issue;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Model for an Echarts bar chart that provides the totals for given property within a set of {@link Issue issues}.
 *
 * @author Ullrich Hafner
 * @see <a href="https://echarts.apache.org/en/option.html#series-bar">Bar Chart Series</a>
 */
public class BarChartModel {
    private final List<String> labels = new ArrayList<>();
    private final List<Integer> values = new ArrayList<>();

    /**
     * Creates a new instance of {@link BarChartModel}.
     *
     * @param counts
     *         a mapping of properties to number of issues
     */
    public BarChartModel(final Map<String, Integer> counts) {
        this(counts.entrySet());
    }

    /**
     * Creates a new instance of {@link BarChartModel}.
     *
     * @param entry
     *         a single mapping of properties to number of issues
     */
    public BarChartModel(final Map.Entry<String, Integer> entry) {
        this(List.of(entry));
    }

    /**
     * Creates a new instance of {@link BarChartModel}.
     *
     * @param entries
     *         a collection that maps properties to number of issues
     */
    public BarChartModel(final Collection<Entry<String, Integer>> entries) {
        for (Entry<String, Integer> entry : entries) {
            labels.add(entry.getKey());
            values.add(entry.getValue());
        }
    }

    public List<String> getLabels() {
        return labels;
    }

    public List<Integer> getValues() {
        return values;
    }
}
