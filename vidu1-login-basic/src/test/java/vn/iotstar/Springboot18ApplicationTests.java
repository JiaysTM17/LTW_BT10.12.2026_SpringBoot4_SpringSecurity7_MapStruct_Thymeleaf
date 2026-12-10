package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import vn.iotstar.entity.User;
import vn.iotstar.mapper.UserMapper;
import vn.iotstar.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Springboot18ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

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

    @Test
    void loginWithEmailAndViewHeaderWorks() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("IOTSTAR SHOP")));

        mockMvc.perform(formLogin("/login")
                        .userParameter("email")
                        .user("trungnh@hcmute.edu.vn")
                        .password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(get("/dashboard").with(user("trungnh@hcmute.edu.vn").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("trungnh@hcmute.edu.vn")));
    }
}
