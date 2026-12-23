package com.elleined.pointofsaleapi.dto.product;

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
public class CategoryDTO extends DTO {

    private String name;
    private String description;
    private StoreDTO storeDTO;
}
