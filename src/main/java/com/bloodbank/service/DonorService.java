package com.bloodbank.service;

import com.bloodbank.exception.BloodBankException;
import com.bloodbank.exception.ValidationException;
import com.bloodbank.model.Donation;
import com.bloodbank.model.Role;
import com.bloodbank.model.User;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.UserRepository;
import com.bloodbank.security.AccessControl;

import java.time.LocalDate;
import java.util.List;

public class DonorService {
    private final UserRepository users;
    private final DonationRepository donations;
    private final DonorRules rules;

    public DonorService(UserRepository users, DonationRepository donations, DonorRules rules) {
        this.users = users;
        this.donations = donations;
        this.rules = rules;
    }
  public User getDonor(User donor) throws BloodBankException {
        AccessControl.require(donor, Role.DONOR);
        return users.findById(donor.getId());
    }

    public void registerSchedule(User donor, LocalDate date, boolean sick, boolean onMedication)
            throws BloodBankException {
        AccessControl.require(donor, Role.DONOR);
        if (date.isBefore(LocalDate.now())) {
            throw new ValidationException("Tanggal donor harus hari ini atau di masa depan");
        }
        for (Donation d : donations.findByDonor(donor.getId())) {
            if (d.getStatus() == Donation.Status.REGISTERED) {
                throw new ValidationException("Anda masih punya jadwal yang belum diperiska");
            }
        }
        User fresh = users.findById(donor.getId());
        rules.checkQuestionnaire(sick, onMedication);
        rules.checkInterval(fresh.getLastDonationDate(), date);
        donations.insert(donor.getId(), date);
    }

    public List<Donation> getHistory(User donor) throws BloodBankException {
        AccessControl.require(donor, Role.DONOR);
        return donations.findByDonor(donor.getId());
    }

    public String describeEligibility(User donor) {
        LocalDate last = donor.getLastDonationDate();
        String lastText = (last == null) ? "Belum pernah donor" : "Donor terakhir " + last;
        LocalDate next = rules.nextEligibleDate(last);
        String statusText = next.isAfter(LocalDate.now()) ? "Boleh donor lagi mulai " + next : "Sudah layak donor";
        return "Golongan darah " + donor.getBloodGroup() + "  |  " + lastText + "  |  " + statusText;
    }
}
