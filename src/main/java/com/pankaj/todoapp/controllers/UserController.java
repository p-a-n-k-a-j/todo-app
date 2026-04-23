package com.pankaj.todoapp.controllers;

import com.pankaj.todoapp.dtos.LoginRequest;
import com.pankaj.todoapp.dtos.SignupUserRequest;
import com.pankaj.todoapp.dtos.UpdateUserRequest;
import com.pankaj.todoapp.dtos.UserDto;
import com.pankaj.todoapp.security.CustomUserDetails;
import com.pankaj.todoapp.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("api/user")
public class UserController {

    private final UserService userService;
   public UserController(UserService userService){
        this.userService = userService;
   }
    @PostMapping("/auth/sign-up")
    public ResponseEntity<?> signUp(@RequestBody SignupUserRequest request){
         userService.register(request);
         return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "user Created Successfully"));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> loginAndGenerateToken(@RequestBody LoginRequest request) {
//        System.out.println("for login I get request here.");
           Map<String, String> accessTokenOrRefreshToken = userService.afterLoginGenerateToken(request.getEmail(), request.getPassword());
           return ResponseEntity.ok(accessTokenOrRefreshToken);

    }
    @GetMapping("/me")
    public UserDto getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
    return userService.getUserProfile(userDetails);
    }

    @PatchMapping("/update")
    public ResponseEntity<?> update(@RequestBody UpdateUserRequest updateDto, @AuthenticationPrincipal CustomUserDetails userDetails){
       userService.updateCredential(userDetails.getId(), updateDto);
       return ResponseEntity.ok(Map.of("message", "profile updated successfully"));

    }

    @DeleteMapping("/delete-account")
    public ResponseEntity<?> deleteAccount(@AuthenticationPrincipal CustomUserDetails userDetails){
       userService.deleteUserAccount(userDetails.getId());
       return ResponseEntity.ok(Map.of("message", "Account deleted Successfully"));
    }

    @PostMapping("/auth/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
            String refreshToken = request.get("refreshToken");
            Map<String, String> tokens = userService.refreshToken(refreshToken);
            return ResponseEntity.ok(tokens);

    }

}
