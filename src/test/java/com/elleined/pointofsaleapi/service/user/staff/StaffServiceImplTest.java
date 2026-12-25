package com.elleined.pointofsaleapi.service.user.staff;

import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.jwt.JWTService;
import com.elleined.pointofsaleapi.mapper.user.StaffMapper;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.model.user.Staff;
import com.elleined.pointofsaleapi.repository.user.StaffRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffServiceImplTest {

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private StaffMapper staffMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StaffServiceImpl staffService;

    @Test
    void login_validCredentials_returnsJwtToken() {
        // Arrange
        String email = "cashier@store.com";
        String password = "secret";
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(anyString())).thenReturn("jwt-token");

        // Act
        String token = staffService.login(email, password);

        // Assert
        assertThat(token).isEqualTo("jwt-token");
        verify(authenticationManager).authenticate(argThat(auth ->
                email.equals(auth.getPrincipal()) && password.equals(auth.getCredentials())));
        verify(jwtService).generateToken(eq(email));
    }

    @Test
    void login_unauthenticated_throwsUsernameNotFoundException() {
        // Arrange
        String email = "cashier@store.com";
        String password = "wrong";
        Authentication authentication = mock(Authentication.class);
        when(authentication.isAuthenticated()).thenReturn(false);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        // Act
        Throwable thrown = catchThrowable(() -> staffService.login(email, password));

        // Assert
        assertThat(thrown)
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Invalid credential");
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void register_validDetails_encodesPasswordAndSavesStaff() {
        // Arrange
        Store store = Store.builder().id(1).name("Main Store").build();
        Staff mappedStaff = Staff.builder()
                .id(10)
                .name("Jane Doe")
                .email("jane@store.com")
                .password("encoded-pass")
                .store(store)
                .status(Staff.Status.ACTIVE)
                .build();
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-pass");
        when(staffMapper.toEntity(anyString(), any(Store.class), anyString(), anyString()))
                .thenReturn(mappedStaff);

        // Act
        Staff result = staffService.register("Jane Doe", store, "jane@store.com", "plain-pass");

        // Assert
        assertThat(result).isSameAs(mappedStaff);
        verify(passwordEncoder).encode(eq("plain-pass"));
        verify(staffMapper).toEntity(eq("Jane Doe"), eq(store), eq("jane@store.com"), eq("encoded-pass"));
        verify(staffRepository).save(eq(mappedStaff));
    }

    @Test
    void getById_existingStaff_returnsStaff() {
        // Arrange
        Staff staff = Staff.builder().id(7).email("staff@store.com").build();
        when(staffRepository.findById(7)).thenReturn(Optional.of(staff));

        // Act
        Staff result = staffService.getById(7);

        // Assert
        assertThat(result).isSameAs(staff);
    }

    @Test
    void getById_missingStaff_throwsResourceNotFoundException() {
        // Arrange
        when(staffRepository.findById(99)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> staffService.getById(99));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getByJWT_existingEmail_returnsStaff() {
        // Arrange
        String header = "Bearer valid.jwt.token";
        Staff staff = Staff.builder().id(3).email("staff@store.com").build();
        when(jwtService.getEmail(anyString())).thenReturn("staff@store.com");
        when(staffRepository.findByEmail(anyString())).thenReturn(Optional.of(staff));

        // Act
        Staff result = staffService.getByJWT(header);

        // Assert
        assertThat(result).isSameAs(staff);
        verify(jwtService).getEmail(eq(header));
        verify(staffRepository).findByEmail(eq("staff@store.com"));
    }

    @Test
    void getByJWT_missingEmail_throwsResourceNotFoundException() {
        // Arrange
        String header = "Bearer valid.jwt.token";
        when(jwtService.getEmail(anyString())).thenReturn("missing@store.com");
        when(staffRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> staffService.getByJWT(header));

        // Assert
        assertThat(thrown)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing@store.com");
    }

    @Test
    void updateStatus_validStatus_updatesAndSavesStaff() {
        // Arrange
        Staff staff = Staff.builder().id(4).status(Staff.Status.ACTIVE).build();

        // Act
        staffService.updateStatus(staff, Staff.Status.IN_ACTIVE);

        // Assert
        assertThat(staff.getStatus()).isEqualTo(Staff.Status.IN_ACTIVE);
        verify(staffRepository).save(eq(staff));
    }

    @Test
    void getAll_byStatus_delegatesToRepository() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Staff> expected = new PageImpl<>(List.of(Staff.builder().id(1).status(Staff.Status.ACTIVE).build()));
        when(staffRepository.findAll(any(Staff.Status.class), any(Pageable.class))).thenReturn(expected);

        // Act
        Page<Staff> result = staffService.getAll(Staff.Status.ACTIVE, pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(staffRepository).findAll(eq(Staff.Status.ACTIVE), eq(pageable));
    }

    @Test
    void getAll_pageable_delegatesToRepository() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Staff> expected = new PageImpl<>(List.of(Staff.builder().id(1).build()));
        when(staffRepository.findAll(any(Pageable.class))).thenReturn(expected);

        // Act
        Page<Staff> result = staffService.getAll(pageable);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(staffRepository).findAll(eq(pageable));
    }
}
