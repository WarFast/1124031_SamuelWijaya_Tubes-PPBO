package com.bloodbank.storage;

import com.bloodbank.model.BloodComponent;
import com.bloodbank.model.BloodGroup;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BloodStorageUnit<T extends BloodComponent> {
    private final List<T> items = new ArrayList<>();

    public void add(T item) {
        items.add(item);
    }

    public int size() {
        return items.size();
    }
  public List<T> findCompatible(BloodGroup recipient, LocalDate today, int quantity) {
        List<T> matches = new ArrayList<>();
        for (T bag : items) {
            if (bag.isUsable(today) && bag.isCompatibleWith(recipient)) {
                matches.add(bag);
            }
        }
        Collections.sort(matches, new Comparator<T>() {
            @Override
            public int compare(T a, T b) {
                return a.getExpiryDate().compareTo(b.getExpiryDate());
            }
        });
        if (matches.size() > quantity) {
            return new ArrayList<>(matches.subList(0, quantity));
        }
        return matches;
    }
}
