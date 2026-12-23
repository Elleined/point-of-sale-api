package com.elleined.pointofsaleapi.mapper;

public interface CustomMapper<ENTITY, DTO extends com.elleined.pointofsaleapi.dto.DTO> {
    DTO toDTO(ENTITY entity);
}