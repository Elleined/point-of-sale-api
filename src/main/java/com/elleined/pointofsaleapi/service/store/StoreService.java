package com.elleined.pointofsaleapi.service.store;

import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.service.CustomService;

public interface StoreService extends CustomService<Store> {
    Store save(String name,
               String address,
               String contactNumber);
}
