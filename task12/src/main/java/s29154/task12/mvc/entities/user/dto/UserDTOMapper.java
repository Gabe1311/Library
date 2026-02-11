package s29154.task12.mvc.entities.user.dto;

import s29154.task12.mvc.entities.user.User;
import java.util.stream.Collectors;

public class UserDTOMapper {

    public static UserDTO map(User user) {
        return new UserDTO(
                user.getEmail(),
                user.getPassword(),
                user.getRoles().stream()
                        .map(r -> r.getName())
                        .collect(Collectors.toSet())
        );
    }
}
