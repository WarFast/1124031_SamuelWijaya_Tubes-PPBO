package com.bloodbank.service;

import com.bloodbank.exception.DonorIneligibleException;

import java.time.LocalDate;
public class DonorRules {
    public static final int MIN_INTERVAL_DAYS = 56;
    public static final double MIN_HB = 12.5;
    public static final double MAX_HB = 17.0;
    public static final int MIN_SYSTOLIC = 90;
    public static final int MAX_SYSTOLIC = 160;
    public static final int MIN_DIASTOLIC = 60;
    public static final int MAX_DIASTOLIC = 100;
    public static final double MIN_WEIGHT_KG = 45;

    public void checkQuestionnaire(boolean sick, boolean onMedication) throws DonorIneligibleException {
        if (sick) {
            throw new DonorIneligibleException("Sedang sakit (demam/flu/batuk). Tunggu sampai pulih dulu.");
        }
        if (onMedication) {
            throw new DonorIneligibleException("Sedang minum antibiotik atau obat resep. Belum boleh donor.");
        }
    }

    public void checkInterval(LocalDate lastDonation, LocalDate targetDate) throws DonorIneligibleException {
        if (lastDonation == null) {
            return;
        }
        LocalDate earliest = lastDonation.plusDays(MIN_INTERVAL_DAYS);
        if (targetDate.isBefore(earliest)) {
            throw new DonorIneligibleException("Jeda donor minimal " + MIN_INTERVAL_DAYS
                    + " hari. Paling cepat boleh donor lagi tanggal " + earliest + ".");
        }
    }

    public void checkPhysical(double hb, int systolic, int diastolic, double weightKg)
            throws DonorIneligibleException {
        if (hb < MIN_HB) {
            throw new DonorIneligibleException("Kadar Hb " + hb + " g/dL di bawah minimal " + MIN_HB + ".");
        }
        if (hb > MAX_HB) {
            throw new DonorIneligibleException("Kadar Hb " + hb + " g/dL di atas maksimal " + MAX_HB + ".");
        }
        if (systolic < MIN_SYSTOLIC || systolic > MAX_SYSTOLIC
                || diastolic < MIN_DIASTOLIC || diastolic > MAX_DIASTOLIC) {
            throw new DonorIneligibleException("Tekanan darah " + systolic + "/" + diastolic
                    + " di luar batas normal untuk donor.");
        }
        if (weightKg < MIN_WEIGHT_KG) {
            throw new DonorIneligibleException("Berat badan " + weightKg + " kg di bawah minimal "
                    + MIN_WEIGHT_KG + " kg.");
        }
    }
  public LocalDate nextEligibleDate(LocalDate lastDonation) {
        LocalDate today = LocalDate.now();
        if (lastDonation == null) {
            return today;
        }
        LocalDate earliest = lastDonation.plusDays(MIN_INTERVAL_DAYS);
        return earliest.isAfter(today) ? earliest : today;
    }
}
