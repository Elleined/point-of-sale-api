package com.elleined.pointofsaleapi.dto.user;

import com.elleined.pointofsaleapi.dto.DTO;
import com.elleined.pointofsaleapi.dto.store.StoreDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public abstract class UserDTO extends DTO {
    private String name;
    private StoreDTO storeDTO;
}
