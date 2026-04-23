package com.pankaj.todoapp.controllers;

import com.pankaj.todoapp.model.UserToDo;
import com.pankaj.todoapp.security.CustomUserDetails;
import com.pankaj.todoapp.services.UserTodosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("api/todos")
public class UserTodosController {

    UserTodosService userTodosService;
    public UserTodosController(UserTodosService userTodosService){
        this.userTodosService = userTodosService;
    }
    @GetMapping("/get-all")
    public ResponseEntity<?> getAllTodos(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        List<UserToDo> todos = userTodosService.getAllTodosOfCurrentUser(customUserDetails.getUser());
        return ResponseEntity.ok(Map.of("todos", todos));
    }


    @PostMapping("/save")
    public ResponseEntity<?> saveTodos(@RequestBody UserToDo userToDo, @AuthenticationPrincipal CustomUserDetails customUserDetails){
         userTodosService.saveTodo(userToDo, customUserDetails);
         return ResponseEntity.status(HttpStatus.CREATED)
                 .body(Map.of("message", "saved todo successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails customUserDetails){
        System.out.println("Request with id"+ id + " user"+ customUserDetails.getRealName());
        userTodosService.deleteTodo(id, customUserDetails.getUser());
            return ResponseEntity.ok(Map.of("message", "Todo deleted successfully.."));

    }
    @PatchMapping("/partial-update/{id}")
    public ResponseEntity<?> updateUserTodoPartially(@PathVariable Long id, @RequestBody UserToDo userToDo,@AuthenticationPrincipal CustomUserDetails customUserDetails){
            userTodosService.updateUserTodoPartially(id, userToDo,customUserDetails.getId());
            return ResponseEntity.ok(Map.of("message", "User Todo Successfully Updated."));

    }

    @PutMapping("{id}")
    public ResponseEntity<?> updateUserTodo( @PathVariable Long id, @RequestBody UserToDo userToDo, @AuthenticationPrincipal CustomUserDetails customUserDetails){
        userTodosService.updateUserTodo(id, userToDo, customUserDetails.getId());
        return ResponseEntity.ok(Map.of("message", "user todo successfully updated"));
    }



}
