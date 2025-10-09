package cohort_65.java.forumservice.accounting.service;

import cohort_65.java.forumservice.accounting.dao.UserAccountRepository;
import cohort_65.java.forumservice.accounting.dto.PasswordUpdateDto;
import cohort_65.java.forumservice.accounting.dto.UserDto;
import cohort_65.java.forumservice.accounting.dto.UserRegisterDto;
import cohort_65.java.forumservice.accounting.dto.UserUpdateDto;
import cohort_65.java.forumservice.accounting.dto.exception.UserExistsException;
import cohort_65.java.forumservice.accounting.dto.exception.UserNotFoundException;
import cohort_65.java.forumservice.accounting.model.Role;
import cohort_65.java.forumservice.accounting.model.UserAccount;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService {

    final UserAccountRepository userAccountRepository;
    final ModelMapper modelMapper;
    final PasswordEncoder passwordEncoder;

    @Override
    public UserDto register(UserRegisterDto userRegisterDto) {
        if (userAccountRepository.existsById(userRegisterDto.getLogin())) {
            throw new UserExistsException(userRegisterDto.getLogin());
        }
        UserAccount userAccount = modelMapper.map(userRegisterDto, UserAccount.class);
        if ("admin".equalsIgnoreCase(userRegisterDto.getLogin())) {
            userAccount.setRoles(Set.of(Role.ADMIN));
        } else {
            userAccount.setRoles(Set.of(Role.USER));
        }
        String password = passwordEncoder.encode(userAccount.getPassword());
        userAccount.setPassword(password);

        userAccount = userAccountRepository.save(userAccount);
        return modelMapper.map(userAccount, UserDto.class);
    }

    @Override
    public UserDto getUserByLogin(String login) {
        UserAccount userAccount = userAccountRepository.findById(login)
                .orElseThrow(() -> new UserNotFoundException(login));
        return modelMapper.map(userAccount, UserDto.class);
    }

    @Override
    public UserDto removeUserByLogin(String login) {
        UserAccount userAccount = userAccountRepository.findById(login)
                .orElseThrow(() -> new UserNotFoundException(login));
        userAccountRepository.delete(userAccount);
        return modelMapper.map(userAccount, UserDto.class);
    }

    @Override
    public UserDto updateUserByLogin(String login, UserUpdateDto userUpdateDto) {
        UserAccount userAccount = userAccountRepository.findById(login)
                .orElseThrow(() -> new UserNotFoundException(login));
        if (userUpdateDto.getLastName() != null) {
            userAccount.setLastName(userUpdateDto.getLastName());
        }
        if (userUpdateDto.getFirstName() != null) {
            userAccount.setFirstName(userUpdateDto.getFirstName());
        }
        userAccount = userAccountRepository.save(userAccount);
        return modelMapper.map(userAccount, UserDto.class);
    }

    @Override
    public UserDto changeRoleForUser(String login, String role, boolean isAddRole) {
        UserAccount userAccount = userAccountRepository.findById(login)
                .orElseThrow(() -> new UserNotFoundException(login));
        boolean res = isAddRole ? userAccount.addRole(role) : userAccount.removeRole(role);
        if (res) userAccount = userAccountRepository.save(userAccount);
        return modelMapper.map(userAccount, UserDto.class);
    }

    @Override
    public UserDto updatePassword(String login, PasswordUpdateDto passwordUpdateDto) {
        UserAccount user = userAccountRepository.findById(login)
                .orElseThrow(() -> new UserNotFoundException(login));

        // Проверяем текущий пароль
        if (passwordUpdateDto.getCurrentPassword() == null || passwordUpdateDto.getNewPassword() == null) {
            throw new IllegalArgumentException("Password fields must not be null");
        }
        if (!passwordEncoder.matches(passwordUpdateDto.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Wrong current password");
        }

        // Обновляем
        user.setPassword(passwordEncoder.encode(passwordUpdateDto.getNewPassword()));
        user = userAccountRepository.save(user);

        return modelMapper.map(user, UserDto.class);
    }

    @Override
    public void changePassword(String name, String newPassword) {
        UserAccount user = userAccountRepository.findById(name)
                .orElseThrow(() -> new UserNotFoundException(name));
        String password = passwordEncoder.encode(newPassword);
        user.setPassword(password);
        userAccountRepository.save(user);
    }
}
