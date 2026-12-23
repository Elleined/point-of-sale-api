package com.elleined.pointofsaleapi.mapper.product;

import com.elleined.pointofsaleapi.dto.product.CategoryDTO;
import com.elleined.pointofsaleapi.mapper.CustomMapper;
import com.elleined.pointofsaleapi.mapper.store.StoreMapper;
import com.elleined.pointofsaleapi.model.product.Category;
import com.elleined.pointofsaleapi.model.store.Store;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(
        componentModel = "spring",
        uses = {
                StoreMapper.class
        }
)
public interface CategoryMapper extends CustomMapper<Category, CategoryDTO> {

    @Override
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "createdAt", source = "createdAt"),

            @Mapping(target = "name", source = "name"),
            @Mapping(target = "description", source = "description"),
            @Mapping(target = "storeDTO", source = "store")
    })
    CategoryDTO toDTO(Category category);

    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())"),

            @Mapping(target = "name", source = "name"),
            @Mapping(target = "description", source = "description"),

            @Mapping(target = "products", expression = "java(new java.util.ArrayList<>())"),
            @Mapping(target = "store", source = "store")
    })
    Category toEntity(String name,
                      String description,
                      Store store);
}
