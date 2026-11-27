package com.bloodbank.observer;

import com.bloodbank.model.BloodGroup;

/** Observer pattern: pihak yang ingin diberi tahu soal kondisi stok. */
public interface StockObserver {
    void update(BloodGroup group, int count, boolean low);
}
