package com.bloodbank.service;

import com.bloodbank.exception.BloodBankException;
import com.bloodbank.exception.DonorIneligibleException;
import com.bloodbank.exception.ValidationException;
import com.bloodbank.model.Donation;
import com.bloodbank.model.Role;
import com.bloodbank.model.User;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.UserRepository;
import com.bloodbank.security.AccessControl;

import java.util.List;

public class ScreeningService {
    private final UserRepository users;
    private final DonationRepository donations;
    private final DonorRules rules;

    public ScreeningService(UserRepository users, DonationRepository donations, DonorRules rules) {
        this.users = users;
        this.donations = donations;
        this.rules = rules;
    }

    public List<Donation> getWaiting(User screener) throws BloodBankException {
        AccessControl.require(screener, Role.SCREENER);
        return donations.findByStatus(Donation.Status.REGISTERED);
    }

    public ScreeningResult screen(User screener, int donationId, double hb, int systolic, int diastolic,
                                  double weightKg, String note) throws BloodBankException {
        AccessControl.require(screener, Role.SCREENER);
 if (hb <= 0 || hb > 30) {
            throw new ValidationException("Kadar Hb tidak masuk akal (isi dalam g/dL, contoh 13.5).");
        }
        if (systolic <= 0 || diastolic <= 0 || diastolic >= systolic) {
            throw new ValidationException("Tekanan darah tidak valid: sistolik harus lebih besar dari diastolik.");
        }
        if (weightKg <= 0 || weightKg > 300) {
            throw new ValidationException("Berat badan tidak masuk akal.");
        }

        Donation donation = donations.findById(donationId);
        if (donation == null) {
            throw new ValidationException("Jadwal donor tidak ditemukan.");
        }
        if (donation.getStatus() != Donation.Status.REGISTERED) {
            throw new ValidationException("Jadwal ini sudah pernah diperiksa.");
        }
        User donor = users.findById(donation.getDonorId());

        Donation.Status status;
        String message;
        try {
            rules.checkPhysical(hb, systolic, diastolic, weightKg);
            rules.checkInterval(donor.getLastDonationDate(), donation.getScheduleDate());
            status = Donation.Status.PASSED;
            message = donation.getDonorName() + " lolos screening dan siap diambil darahnya.";
        } catch (DonorIneligibleException e) {
            status = Donation.Status.REJECTED;
            message = e.getMessage();
        }

        String fullNote = note.isEmpty() ? message : message + " Catatan: " + note;
        if (fullNote.length() > 255) {
            fullNote = fullNote.substring(0, 255);
        }
        donations.updateScreening(donationId, status, hb, systolic, diastolic, weightKg, fullNote);
        return new ScreeningResult(status == Donation.Status.PASSED, message);
    }
}
