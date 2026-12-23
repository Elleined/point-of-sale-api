package com.elleined.pointofsaleapi.service.user;

import com.elleined.pointofsaleapi.model.user.User;
import com.elleined.pointofsaleapi.service.CustomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService<T extends User> extends CustomService<T> {
    Page<T> getAll(Pageable pageable);
}
