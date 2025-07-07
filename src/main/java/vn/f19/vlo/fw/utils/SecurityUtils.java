package vn.f19.vlo.fw.utils;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vn.f19.vlo.fw.dto.log.CurrentUserDto;
import vn.f19.vlo.fw.web.rest.error.UnauthorizedException;

import java.util.UUID;

public class SecurityUtils {
    
    private static final Gson gson = new Gson();
    
    public static UUID getCurrentUserId() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String userId = request.getHeader("X-Identity-Id");
        
        if (userId == null || userId.isEmpty()) {
            throw new UnauthorizedException("X-Identity-Id header not found");
        }
        
        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Invalid user ID format in X-Identity-Id header");
        }
    }

    public static CurrentUserDto getCurrentUserLogin() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String userInfoJson = request.getHeader("X-Identity-Traits");
        
        if (userInfoJson == null || userInfoJson.isEmpty()) {
            throw new UnauthorizedException("X-Identity-Traits header not found");
        }

        try {
            CurrentUserDto userInfo = gson.fromJson(userInfoJson, CurrentUserDto.class);
            if (userInfo == null) {
                throw new UnauthorizedException("Invalid user info format in X-Identity-Traits header");
            }
            
            return CurrentUserDto.builder()
                    .id(getCurrentUserId())
                    .fullName(userInfo.getFullName())
                    .phoneNumber(userInfo.getPhoneNumber())
                    .build();
        } catch (Exception e) {
            throw new UnauthorizedException("Failed to parse user info from X-Identity-Traits header: " + e.getMessage());
        }
    }
} 