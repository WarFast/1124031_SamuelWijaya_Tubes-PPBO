package com.bloodbank.observer;

import com.bloodbank.model.BloodGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class StockMonitor {
    private final List<StockObserver> observers = new ArrayList<>();
    private final int threshold;

    public StockMonitor(int threshold) {
        this.threshold = threshold;
    }

    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }
    public void evaluate(Map<String, Integer> counts) {
        for (BloodGroup group : BloodGroup.all()) {
            Integer found = counts.get(group.toString());
            int count = (found == null) ? 0 : found;
            boolean low = count < threshold;
            for (StockObserver observer : new ArrayList<>(observers)) {
                observer.update(group, count, low);
            }
        }
    }

    public int getThreshold() {
        return threshold;
    }
}
