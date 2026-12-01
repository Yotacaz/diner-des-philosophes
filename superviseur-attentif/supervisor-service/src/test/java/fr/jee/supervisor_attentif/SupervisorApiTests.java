package fr.jee.supervisor_attentif;

import fr.jee.supervisor_attentif.service.LockedForkTable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class SupervisorApiTests {
    @Autowired
    private LockedForkTable forkTable;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void takingBothForksReservesThemTogether() throws Exception {
        try {
            mockMvc.perform(post("/api/forks/take-both")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"philosopherId":10,"firstForkId":0,"secondForkId":1}
                                    """))
                    .andExpect(status().isNoContent());

            mockMvc.perform(get("/api/forks/0/availability"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.available").value(false));
            mockMvc.perform(get("/api/forks/1/availability"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.available").value(false));
        } finally {
            if (!forkTable.isAvailable(0)) {
                forkTable.release(0, 10);
            }
            if (!forkTable.isAvailable(1)) {
                forkTable.release(1, 10);
            }
        }
    }

    @Test
    void busyForkRejectsPairWithoutPartiallyReservingTheOther() throws Exception {
        assertTrue(forkTable.take(1, 11));

        try {
            mockMvc.perform(post("/api/forks/take-both")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"philosopherId":10,"firstForkId":0,"secondForkId":1}
                                    """))
                    .andExpect(status().isConflict());

            mockMvc.perform(get("/api/forks/0/availability"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.available").value(true));
        } finally {
            forkTable.release(1, 11);
        }
    }

    @Test
    void identicalForkIdsAreRejectedAsInvalidInput() throws Exception {
        mockMvc.perform(post("/api/forks/take-both")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"philosopherId":10,"firstForkId":1,"secondForkId":1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void individualForkAcquisitionIsNotExposedOverHttp() throws Exception {
        mockMvc.perform(post("/api/forks/0/take")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"philosopherId\":10}"))
                .andExpect(status().isNotFound());
    }

}
