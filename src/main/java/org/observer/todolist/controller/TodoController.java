package org.observer.todolist.controller;


import org.observer.todolist.enity.Todo;
import org.observer.todolist.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todos")
public class TodoController {
    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    List<Todo> index() {
        return  todoService.index();
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Todo todo) {
        if (todo.getText() == null) {
            return ResponseEntity.status(422).body(java.util.Collections.singletonMap("error", "Missing required field 'text'"));
        }
        if (todo.getText().trim().isEmpty()) {
            return ResponseEntity.status(422).body(java.util.Collections.singletonMap("error", "Field 'text' cannot be empty"));
        }
        todo.setId(null);
        Todo saved = todoService.create(todo);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Todo todo) {
        if (todo.getText() == null) {
            return ResponseEntity.status(422).body(java.util.Collections.singletonMap("error", "Missing required field 'text'"));
        }
        if (todo.getText().trim().isEmpty()) {
            return ResponseEntity.status(422).body(java.util.Collections.singletonMap("error", "Field 'text' cannot be empty"));
        }
        todo.setId(id);
        Todo updated = todoService.update(id, todo);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(java.util.Collections.singletonMap("error", "Todo not found"));
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        boolean deleted = todoService.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(java.util.Collections.singletonMap("error", "Todo not found"));
        }
    }

}
