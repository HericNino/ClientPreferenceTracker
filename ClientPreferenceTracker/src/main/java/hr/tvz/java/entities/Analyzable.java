package hr.tvz.java.entities;

import java.util.Map;

/**
 * Sučelje za entitete koji podržavaju analizu.
 */
public interface Analyzable {
    Map<String, Object> analyze();
    double getAverageRating();
    int getTotalCount();
}
