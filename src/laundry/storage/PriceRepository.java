package laundry.storage;

import laundry.model.GarmentType;
import laundry.model.PriceEntry;
import laundry.model.ServiceType;

import java.nio.file.Path;

/** Stores only the prices that differ from the standard rates. */
public class PriceRepository extends FileRepository<PriceEntry> {
    public PriceRepository(Path dir) {
        super(dir.resolve("prices.txt"));
        load();
    }

    @Override protected String idOf(PriceEntry e) { return e.id(); }

    @Override
    protected String[] toRow(PriceEntry e) {
        return new String[]{e.garment().name(), e.service().name(), String.valueOf(e.price())};
    }

    @Override
    protected PriceEntry fromRow(String[] r) {
        return new PriceEntry(GarmentType.valueOf(r[0]), ServiceType.valueOf(r[1]), Double.parseDouble(r[2]));
    }
}
