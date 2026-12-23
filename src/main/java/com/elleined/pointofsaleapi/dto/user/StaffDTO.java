package com.elleined.pointofsaleapi.dto.user;

import com.elleined.pointofsaleapi.model.user.Staff;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class StaffDTO extends UserDTO {
    private String email;
    private Staff.Status status;
}
