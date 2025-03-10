package mpp.repository;

import mpp.domain.Entity;

public interface Repository<E extends Entity<Integer>> {
    void Add(E entity);
    void Update(E entity);
    void Remove(E entity);
    E GetOne(Integer id);
    Iterable<E> GetAll();
}
