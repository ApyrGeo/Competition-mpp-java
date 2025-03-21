package mpp.repository;

import mpp.domain.Kid;

public interface KidRepository extends Repository<Integer, Kid> {
    Kid findKidByName(String name);
    Kid findKidByNameAndCNP(String name, String CNP);
}
