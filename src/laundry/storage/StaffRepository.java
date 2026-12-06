package laundry.storage;

import laundry.model.Role;
import laundry.model.Staff;

import java.nio.file.Path;

public class StaffRepository extends FileRepository<Staff> {
    public StaffRepository(Path dir) {
        super(dir.resolve("staff.txt"));
        load();
    }

    @Override protected String idOf(Staff s) { return s.getId(); }

    @Override
    protected String[] toRow(Staff s) {
        return new String[]{s.getId(), s.getName(), s.getPhone(), s.getEmail(), s.getUsername(),
                s.getPasswordHash(), s.getRoleType().name()};
    }

    @Override
    protected Staff fromRow(String[] r) {
        return new Staff(r[0], r[1], r[2], r[3], r[4], r[5], Role.valueOf(r[6]));
    }
}
