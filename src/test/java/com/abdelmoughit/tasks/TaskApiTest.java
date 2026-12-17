package com.abdelmoughit.tasks;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
class TaskApiTest {
    @Autowired WebApplicationContext context;
    MockMvc mvc;
    @BeforeEach void setup() { mvc=MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build(); }
    String registerAndLogin(String email) throws Exception {
        String body="{\"email\":\""+email+"\",\"password\":\"example-password-123\"}";
        mvc.perform(post("/api/auth/register").contentType("application/json").content(body)).andExpect(status().isCreated());
        String response=mvc.perform(post("/api/auth/login").contentType("application/json").content(body))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+JsonPath.read(response,"$.accessToken");
    }
    @Test void requiresAuthentication() throws Exception { mvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized()); }
    @Test void crudAndOwnerIsolation() throws Exception {
        String alice=registerAndLogin("alice@example.com"), bob=registerAndLogin("bob@example.com");
        String task="{\"title\":\"Review API\",\"completed\":false}";
        String response=mvc.perform(post("/api/tasks").header("Authorization",alice).contentType("application/json").content(task))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        Number id=JsonPath.read(response,"$.id");
        mvc.perform(get("/api/tasks/"+id).header("Authorization",bob)).andExpect(status().isNotFound());
        mvc.perform(put("/api/tasks/"+id).header("Authorization",bob).contentType("application/json").content(task)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/tasks/"+id).header("Authorization",bob)).andExpect(status().isNotFound());
        mvc.perform(get("/api/tasks").header("Authorization",bob)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(put("/api/tasks/"+id).header("Authorization",alice).contentType("application/json")
            .content("{\"title\":\"Reviewed\",\"completed\":true}")).andExpect(status().isOk()).andExpect(jsonPath("$.completed").value(true));
        mvc.perform(post("/api/tasks").header("Authorization",alice).contentType("application/json").content("{\"title\":\"\",\"completed\":false}"))
            .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/tasks/"+id).header("Authorization",alice)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/"+id).header("Authorization",alice)).andExpect(status().isNotFound());
    }
}
