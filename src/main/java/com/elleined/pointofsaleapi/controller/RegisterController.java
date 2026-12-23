package com.elleined.pointofsaleapi.controller;

import com.elleined.pointofsaleapi.dto.user.StaffDTO;
import com.elleined.pointofsaleapi.mapper.user.StaffMapper;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.model.user.Staff;
import com.elleined.pointofsaleapi.service.store.StoreService;
import com.elleined.pointofsaleapi.service.user.staff.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/register")
@RequiredArgsConstructor
public class RegisterController {
    private final StaffService staffService;
    private final StaffMapper staffMapper;

    private final StoreService storeService;

    @PostMapping
    public StaffDTO register(@RequestParam("name") String name,
                             @RequestParam("storeId") int storeId,
                             @RequestParam("email") String email,
                             @RequestParam("password") String password,
                             @RequestParam(defaultValue = "false", name = "includeRelatedLinks") boolean includeRelatedLinks) {

        Store store = storeService.getById(storeId);
        Staff staff = staffService.register(name, store, email, password);

        return staffMapper.toDTO(staff);
    }
}
