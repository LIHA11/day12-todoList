package org.observer.todolist.service;

import org.observer.todolist.enity.Todo;
import org.observer.todolist.repository.TodoRepository;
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

    public Todo create(Todo todo) {
        return todoRepository.save(todo);
    }

    public Todo update(String id, Todo update) {
        return todoRepository.findById(id).map(existing -> {
            existing.setText(update.getText());
            existing.setDone(update.getDone());
            return todoRepository.save(existing);
        }).orElse(null);
    }

    public boolean delete(String id) {
        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
