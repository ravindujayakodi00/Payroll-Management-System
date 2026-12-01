package lk.payroll.platform;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PingController.class)
@Import(SecurityConfig.class)
class PingControllerTest {

  @Autowired MockMvc mvc;

  @MockitoBean JwtDecoder jwtDecoder; // no real identity provider in unit tests

  @Test
  void rejectsRequestsWithoutAToken() throws Exception {
    mvc.perform(get("/api/v1/ping")).andExpect(status().isUnauthorized());
  }

  @Test
  void answersAuthenticatedRequests() throws Exception {
    mvc.perform(get("/api/v1/ping").with(jwt().jwt(j -> j.subject("user-123"))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ok"))
        .andExpect(jsonPath("$.subject").value("user-123"));
  }
}
