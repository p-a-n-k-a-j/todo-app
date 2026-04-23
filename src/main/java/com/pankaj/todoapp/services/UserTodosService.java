package com.pankaj.todoapp.services;

import com.pankaj.todoapp.exception.ResourceNotFoundException;
import com.pankaj.todoapp.model.User;
import com.pankaj.todoapp.model.UserToDo;
import com.pankaj.todoapp.repositories.UserRepository;
import com.pankaj.todoapp.repositories.UserTodosRepository;
import com.pankaj.todoapp.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class UserTodosService {
    @Autowired
    UserRepository userRepository;
    UserTodosRepository userTodosRepository;
    public UserTodosService(UserTodosRepository userTodosRepository){
        this.userTodosRepository = userTodosRepository;
    }

    public List<UserToDo> getAllTodosOfCurrentUser(User user) {
        return userTodosRepository.findAllUserTodosByUser(user);

    }

    public void saveTodo(UserToDo userToDo, CustomUserDetails customUserDetails) {
       userToDo.setUser(customUserDetails.getUser());
        userTodosRepository.save(userToDo);
    }
    @Transactional
    public void deleteTodo(Long todoId, User user) {
// one way of doing this
//        int deletedCount = userTodosRepository.deleteByIdAndUser(todoId, user);
//
//        if (deletedCount == 0) {
//            throw new ResourceNotFoundException("Not found or unauthorized.");
//        }
      //todo: another way of doing this
        User managedUser = userRepository.findById(user.getId()).orElseThrow(()-> new ResourceNotFoundException("Resource not found."));
        UserToDo userToDo = userTodosRepository.findById(todoId).orElseThrow(()-> new ResourceNotFoundException("Resource not found."));

        managedUser.getUserTodos().remove(userToDo); // this will remove from db as well.
        System.out.println("DELETED FROM DB WITH QUERY");
    }





    public void updateUserTodoPartially(Long id, UserToDo userToDo, Long currentUserId) {
        UserToDo foundedUserTodo = userTodosRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User todo Not Found!"));

        if(foundedUserTodo.getUser().getId().equals(currentUserId)){
            if(userToDo.getTitle() != null)foundedUserTodo.setTitle(userToDo.getTitle());
            if(userToDo.getDescription()!= null)foundedUserTodo.setDescription(userToDo.getDescription());
            if(userToDo.getCategory() != null)foundedUserTodo.setCategory(userToDo.getCategory());
            if(userToDo.getDueDate() != null) foundedUserTodo.setDueDate(userToDo.getDueDate());
            if(userToDo.getPriority() != null) foundedUserTodo.setPriority(userToDo.getPriority());
            foundedUserTodo.setCompleted(userToDo.isCompleted());
            foundedUserTodo.setUpdatedAt(new Date());
            userTodosRepository.save(foundedUserTodo);
            return;
        }
        throw new RuntimeException("Unauthorized access happened..");
    }
//update the whole userTodo
    public void updateUserTodo(Long id, UserToDo userToDo, Long currentUserId) {
        UserToDo foundedTodo = userTodosRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("user Todo not found"));
        if(foundedTodo.getUser().getId().equals(currentUserId)){
            if(userToDo.getTitle() == null || userToDo.getPriority() == null || userToDo.getDescription()==null
            || userToDo.getDueDate() == null || userToDo.getCategory()==null ){
                throw new IllegalArgumentException("Missing userTodo details");

            }
            else{
                foundedTodo.setTitle(userToDo.getTitle());
                foundedTodo.setDescription(userToDo.getDescription());
                foundedTodo.setPriority(userToDo.getPriority());
                foundedTodo.setCompleted(userToDo.isCompleted());
                foundedTodo.setCategory(userToDo.getCategory());
                foundedTodo.setUpdatedAt(new Date());
                foundedTodo.setDueDate(userToDo.getDueDate());
                userTodosRepository.save(foundedTodo);

            }
        }
    }




}
