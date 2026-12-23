package com.elleined.pointofsaleapi.repository.store;

import com.elleined.pointofsaleapi.model.store.Store;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreRepository extends JpaRepository<Store, Integer> {
}