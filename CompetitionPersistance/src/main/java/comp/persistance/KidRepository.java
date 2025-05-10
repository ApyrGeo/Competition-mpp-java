package comp.persistance;


import comp.model.hibernate.Kid;

public interface KidRepository extends Repository<Integer, Kid> {
    Kid findKidByName(String name);
    Kid findKidByNameAndCNP(String name, String CNP);
}
