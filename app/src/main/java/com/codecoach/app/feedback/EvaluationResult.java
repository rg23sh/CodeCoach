
package com.codecoach.app.feedback;

import java.util.HashMap;
import java.util.Map;

public class EvaluationResult {

    private final String logic;
    private final String timeComplexity;
    private final String spaceComplexity;
    private final String edgeCases;
    private final String readability;
    private final String recommendations;

    public EvaluationResult(
            String logic,
            String timeComplexity,
            String spaceComplexity,
            String edgeCases,
            String readability,
            String recommendations) {

        this.logic = logic;
        this.timeComplexity = timeComplexity;
        this.spaceComplexity = spaceComplexity;
        this.edgeCases = edgeCases;
        this.readability = readability;
        this.recommendations = recommendations;
    }

    public String getLogic() {
        return logic;
    }

    public String getTimeComplexity() {
        return timeComplexity;
    }

    public String getSpaceComplexity() {
        return spaceComplexity;
    }

    public String getEdgeCases() {
        return edgeCases;
    }

    public String getReadability() {
        return readability;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public static EvaluationResult fromMap(Map<?, ?> data) {

        return new EvaluationResult(
                readField(data, "logic"),
                readField(data, "timeComplexity"),
                readField(data, "spaceComplexity"),
                readField(data, "edgeCases"),
                readField(data, "readability"),
                readField(data, "recommendations")
        );
    }

    private static String readField(Map<?, ?> data, String key) {

        Object value = data.get(key);

        if (!(value instanceof String)
                || ((String) value).trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid feedback field: " + key
            );
        }

        return (String) value;
    }

    public Map<String, Object> toMap() {

        Map<String, Object> data = new HashMap<>();

        data.put("logic", logic);
        data.put("timeComplexity", timeComplexity);
        data.put("spaceComplexity", spaceComplexity);
        data.put("edgeCases", edgeCases);
        data.put("readability", readability);
        data.put("recommendations", recommendations);

        return data;
    }
}
