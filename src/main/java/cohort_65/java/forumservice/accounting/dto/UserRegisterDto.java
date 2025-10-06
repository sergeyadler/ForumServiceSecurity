package cohort_65.java.forumservice.accounting.dto;

import cohort_65.java.forumservice.accounting.model.Role;
import lombok.Getter;

import java.util.Set;

@Getter
public class UserRegisterDto {
    String login;
    String password;
    String firstName;
    String lastName;
}
