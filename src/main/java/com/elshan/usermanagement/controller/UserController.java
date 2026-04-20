package com.elshan.usermanagement.controller;

import com.elshan.usermanagement.dto.UserCreateDto;
import com.elshan.usermanagement.dto.UserLoginDto;
import com.elshan.usermanagement.exception.*;
import com.vusal.usermanagement.exception.*;
import com.elshan.usermanagement.repository.UserRepository;
import com.elshan.usermanagement.service.UserService;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserCreateDto userCreateDto) {

        try {
            userService.createUser(userCreateDto);
        } catch (UserNameAlreadyTakenException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Username is already taken");
        } catch (EmailAlreadyUsedException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email is already used");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginDto userLoginDto) {
        try {
            userService.login(userLoginDto);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User must be exist");
        } catch (UserLockedException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("User is locked");
        } catch (ValidationException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid password");
        }
        return ResponseEntity.status(HttpStatus.OK).body("Login successful");
    }

    @PostMapping("/unlock/{username}")
    public ResponseEntity<?> unlockUser(@PathVariable String username) {
        try {
            userRepository.unLockUser(username);
            userRepository.resetLoginAttempt(username);
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User must be exist");
        } catch (InvalidOperationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User is unlocked");
        }
        return ResponseEntity.status(HttpStatus.OK).body("User unlocked successfully");
    }
    @PostMapping("/loginv2")
    public ResponseEntity<?> loginUser(@RequestBody UserLoginDto userLoginDto){
        if (userRepository.findLogin_attemptsByUsername(userLoginDto.getUsername())>=3){
            userRepository.lockUser(userLoginDto.getUsername());
        }
        return userService.loginv2(userLoginDto.getUsername(),userLoginDto.getPassword());
    }

}
