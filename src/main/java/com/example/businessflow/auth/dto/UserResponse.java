package com.example.businessflow.auth.dto;





import com.example.businessflow.user.Role;
import com.example.businessflow.user.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String phone;
    private String email;
    private Role role;

    public static UserResponse of(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getPhone(), u.getEmail(), u.getRole());
    }
}