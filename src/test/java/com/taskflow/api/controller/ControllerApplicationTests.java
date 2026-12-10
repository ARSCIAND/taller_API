package com.taskflow.api.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class ControllerApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	@Qualifier("springSecurityFilterChain")
	private Filter springSecurityFilterChain;

	@Autowired
	private EntityManager entityManager;

	@Value("${taskflow.environment}")
	private String environment;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() throws Exception {
		this.mockMvc = TestSecurity.authenticatedMockMvc(context, springSecurityFilterChain);
	}

	@Test
	void contextLoads() {
	}

	@Test
	void categoriesSeededFromDataSql() {
		Long count = entityManager
				.createQuery("SELECT COUNT(c) FROM Category c WHERE c.name IN :names", Long.class)
				.setParameter("names", List.of("Trabajo", "Personal", "Estudio"))
				.getSingleResult();
		assertThat(count).isEqualTo(3L);
	}

	@Test
	void healthEndpointReturnsUp() throws Exception {
		mockMvc.perform(get("/api/v1/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void tasksAndStatsEndpointsWork() throws Exception {
		String initialStats = mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.environment").value(environment))
				.andReturn().getResponse().getContentAsString();
		int total = JsonPath.read(initialStats, "$.totalTasks");
		int completed = JsonPath.read(initialStats, "$.completedTasks");
		int pending = JsonPath.read(initialStats, "$.pendingTasks");
		assertThat(total).isEqualTo(completed + pending);

		String created = mockMvc.perform(post("/api/v1/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"Tarea de prueba\",\"description\":\"Creada por el test\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.completed").value(false))
				.andReturn().getResponse().getContentAsString();
		Number taskId = JsonPath.read(created, "$.id");

		mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks").value(total + 1))
				.andExpect(jsonPath("$.completedTasks").value(completed))
				.andExpect(jsonPath("$.pendingTasks").value(pending + 1));

		mockMvc.perform(patch("/api/v1/tasks/{id}/complete", taskId.longValue()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks").value(total + 1))
				.andExpect(jsonPath("$.completedTasks").value(completed + 1))
				.andExpect(jsonPath("$.pendingTasks").value(pending));
	}
}
