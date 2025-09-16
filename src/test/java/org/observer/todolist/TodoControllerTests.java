package org.observer.todolist;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.observer.todolist.enity.Todo;
import org.observer.todolist.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TodoListApplication.class)
@AutoConfigureMockMvc
public class TodoControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    public void setup() {
        todoRepository.deleteAll();
    }
    @Test
    void should_response_empty_list_when_index_with_no_todo() throws Exception {
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

    }

    @Test
    void should_response_one_todo_when_index_with_one_todo() throws Exception {
        Todo todo = new Todo(null, "Buy milk", false);
        todoRepository.save(todo);
        MockHttpServletRequestBuilder request = get("/todos")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].text").value("Buy milk"))
                .andExpect(jsonPath("$[0].done").value(false));

    }

    @Test
    void should_response_201_when_create_todo() throws Exception {
        String newTodoJson = """
                {
                    "text": "Buy milk",
                    "done": false
                }
                """;

        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(newTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void should_response_422_when_create_todo_with_no_text() throws Exception {
        String newTodoJson = """
                {
                    "done": false
                }
                """;

        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(newTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_422_when_create_todo_with_empty_text() throws Exception {
        String newTodoJson = """
                {
                    "text": "   ",
                    "done": false
                }
                """;

        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(newTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_ignore_id_when_create_todo_with_id() throws Exception {
        String newTodoJson = """
                {
                    "id": "client-id",
                    "text": "Buy milk",
                    "done": false
                }
                """;
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(newTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not("client-id")))
                .andExpect(jsonPath("$.text").value("Buy milk"))
                .andExpect(jsonPath("$.done").value(false));
    }


    @Test
    void should_response_200_when_update_both_fields_with_given_id() throws Exception {
        Todo todo = new Todo("123", "old text", false);
        todoRepository.save(todo);

        String updateTodoJson = """
                {
                    "text": "Buy snacks",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.text").value("Buy snacks"))
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void should_ignore_surplus_id_in_body_when_update() throws Exception {
        Todo todo1 = new Todo("123", "old text 123", false);
        Todo todo2 = new Todo("456", "old text 456", false);
        todoRepository.save(todo1);
        todoRepository.save(todo2);

        String updateTodoJson = """
                {
                    "id": "456",
                    "text": "Buy snacks",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("123"))
                .andExpect(jsonPath("$.text").value("Buy snacks"))
                .andExpect(jsonPath("$.done").value(true));

        Todo notUpdated = todoRepository.findById("456").orElseThrow();
        org.assertj.core.api.Assertions.assertThat(notUpdated.getText()).isEqualTo("old text 456");
        org.assertj.core.api.Assertions.assertThat(notUpdated.getDone()).isFalse();
    }

    @Test
    void should_response_404_when_update_non_existing_todo() throws Exception {
        String updateTodoJson = """
                {
                    "text": "Buy snacks",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_response_422_when_update_todo_with_no_text() throws Exception {
        Todo todo = new Todo("123", "old text", false);
        todoRepository.save(todo);

        String updateTodoJson = """
                {
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_422_when_update_todo_with_empty_text() throws Exception {
        Todo todo = new Todo("123", "old text", false);
        todoRepository.save(todo);

        String updateTodoJson = """
                {
                    "text": "   ",
                    "done": true
                }
                """;
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/todos/123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateTodoJson);

        mockMvc.perform(request)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void should_response_204_and_delete_todo_when_delete_existing_todo() throws Exception {
        Todo todo = new Todo("123", "to be deleted", false);
        todoRepository.save(todo);

        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/todos/123")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNoContent());

        org.assertj.core.api.Assertions.assertThat(todoRepository.findById("123")).isEmpty();
    }

    @Test
    void should_response_404_when_delete_non_existing_todo() throws Exception {
        MockHttpServletRequestBuilder request = org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/todos/999")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_allow_cors() throws Exception {
        MockHttpServletRequestBuilder request = options("/todos")
                .header("Access-Control-Request-Method", "GET", "POST", "PUT", "DELETE")
                .header("Origin", "http://localhost:3001");

        mockMvc.perform(request)
                .andExpect(status().isOk());


    }
}
