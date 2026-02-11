package s29154.task12.mvc.entities.user.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userService.findUserCredentialsByEmail(email).map(dto -> User.builder()
                .username(dto.getEmail())
                .password(dto.getPassword())
                .roles(dto.getRoles().toArray(String[] :: new)))
                .orElseThrow(()-> new UsernameNotFoundException("User " + email + " not found")).build();
    }
}
