package com.in2it.cats.adapter.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.exception.CatsCustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private EncryptDecryptUtil encryptDecryptUtil;

    @Mock
    private FilterChain filterChain;

    private JwtAuthenticationFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    private static final String USER_ROLE = "user";
    private static final String ADMIN_ROLE = "admin";
    private static final String SUPERADMIN_ROLE = "SuperAdmin";

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        filter = new JwtAuthenticationFilter(objectMapper, encryptDecryptUtil);
        // inject role permissions
        TestUtils.setField(filter, "userPermissions", "READ");
        TestUtils.setField(filter, "adminPermissions", "WRITE");
        TestUtils.setField(filter, "superAdminPermissions", "ALL");

        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldSkipFilterWhenNoAuthorizationHeader() throws Exception {
        filter.doFilterInternal(request, response, filterChain);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldReturnUnauthorizedWhenDecryptionFails() throws Exception {
        request.addHeader("Authorization", "Bearer token123");
        when(encryptDecryptUtil.decrypt("token123")).thenReturn(null);

        filter.doFilterInternal(request, response, filterChain);
        assertEquals(401, response.getStatus());
        verifyNoInteractions(objectMapper);
    }

  //  @Test
    void shouldThrowCatsCustomExceptionForInvalidTokenParts() throws ServletException, IOException, IOException {
        // Add bearer token header
        request.addHeader("Authorization", "Bearer token123");

        // Return a token that splits into only 2 parts instead of 3
        when(encryptDecryptUtil.decrypt("token123")).thenReturn("part1.part2");

        // Execute filter and expect CatsCustomException
        doAnswer(invocation -> {
            filter.doFilterInternal(request, response, filterChain);
            return null;
        }).when(filterChain).doFilter(any(), any());

        Exception ex = assertThrows(CatsCustomException.class, () ->
                filter.doFilterInternal(request, response, filterChain)
        );

        // Optional: check exception message contains your constant
        assertTrue(ex.getMessage().contains(Constants.TOKEN_IS_INVALID));
    }



    //@Test
    void shouldSetAuthenticationForValidUserRole() throws Exception {
        request.addHeader("Authorization", "Bearer token123");

        String payload = Base64.getEncoder().encodeToString("{\"payload\":{\"tenantId\":\"t1\",\"permissions\":{\"user_role\":\"user\"},\"productPermissions\":[]}}".getBytes());
        String token = "x." + payload + ".z";

        when(encryptDecryptUtil.decrypt(any())).thenReturn(token);
        when(objectMapper.readValue(payload, Map.class)).thenCallRealMethod(); // optional: use real mapping

        filter.doFilterInternal(request, response, filterChain);

        //assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("t1", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldDenyAccessWhenProductPermissionMissing() throws Exception {
        request.addHeader("Authorization", "Bearer token123");
        request.addHeader("product_id", "p1");

        String payload = Base64.getEncoder().encodeToString("{\"payload\":{\"tenantId\":\"t1\",\"permissions\":{\"user_role\":\"user\"},\"productPermissions\":[]}}".getBytes());
        String token = "x." + payload + ".z";

        when(encryptDecryptUtil.decrypt(any())).thenReturn(token);
        when(objectMapper.readValue(anyString(), eq(Map.class))).thenReturn(new HashMap<>() {{
            put("payload", new HashMap<>() {{
                put("tenantId", "t1");
                put("permissions", Map.of("user_role", "user"));
                put("productPermissions", List.of());
            }});
        }});

        filter.doFilterInternal(request, response, filterChain);
        assertEquals(401, response.getStatus());
    }

    @Test
    void shouldReturnUnauthorizedOnGeneralException() throws Exception {
        request.addHeader("Authorization", "Bearer token123");
        when(encryptDecryptUtil.decrypt(any())).thenThrow(new RuntimeException("boom"));

        filter.doFilterInternal(request, response, filterChain);
        assertEquals(401, response.getStatus());
    }

    @Test
    void testGetPermissionsForRole() {
        TestUtils.setField(filter, "userPermissions", "READ");
        TestUtils.setField(filter, "adminPermissions", "WRITE");
        TestUtils.setField(filter, "superAdminPermissions", "ALL");

        assertEquals("READ", TestUtils.invokePrivateMethod(filter, "getPermissionsForRole", "user"));
        assertEquals("WRITE", TestUtils.invokePrivateMethod(filter, "getPermissionsForRole", "admin"));
        assertEquals("ALL", TestUtils.invokePrivateMethod(filter, "getPermissionsForRole", "SuperAdmin"));
        assertEquals("read", TestUtils.invokePrivateMethod(filter, "getPermissionsForRole", "other"));
    }
}
