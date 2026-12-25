package com.elleined.pointofsaleapi.service.store;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.mapper.store.StoreMapper;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.repository.store.StoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreServiceImplTest {

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private StoreMapper storeMapper;

    @InjectMocks
    private StoreServiceImpl storeService;

    @Test
    void save_validStore_mapsAndPersistsStore() {
        // Arrange
        Store store = Store.builder()
                .id(1)
                .name("Corner Shop")
                .address("123 Main St")
                .contactNumber("09171234567")
                .build();
        when(storeMapper.toEntity(anyString(), anyString(), anyString())).thenReturn(store);

        // Act
        Store result = storeService.save("Corner Shop", "123 Main St", "09171234567");

        // Assert
        assertThat(result).isSameAs(store);
        verify(storeMapper).toEntity(eq("Corner Shop"), eq("123 Main St"), eq("09171234567"));
        verify(storeRepository).save(eq(store));
    }

    @Test
    void getById_existingStore_returnsStore() {
        // Arrange
        Store store = Store.builder().id(2).name("Annex").build();
        when(storeRepository.findById(2)).thenReturn(Optional.of(store));

        // Act
        Store result = storeService.getById(2);

        // Assert
        assertThat(result).isSameAs(store);
    }

    @Test
    void getById_missingStore_throwsResourceNotFoundException() {
        // Arrange
        when(storeRepository.findById(404)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> storeService.getById(404));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("404");
    }
}
