package laundry.storage;

import java.util.List;
import java.util.Optional;

/** Generic storage contract implemented by every repository. */
public interface Repository<T> {
    List<T> findAll();

    Optional<T> findById(String id);

    void save(T entity);

    boolean delete(String id);
}
