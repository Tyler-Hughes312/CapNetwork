package com.capnetwork.firms;

import com.capnetwork.firms.banks.*;
import com.capnetwork.firms.consulting.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FirmRegistry {
    private static FirmRegistry instance;
    private final Map<String, Firm> firms;
    private final List<Bank> banks;
    private final List<ConsultingFirm> consultingFirms;

    private FirmRegistry() {
        firms = new HashMap<>();
        banks = new ArrayList<>();
        consultingFirms = new ArrayList<>();
    }

    public static FirmRegistry getInstance() {
        if (instance == null) {
            instance = new FirmRegistry();
        }
        return instance;
    }

    public void addBank(Bank bank) {
        if (bank != null && !firms.containsKey(bank.getName())) {
            firms.put(bank.getName(), bank);
            banks.add(bank);
        }
    }

    public void addConsultingFirm(ConsultingFirm firm) {
        if (firm != null && !firms.containsKey(firm.getName())) {
            firms.put(firm.getName(), firm);
            consultingFirms.add(firm);
        }
    }

    public List<Bank> getBanks() {
        return new ArrayList<>(banks);
    }

    public List<ConsultingFirm> getConsultingFirms() {
        return new ArrayList<>(consultingFirms);
    }

    public Firm getFirmByName(String name) {
        return firms.get(name);
    }

    public void addDeadlineToFirm(String firmName, Deadline deadline) {
        Firm firm = firms.get(firmName);
        if (firm != null && deadline != null) {
            firm.addDeadline(deadline);
        }
    }

    public void clear() {
        firms.clear();
        banks.clear();
        consultingFirms.clear();
    }

    public List<Deadline> getAllDeadlines() {
        return firms.values().stream()
                   .flatMap(f -> f.getDeadlines().stream())
                   .collect(Collectors.toList());
    }

    public List<Deadline> getDeadlinesForFirm(String firmName) {
        Firm firm = firms.get(firmName);
        if (firm != null) {
            return new ArrayList<>(firm.getDeadlines());
        }
        return new ArrayList<>();
    }

    public void saveBank(Bank bank) {
        if (bank != null) {
            firms.put(bank.getName(), bank);
            if (!banks.contains(bank)) {
                banks.add(bank);
            }
        }
    }

    public void saveConsultingFirm(ConsultingFirm firm) {
        if (firm != null) {
            firms.put(firm.getName(), firm);
            if (!consultingFirms.contains(firm)) {
                consultingFirms.add(firm);
            }
        }
    }
} 