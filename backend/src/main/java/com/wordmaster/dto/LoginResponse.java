package com.wordmaster.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应 DTO
 */
@Data
@Builder
public class LoginResponse {
    
    private Long userId;
    private String username;
    private String email;
    private String avatar;
    private String token;
}

