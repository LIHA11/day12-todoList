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
    public ResponseEntity<Todo> create(@RequestBody Todo todo) {
        if (todo.getText() == null || todo.getText().trim().isEmpty()) {
            return ResponseEntity.status(422).build();
        }
        Todo saved = todoService.create(todo);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

}
