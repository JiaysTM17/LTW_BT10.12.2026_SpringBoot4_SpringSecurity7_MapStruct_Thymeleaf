package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class Springboot18ApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Test
    void contextLoadsAndSeedsAdmin() {
        User admin = userRepository.findByEmailWithRole("trungnh@hcmute.edu.vn").orElse(null);
        assertThat(admin).isNotNull();
        assertThat(admin.isEnabled()).isTrue();
        assertThat(userMapper.toDto(admin).getRoleName()).isEqualTo("ADMIN");
    }
}
