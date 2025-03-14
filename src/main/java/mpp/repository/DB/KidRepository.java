package mpp.repository.DB;

import mpp.domain.Kid;
import mpp.repository.Repository;

public interface KidRepository extends Repository<Integer, Kid> {
    Kid findKidByName(String name);
}
