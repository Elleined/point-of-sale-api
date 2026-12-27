package com.elleined.pointofsaleapi.jwt;

import com.elleined.pointofsaleapi.model.user.Staff;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JWTFilterTest {

    @Mock
    private JWTService jwtService;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JWTFilter jwtFilter;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_missingAuthorizationHeader_delegatesWithoutAuthenticating() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        // Act
        jwtFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(jwtService, never()).getEmail(anyString());
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(filterChain).doFilter(eq(request), eq(response));
    }

    @Test
    void doFilterInternal_nonBearerHeader_delegatesWithoutAuthenticating() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic dXNlcjpwYXNz");
        MockHttpServletResponse response = new MockHttpServletResponse();

        // Act
        jwtFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(jwtService, never()).getEmail(anyString());
        verify(filterChain).doFilter(eq(request), eq(response));
    }

    @Test
    void doFilterInternal_validBearerToken_setsSecurityContextAuthentication() throws Exception {
        // Arrange
        String email = "alice@store.com";
        String header = "Bearer valid.jwt.token";
        UserDetails userDetails = Staff.builder().email(email).password("hashed").build();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", header);
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.getEmail(eq(header))).thenReturn(email);
        when(userDetailsService.loadUserByUsername(eq(email))).thenReturn(userDetails);
        when(jwtService.isTokenValid(eq(header), any(UserDetails.class))).thenReturn(true);

        // Act
        jwtFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo(userDetails);
        verify(filterChain).doFilter(eq(request), eq(response));
    }

    @Test
    void doFilterInternal_invalidBearerToken_leavesSecurityContextUnauthenticated() throws Exception {
        // Arrange
        String email = "alice@store.com";
        String header = "Bearer invalid.jwt.token";
        UserDetails userDetails = Staff.builder().email(email).password("hashed").build();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", header);
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.getEmail(eq(header))).thenReturn(email);
        when(userDetailsService.loadUserByUsername(eq(email))).thenReturn(userDetails);
        when(jwtService.isTokenValid(eq(header), any(UserDetails.class))).thenReturn(false);

        // Act
        jwtFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(eq(request), eq(response));
    }

    @Test
    void doFilterInternal_alreadyAuthenticated_skipsUserDetailsLookup() throws Exception {
        // Arrange
        String header = "Bearer valid.jwt.token";
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", header);
        MockHttpServletResponse response = new MockHttpServletResponse();
        UsernamePasswordAuthenticationToken existingAuth =
                new UsernamePasswordAuthenticationToken("existing", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(existingAuth);
        when(jwtService.getEmail(eq(header))).thenReturn("alice@store.com");

        // Act
        jwtFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(existingAuth);
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(filterChain).doFilter(eq(request), eq(response));
    }
}
