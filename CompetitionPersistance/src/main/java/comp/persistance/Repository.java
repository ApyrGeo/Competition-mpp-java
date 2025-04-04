package comp.persistance;

import comp.model.Entity;

public interface Repository<ID, E extends Entity<ID>> {
    void add(E entity);
    void update(E entity);
    void remove(E entity);
    E getOne(ID id);
    Iterable<E> getAll();
}
