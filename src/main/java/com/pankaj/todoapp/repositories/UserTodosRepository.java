package com.pankaj.todoapp.repositories;

import com.pankaj.todoapp.model.User;
import com.pankaj.todoapp.model.UserToDo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface UserTodosRepository extends JpaRepository<UserToDo, Long> {
    List<UserToDo> findAllUserTodosByUser(User user);
//    @Modifying
//    @Transactional
//    @Query("DELETE FROM UserToDo ut WHERE ut.id = :id AND ut.user = :user")
//    int deleteByIdAndUser(@Param("id") Long id, @Param("user") User user);
}
