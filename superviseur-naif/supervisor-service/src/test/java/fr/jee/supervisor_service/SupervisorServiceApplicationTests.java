package fr.jee.supervisor_service;

import fr.jee.dining.forks.ForkTable;
import fr.jee.dining.forks.ForkTableContractTest;
import fr.jee.supervisor_service.service.InMemoryForkTable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class SupervisorServiceApplicationTests extends ForkTableContractTest {
    @Autowired
    private InMemoryForkTable forkTable;

    @Autowired
    private MockMvc mockMvc;

    @Override
    protected ForkTable createForkTable() {
        return new InMemoryForkTable(5);
    }

    @Test
    void availabilityEndpointReportsCurrentState() throws Exception {
        mockMvc.perform(get("/api/forks/0/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.forkId").value(0))
                .andExpect(jsonPath("$.available").value(true));

        forkTable.take(0, 10);

        mockMvc.perform(get("/api/forks/0/availability"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false));

        forkTable.release(0, 10);
    }

    @Test
    void takingAnOccupiedForkReturnsConflict() throws Exception {
        mockMvc.perform(post("/api/forks/1/take")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"philosopherId\":10}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/forks/1/take")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"philosopherId\":11}"))
                .andExpect(status().isConflict());
    }

    @Test
    void onlyTheHolderCanReleaseAFork() throws Exception {
        mockMvc.perform(post("/api/forks/2/take")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"philosopherId\":10}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/forks/2/holder/11"))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/api/forks/2/holder/10"))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidForkIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/forks/5/availability"))
                .andExpect(status().isBadRequest());
    }
}
