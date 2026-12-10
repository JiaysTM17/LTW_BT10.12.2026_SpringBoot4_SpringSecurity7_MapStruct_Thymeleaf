package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.service.AuthService;
import vn.iotstar.service.EmailService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShopApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @MockitoBean
    private EmailService emailService;

    @Test
    void contextLoadsAndCrudAndSecurityWork() throws Exception {
        doNothing().when(emailService).sendOtp(anyString(), anyString(), anyString());

        RegisterDTO reg = new RegisterDTO();
        reg.setUsername("student01");
        reg.setEmail("student01@hcmute.edu.vn");
        reg.setFullName("Sinh Viên Xuất Sắc");
        reg.setPassword("123456");
        reg.setConfirmPassword("123456");
        authService.register(reg);

        assertThat(userService.countUsers()).isGreaterThanOrEqualTo(2);

        UserDTO created = userService.findAll("student01", 0, 10).getContent().get(0);
        ProductDTO p = new ProductDTO();
        p.setName("Laptop Test");
        p.setDescription("Mo ta san pham");
        p.setPrice(new BigDecimal("15000000"));
        p.setUserId(created.getId());

        ProductDTO savedProduct = productService.create(p, null);
        assertThat(savedProduct.getId()).isNotNull();
        assertThat(productService.countByUser(created.getId())).isEqualTo(1);

        // Public pages
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(containsString("Dashboard")));
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/forgot-password")).andExpect(status().isOk());

        // Authorization: USER cannot access /users, ADMIN can
        mockMvc.perform(get("/users").with(user("student01").roles("USER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/users").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("student01")));
        mockMvc.perform(get("/products").with(user("student01").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Laptop Test")));
    }
}
