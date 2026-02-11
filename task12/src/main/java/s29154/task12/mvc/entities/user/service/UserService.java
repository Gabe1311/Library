package s29154.task12.mvc.entities.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import s29154.task12.mvc.configs.security.RandomPasswordEncoderService;
import s29154.task12.mvc.entities.publisher.Publisher;
import s29154.task12.mvc.entities.publisher.service.PublisherService;
import s29154.task12.mvc.entities.user.User;
import s29154.task12.mvc.entities.user.UserRole;
import s29154.task12.mvc.entities.user.dto.UserDTO;
import s29154.task12.mvc.entities.user.dto.UserDTOMapper;
import s29154.task12.mvc.entities.user.dto.UserRegistrationDTO;
import s29154.task12.mvc.entities.user.repository.UserRepository;
import s29154.task12.mvc.entities.user.repository.UserRoleRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private final UserRoleRepository roleRepository;
    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final PublisherService publisherService;

    @Autowired
    private final RandomPasswordEncoderService randomEncoder;

    public UserService(UserRoleRepository userRoleRepository, UserRepository userRepository, PublisherService publisherService, RandomPasswordEncoderService randomEncoder) {
        this.roleRepository = userRoleRepository;
        this.userRepository = userRepository;
        this.publisherService = publisherService;
        this.randomEncoder = randomEncoder;
    }
    public Optional<UserDTO> findUserCredentialsByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserDTOMapper::map);
    }

    @Transactional
    public User registerUser(UserRegistrationDTO dto, String roleName) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        User user = new User();
        user.setFirstname(dto.getFirstname());
        user.setLastname(dto.getLastname());
        user.setEmail(dto.getEmail());
        user.setPassword(randomEncoder.encode(dto.getPassword()));

        if(roleName.equals("PUBLISHER")){
            if(!publisherService.existByName(dto.getPublisher())) {
                Publisher publisher = new Publisher();
                publisher.setName(dto.getPublisher());
                publisherService.save(publisher);
            }
            user.setPublisher(publisherService.findByName(dto.getPublisher()));
        }
        user = assignRole(user, roleName);

        userRepository.save(user);
        return user;
    }




    public User assignRole(User user, String roleName) {
        user.getRoles().clear();

        List<UserRole> userRoles = roleRepository.findAll(Sort.by("id"));


        boolean roleFound = false;

        for (UserRole userRole : userRoles) {
            if(userRole.getName().equals(roleName)) {
                roleFound = true;
            }
            if(roleFound) {
                user.getRoles().add(userRole);
            }
        }

        if(!roleFound) {
            throw new RuntimeException("Role does not exist");
        }
        return user;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).get();
    }

    @Transactional
    public void save(User user) {
        userRepository.save(user);
    }

    public List<User> findAll() {
        return (List<User>) userRepository.findAll();
    }
    public User findById(Long id) {
        return userRepository.findById(id).get();
    }
    @Transactional
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
}
