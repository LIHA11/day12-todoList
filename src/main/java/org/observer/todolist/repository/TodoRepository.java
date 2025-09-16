package org.observer.todolist.repository;

import org.observer.todolist.enity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TodoRepository extends JpaRepository<Todo, String> {
}
