package org.observer.todolist.controller;


import org.observer.todolist.dto.TodoRequest;
import org.observer.todolist.dto.TodoResponse;
import org.observer.todolist.dto.mapper.TodoMapper;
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
    public ResponseEntity<List<TodoResponse>> index() {
        List<TodoResponse> responses = TodoMapper.toResponseList(todoService.index());
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(@RequestBody TodoRequest todo) {
        if (todo.getText() == null) {
            return ResponseEntity.status(422).build();
        }
        if (todo.getText().trim().isEmpty()) {
            return ResponseEntity.status(422).build();
        }
        todo.setId(null);
        Todo saved = todoService.create(TodoMapper.toEntity(todo));
        TodoResponse response = TodoMapper.toResponse(saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> update(@PathVariable String id, @RequestBody TodoRequest todo) {
        if (todo.getText() == null) {
            return ResponseEntity.status(422).build();
        }
        if (todo.getText().trim().isEmpty()) {
            return ResponseEntity.status(422).build();
        }
        todo.setId(id);
        Todo updated = todoService.update(id, TodoMapper.toEntity(todo));
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        TodoResponse response = TodoMapper.toResponse(updated);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        boolean deleted = todoService.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

}
