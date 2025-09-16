package org.observer.todolist.service;

import org.observer.todolist.enity.Todo;
import org.observer.todolist.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class TodoService {

    final TodoRepository todoRepository ;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> index() {
        return  todoRepository.findAll();
    }
}
