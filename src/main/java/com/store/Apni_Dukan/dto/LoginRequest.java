package com.store.Apni_Dukan.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    // No need for role here, unless you want to force-select at login (not common)
}
