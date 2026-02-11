package s29154.task12.mvc.configs.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RandomPasswordEncoderService {

    private final Map<String, PasswordEncoder> encoders;
    private final SecureRandom random = new SecureRandom();

    public RandomPasswordEncoderService(
            @Qualifier("passwordEncoders") Map<String, PasswordEncoder> encoders) {
        this.encoders = encoders;
    }

    public String encode(String rawPassword) {
        List<String> keys = new ArrayList<>(encoders.keySet());
        String id = keys.get(random.nextInt(keys.size()));
        return "{" + id + "}" + encoders.get(id).encode(rawPassword);
    }
}
