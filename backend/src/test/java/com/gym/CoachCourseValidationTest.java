package com.gym;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CoachCourseValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldRejectCourseWhenEndTimeIsBeforeStartTime() throws Exception {
        String payload = "{"
                + "\"name\":\"无效课程\","
                + "\"coachId\":1,"
                + "\"startTime\":\"2030-04-01 20:00:00\"," 
                + "\"endTime\":\"2030-04-01 19:00:00\"," 
                + "\"location\":\"A馆\"," 
                + "\"capacity\":20," 
                + "\"chargeType\":\"FREE\"," 
                + "\"price\":0"
                + "}";

        mockMvc.perform(post("/api/admin/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
