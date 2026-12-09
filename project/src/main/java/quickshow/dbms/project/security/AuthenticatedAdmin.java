package quickshow.dbms.project.security;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthenticatedAdmin {

    private Integer adminId;
    private String email;
    private String role;
}