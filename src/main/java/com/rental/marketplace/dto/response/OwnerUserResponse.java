package com.rental.marketplace.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerUserResponse {
    private Long id;
    private String email;
    private String name;
    private String phone;
    private String role;
}
