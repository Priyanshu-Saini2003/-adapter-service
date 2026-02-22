package com.in2it.cats.adapter.util;

import java.io.IOException;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.exception.CatsCustomException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends org.springframework.web.filter.OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final EncryptDecryptUtil encryptDecryptUtil;
    @Value("${role.user.permissions}")
    private String userPermissions;
    @Value("${role.admin.permissions}")
    private String adminPermissions;
    @Value("${role.superadmin.permissions}")
    private String superAdminPermissions;

    public JwtAuthenticationFilter(ObjectMapper objectMapper, EncryptDecryptUtil encryptDecryptUtil) {
        this.objectMapper = objectMapper;
        this.encryptDecryptUtil = encryptDecryptUtil;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws IOException, ServletException {
        String token = extractBearerToken(request);
        if (token != null) {
            try {
                String decryptedToken = encryptDecryptUtil.decrypt(token);
                if (decryptedToken == null) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "UnAuthorized Token");
                    return;
                }
                String[] tokenParts = decryptedToken.split("\\.");
                if (tokenParts.length != 3) {
                    throw new CatsCustomException(new IllegalArgumentException(Constants.TOKEN_IS_INVALID),
                            HttpStatus.INTERNAL_SERVER_ERROR.toString(), "default.error.msg");
                }

                String payload = new String(Base64.getDecoder().decode(tokenParts[1]));
                Map<String, Object> tokenData = objectMapper.readValue(payload, Map.class);
                Map<String, Object> payloadData = (Map<String, Object>) tokenData.get(Constants.PAYLOAD);

                String tenantId = String.valueOf(payloadData.get(Constants.TENANT_ID));
                Map<String, Object> permissionsData = (Map<String, Object>) payloadData.get(Constants.PERMISSIONS);
                String role = permissionsData.get(Constants.USER_ROLE).toString();

                String permissions = getPermissionsForRole(role);
                String productId = request.getHeader("product_id");
                if (productId != null) {
                    boolean hasPermission = checkProductPermissions(payloadData, productId, permissions);
                    if (!hasPermission) {
                        throw new CatsCustomException(new IllegalArgumentException(Constants.PERMISSION_DENIED),
                                HttpStatus.INTERNAL_SERVER_ERROR.toString(), "permission.error.msg");
                    }
                }
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(tenantId, null,
                        Collections.singletonList(new SimpleGrantedAuthority(permissions)));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                request.setAttribute("tenantId", tenantId);
                request.setAttribute("product_id", productId);
            } catch (CatsCustomException e) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
                return;
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token processing failed");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }


    private boolean checkProductPermissions(Map<String, Object> payloadData, String productId, String rolePermissions) {
        List<Map<String, Object>> productPermissions = (List<Map<String, Object>>) payloadData.get("productPermissions");
        for (Map<String, Object> productPermission : productPermissions) {
            if (productId.equals(String.valueOf(productPermission.get("product_id")))) {
                List<String> permissions = (List<String>) productPermission.get("permissions");
                return permissions.contains(rolePermissions.trim());
            }
        }
        return false;
    }


    private String extractBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private String getPermissionsForRole(String role) {
        switch (role) {
            case "user":
                return userPermissions;
            case "admin":
                return adminPermissions;
            case "SuperAdmin":
                return superAdminPermissions;
            default:
                return "read";
        }
    }
}