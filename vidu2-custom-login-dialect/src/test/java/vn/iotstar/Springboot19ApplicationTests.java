package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.security.CustomUserDetailsService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class Springboot19ApplicationTests {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Test
    void loginByUsernameAndEmailBothWork() {
        UserDetails byUsername = userDetailsService.loadUserByUsername("user01");
        UserDetails byEmail = userDetailsService.loadUserByUsername("user01@gmail.com");

        assertThat(byUsername).isInstanceOf(CustomUserDetails.class);
        assertThat(byEmail).isInstanceOf(CustomUserDetails.class);
        assertThat(((CustomUserDetails) byUsername).getFullName()).isEqualTo("Nguyễn Hữu Trung");
        assertThat(((CustomUserDetails) byEmail).getImages()).isEqualTo("/images/user.png");
    }
}
