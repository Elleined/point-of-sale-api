package com.elleined.pointofsaleapi;

import com.elleined.pointofsaleapi.config.ApplicationConfiguration;
import com.elleined.pointofsaleapi.config.SecurityConfiguration;
import com.elleined.pointofsaleapi.controller.ExceptionController;
import com.elleined.pointofsaleapi.controller.LoginController;
import com.elleined.pointofsaleapi.controller.RegisterController;
import com.elleined.pointofsaleapi.controller.store.StoreController;
import com.elleined.pointofsaleapi.jwt.JWTFilter;
import com.elleined.pointofsaleapi.jwt.JWTService;
import com.elleined.pointofsaleapi.mapper.store.StoreMapperImpl;
import com.elleined.pointofsaleapi.mapper.user.StaffMapperImpl;
import com.elleined.pointofsaleapi.model.store.Store;
import com.elleined.pointofsaleapi.model.user.Staff;
import com.elleined.pointofsaleapi.repository.store.StoreRepository;
import com.elleined.pointofsaleapi.repository.user.StaffRepository;
import com.elleined.pointofsaleapi.service.store.StoreServiceImpl;
import com.elleined.pointofsaleapi.service.user.staff.StaffServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        LoginController.class,
        RegisterController.class,
        StoreController.class,
        ExceptionController.class
})
@Import({
        SecurityConfiguration.class,
        ApplicationConfiguration.class,
        StaffServiceImpl.class,
        StoreServiceImpl.class,
        StaffMapperImpl.class,
        StoreMapperImpl.class,
        JWTService.class,
        JWTFilter.class
})
class AuthFlowIntegrationTest {

    private static final ZoneId MANILA_ZONE = ZoneId.of("Asia/Manila");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private StaffRepository staffRepository;

    @MockitoBean
    private StoreRepository storeRepository;

    @Test
    void registerFlow_existingStore_returnsStaffDto() throws Exception {
        // Arrange
        Store store = Store.builder()
                .id(1)
                .createdAt(LocalDateTime.now(MANILA_ZONE))
                .name("Main Branch")
                .address("123 Market St")
                .contactNumber("09170001111")
                .build();
        when(storeRepository.findById(1)).thenReturn(Optional.of(store));
        when(staffRepository.save(any(Staff.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ResultActions result = mockMvc.perform(post("/register")
                .param("name", "Alice Cashier")
                .param("storeId", "1")
                .param("email", "alice@store.com")
                .param("password", "secret123"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Cashier"))
                .andExpect(jsonPath("$.email").value("alice@store.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.storeDTO.name").value("Main Branch"));
        verify(staffRepository).save(any(Staff.class));
    }

    @Test
    void loginFlow_validCredentials_issuesJwtAcceptedByProtectedEndpoint() throws Exception {
        // Arrange
        String email = "alice@store.com";
        String rawPassword = "secret123";
        Store store = Store.builder()
                .id(1)
                .createdAt(LocalDateTime.now(MANILA_ZONE))
                .name("Main Branch")
                .address("123 Market St")
                .contactNumber("09170001111")
                .build();
        Staff staff = Staff.builder()
                .id(10)
                .name("Alice Cashier")
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .status(Staff.Status.ACTIVE)
                .store(store)
                .build();
        when(staffRepository.findByEmail(anyString())).thenReturn(Optional.of(staff));
        when(storeRepository.findById(1)).thenReturn(Optional.of(store));

        // Act
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .param("email", email)
                        .param("password", rawPassword))
                .andExpect(status().isOk())
                .andReturn();
        String jwt = loginResult.getResponse().getContentAsString();
        ResultActions protectedResult = mockMvc.perform(get("/stores/1")
                .header("Authorization", "Bearer " + jwt));

        // Assert
        assertThat(jwt).isNotBlank();
        protectedResult.andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Main Branch"))
                .andExpect(jsonPath("$.contactNumber").value("09170001111"));
        verify(staffRepository, org.mockito.Mockito.atLeastOnce()).findByEmail(eq(email));
    }

    @Test
    void getStore_missingToken_isRejected() throws Exception {
        // Arrange
        // No Authorization header provided.

        // Act
        ResultActions result = mockMvc.perform(get("/stores/1"));

        // Assert
        result.andExpect(status().is4xxClientError());
    }
}
