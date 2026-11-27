package com.bloodbank.service;

import com.bloodbank.exception.BloodBankException;
import com.bloodbank.exception.ValidationException;
import com.bloodbank.model.BloodComponent;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.ComponentType;
import com.bloodbank.model.Donation;
import com.bloodbank.model.Platelet;
import com.bloodbank.model.Plasma;
import com.bloodbank.model.Role;
import com.bloodbank.model.User;
import com.bloodbank.model.WholeBlood;
import com.bloodbank.observer.StockMonitor;
import com.bloodbank.repository.BloodBagRepository;
import com.bloodbank.repository.DonationRepository;
import com.bloodbank.repository.UserRepository;
import com.bloodbank.security.AccessControl;
import com.bloodbank.storage.BloodStorageUnit;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StockService {
    private final BloodBagRepository bags;
    private final DonationRepository donations;
    private final UserRepository users;
    private final StockMonitor monitor;

    public StockService(BloodBagRepository bags, DonationRepository donations,
                        UserRepository users, StockMonitor monitor) {
        this.bags = bags;
        this.donations = donations;
        this.users = users;
        this.monitor = monitor;
    }

    public List<BloodComponent> getAvailable(User admin) throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        return bags.findAvailable();
    }

    public List<Donation> getPassedDonations(User admin) throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        return donations.findByStatus(Donation.Status.PASSED);
    }

    public void collect(User admin, int donationId, ComponentType type) throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        Donation donation = donations.findById(donationId);
        if (donation == null || donation.getStatus() != Donation.Status.PASSED) {
            throw new ValidationException("Hanya pendonor yang lolos screening yang bisa dicatat kantongnya.");
        }
        LocalDate today = LocalDate.now();
        bags.insert(type, donation.getBloodGroup(), today, donation.getDonorId());
        donations.updateStatus(donationId, Donation.Status.COLLECTED);
        users.updateLastDonation(donation.getDonorId(), today);
        refreshAlerts();
    }

    public int discardExpired(User admin) throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        LocalDate today = LocalDate.now();
        int count = 0;
        for (BloodComponent bag : bags.findAvailable()) {
            if (bag.isExpired(today)) {
                bags.updateStatus(bag.getId(), BloodComponent.Status.DISCARDED);
                count++;
            }
        }
        refreshAlerts();
        return count;
    }

    public void refreshAlerts() throws BloodBankException {
        Map<String, Integer> counts = new HashMap<>();
        LocalDate today = LocalDate.now();
        for (BloodComponent bag : bags.findAvailable()) {
            if (bag.isUsable(today)) {
                String key = bag.getBloodGroup().toString();
                Integer old = counts.get(key);
                counts.put(key, old == null ? 1 : old + 1);
            }
        }
        monitor.evaluate(counts);
    }
   public List<BloodComponent> findCompatible(ComponentType type, BloodGroup recipient, int quantity)
            throws BloodBankException {
        BloodStorageUnit<WholeBlood> wholeBloodRack = new BloodStorageUnit<>();
        BloodStorageUnit<Platelet> plateletRack = new BloodStorageUnit<>();
        BloodStorageUnit<Plasma> plasmaRack = new BloodStorageUnit<>();

        for (BloodComponent bag : bags.findAvailable()) {
            if (bag instanceof WholeBlood) {
                wholeBloodRack.add((WholeBlood) bag);
            } else if (bag instanceof Platelet) {
                plateletRack.add((Platelet) bag);
            } else if (bag instanceof Plasma) {
                plasmaRack.add((Plasma) bag);
            }
        }

        LocalDate today = LocalDate.now();
        List<BloodComponent> result = new ArrayList<>();
        switch (type) {
            case WHOLE_BLOOD:
                result.addAll(wholeBloodRack.findCompatible(recipient, today, quantity));
                break;
            case PLATELET:
                result.addAll(plateletRack.findCompatible(recipient, today, quantity));
                break;
            default:
                result.addAll(plasmaRack.findCompatible(recipient, today, quantity));
                break;
        }
        return result;
    }
}
