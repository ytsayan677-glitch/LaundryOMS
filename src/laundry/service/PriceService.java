package laundry.service;

import laundry.exception.ValidationException;
import laundry.model.GarmentType;
import laundry.model.PriceBook;
import laundry.model.PriceEntry;
import laundry.model.ServiceType;
import laundry.storage.PriceRepository;
import laundry.util.Validator;

import java.util.Map;

/** Lets the administrator change the price list. Edits survive restarts. */
public class PriceService {
    private static final double MAX_PRICE = 100000;

    private final PriceRepository repo;

    public PriceService(PriceRepository repo) {
        this.repo = repo;
        PriceBook.clear();
        for (PriceEntry e : repo.findAll()) PriceBook.set(e.garment(), e.service(), e.price());
    }

    /** Sets the price of one garment for every service in the map (all-or-nothing). */
    public void update(GarmentType garment, Map<ServiceType, Double> prices) throws ValidationException {
        for (Map.Entry<ServiceType, Double> e : prices.entrySet()) {
            double p = e.getValue();
            if (p <= 0) throw new ValidationException(e.getKey().getLabel() + " price must be greater than zero.");
            if (p > MAX_PRICE) throw new ValidationException(e.getKey().getLabel() + " price is too high.");
        }
        for (Map.Entry<ServiceType, Double> e : prices.entrySet()) {
            ServiceType s = e.getKey();
            double p = Validator.round2(e.getValue());
            if (Math.abs(p - PriceBook.standardRate(garment, s)) < 0.001) {
                PriceBook.reset(garment, s);
                repo.delete(PriceBook.key(garment, s));
            } else {
                PriceBook.set(garment, s, p);
                repo.save(new PriceEntry(garment, s, p));
            }
        }
    }

    public void reset(GarmentType garment) {
        for (ServiceType s : ServiceType.values()) {
            PriceBook.reset(garment, s);
            repo.delete(PriceBook.key(garment, s));
        }
    }

    public void resetAll() {
        for (GarmentType g : GarmentType.values()) reset(g);
    }
}
