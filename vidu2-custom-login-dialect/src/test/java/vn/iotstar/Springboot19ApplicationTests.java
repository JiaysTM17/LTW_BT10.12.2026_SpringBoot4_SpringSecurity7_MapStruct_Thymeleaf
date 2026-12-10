package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.security.CustomUserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Springboot19ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Test
    void loginByUsernameAndEmailBothWork() throws Exception {
        UserDetails byUsername = userDetailsService.loadUserByUsername("user01");
        UserDetails byEmail = userDetailsService.loadUserByUsername("user01@gmail.com");

        assertThat(byUsername).isInstanceOf(CustomUserDetails.class);
        assertThat(byEmail).isInstanceOf(CustomUserDetails.class);
        assertThat(((CustomUserDetails) byUsername).getFullName()).isEqualTo("Nguyễn Hữu Trung");
        assertThat(((CustomUserDetails) byEmail).getImages()).isEqualTo("/images/user.png");

        mockMvc.perform(formLogin("/login").user("user01").password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(formLogin("/login").user("user01@gmail.com").password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/").with(user(byUsername)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nguyễn Hữu Trung")))
                .andExpect(content().string(containsString("/images/user.png")));
    }
}
