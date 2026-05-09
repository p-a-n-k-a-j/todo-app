package com.pankaj.todoapp.services;

import com.pankaj.todoapp.config.SecurityConfig;
import com.pankaj.todoapp.dtos.SignupUserRequest;
import com.pankaj.todoapp.dtos.UpdateUserRequest;
import com.pankaj.todoapp.dtos.UserDto;
import com.pankaj.todoapp.model.User;
import com.pankaj.todoapp.repositories.UserRepository;
import com.pankaj.todoapp.security.CustomUserDetails;
import com.pankaj.todoapp.security.CustomUserDetailsService;
import com.pankaj.todoapp.util.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JWTUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userDetailsService;

    @Autowired
    public UserService(UserRepository userRepository, JWTUtil jwtUtil, PasswordEncoder passwordEncoder, CustomUserDetailsService userDetailsService){
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }
    public UserDto register(SignupUserRequest request) {
        Optional<User> userFound = userRepository.findByEmail(request.getEmail());
        if(userFound.isPresent()){
            throw new RuntimeException("User already in use");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setActive(true);
        user.setRefreshToken(null);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        UserDto userDto = new UserDto();
        userDto.setId(savedUser.getId());
        userDto.setUsername(savedUser.getUsername());
        userDto.setEmail(savedUser.getEmail());
        userDto.setRole(savedUser.getRole());
        userDto.setActive(savedUser.isActive());
        return userDto;
    }
    public Map<String, String> afterLoginGenerateToken(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found!"));


        if (passwordEncoder.matches(password, user.getPassword())) {
            CustomUserDetails userDetails = new CustomUserDetails(user);
            String accessToken= jwtUtil.generateAccessToken( userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);
            user.setRefreshToken(refreshToken);
            userRepository.save(user);
            return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
        } else {
            throw new BadCredentialsException("Invalid password");
        }
    }


    public void updateCredential(Long id, UpdateUserRequest updateUserDto) {
        if(updateUserDto == null){
            throw new RuntimeException("Missing credentials");
        }
        User userFound =userRepository.findById(id)
                .orElseThrow(()-> new UsernameNotFoundException("User Not Found!"));

       if(updateUserDto.getUsername() != null) userFound.setUsername(updateUserDto.getUsername());
       if(updateUserDto.getPassword() != null) userFound.setPassword(passwordEncoder.encode(updateUserDto.getPassword()));
       userRepository.save(userFound);

    }

    public void deleteUserAccount(Long id) {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));
            userRepository.delete(user);
        }


    public UserDto getUserProfile(CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setUsername(user.getUsername());
        userDto.setEmail(user.getEmail());
        userDto.setRole(user.getRole());
        userDto.setActive(user.isActive());
        return userDto;


    }

    public Map<String, String> refreshToken(String refreshUserToken) {
       try {
           if (refreshUserToken == null || refreshUserToken.isBlank()) {
               throw new IllegalArgumentException("Refresh token required");
           }
           String username = jwtUtil.extractUsername(refreshUserToken);

           User user = userRepository.findByEmail(username)
                   .orElseThrow(()-> new UsernameNotFoundException("User Not Found"));

           if (!refreshUserToken.equals(user.getRefreshToken())) {
               throw new RuntimeException("Invalid Refresh token");
           }

           CustomUserDetails customUserDetails =  userDetailsService.loadUserByUsername(username);
           if (jwtUtil.validate(refreshUserToken, customUserDetails)) {
               String accessToken = jwtUtil.generateAccessToken(customUserDetails);
               String refreshToken = jwtUtil.generateRefreshToken(customUserDetails);
               user.setRefreshToken(refreshToken);
               userRepository.save(user);
               return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
           }else{
               throw new RuntimeException("Invalid Refresh Token");
           }
       }catch (Exception e){
           throw new RuntimeException("Failed to refresh token "+ e.getMessage());
       }

    }
}
