package com.bloodbank.service;

import com.bloodbank.exception.BloodBankException;
import com.bloodbank.exception.IncompatibleBloodException;
import com.bloodbank.exception.ValidationException;
import com.bloodbank.model.BloodComponent;
import com.bloodbank.model.BloodGroup;
import com.bloodbank.model.BloodRequest;
import com.bloodbank.model.ComponentType;
import com.bloodbank.model.Role;
import com.bloodbank.model.User;
import com.bloodbank.repository.BloodBagRepository;
import com.bloodbank.repository.RequestRepository;
import com.bloodbank.security.AccessControl;

import java.util.List;

public class RequestService {
    private final RequestRepository requests;
    private final BloodBagRepository bags;
    private final StockService stock;

    public RequestService(RequestRepository requests, BloodBagRepository bags, StockService stock) {
        this.requests = requests;
        this.bags = bags;
        this.stock = stock;
    }

    public List<BloodRequest> getAll(User admin) throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        return requests.findAll();
    }

    public void create(User admin, String hospital, BloodGroup group, ComponentType type, int quantity)
            throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        if (hospital.trim().isEmpty()) {
            throw new ValidationException("Nama rumah sakit wajib diisi.");
        }
        if (quantity <= 0 || quantity > 100) {
            throw new ValidationException("Jumlah kantong harus antara 1 dan 100.");
        }
        requests.insert(hospital.trim(), group, type, quantity);
    }
  public int fulfill(User admin, int requestId) throws BloodBankException {
        AccessControl.require(admin, Role.LAB_ADMIN);
        BloodRequest request = requests.findById(requestId);
        if (request == null) {
            throw new ValidationException("Permintaan tidak ditemukan.");
        }
        if (request.getStatus() != BloodRequest.Status.PENDING) {
            throw new ValidationException("Permintaan ini sudah dipenuhi.");
        }

        List<BloodComponent> picked = stock.findCompatible(
                request.getComponentType(), request.getBloodGroup(), request.getQuantity());
        if (picked.size() < request.getQuantity()) {
            throw new IncompatibleBloodException("Stok " + request.getComponentType().getLabel()
                    + " yang cocok untuk resipien " + request.getBloodGroup() + " hanya " + picked.size()
                    + " dari " + request.getQuantity() + " kantong yang diminta.");
        }

        for (BloodComponent bag : picked) {
            bags.updateStatus(bag.getId(), BloodComponent.Status.ISSUED);
        }
        requests.updateStatus(requestId, BloodRequest.Status.FULFILLED);
        stock.refreshAlerts();
        return picked.size();
    }
}
