package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.dto.RegisterDTO;
import vn.iotstar.dto.UserDTO;
import vn.iotstar.service.AuthService;
import vn.iotstar.service.EmailService;
import vn.iotstar.service.ProductService;
import vn.iotstar.service.UserService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;

@SpringBootTest
@ActiveProfiles("test")
class ShopApplicationTests {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @MockitoBean
    private EmailService emailService;

    @Test
    void contextLoadsAndCrudWorks() {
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
    }
}
