package com.library.dto;

import lombok.Data;

/**
 * User DTO for response
 */
@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String avatar;
    private Integer role;
    private Integer status;
    private String roleName;
    private String statusName;
}
