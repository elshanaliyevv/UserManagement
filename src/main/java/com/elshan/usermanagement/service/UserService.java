package com.elshan.usermanagement.service;

import com.elshan.usermanagement.Responsee;
import com.elshan.usermanagement.dto.UserCreateDto;
import com.elshan.usermanagement.dto.UserLoginDto;
import com.elshan.usermanagement.entity.User;
import com.elshan.usermanagement.exception.*;
import com.vusal.usermanagement.exception.*;
import com.elshan.usermanagement.repository.UserRepository;
import jakarta.validation.ValidationException;
import lombok.AllArgsConstructor;
import lombok.Data;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Data
@AllArgsConstructor
@Service
public class UserService {
   private final UserRepository userRepository;
    private final Responsee responsee;

    public void createUser(UserCreateDto userCreateDto) {
        if (userRepository.existsByUsername(userCreateDto.getUsername())) {
            throw new UserNameAlreadyTakenException("Username is already taken");
        }
        if (userRepository.existsByEmail(userCreateDto.getEmail())) {
            throw new EmailAlreadyUsedException("Email is already used");
        }
        if (userCreateDto.getUsername().length()<3||userCreateDto.getUsername().length()>20){
            throw new ValidationException("Username length should be between 3 and 20 characters");
        }
        if (userCreateDto.getPassword().length()<6){
            throw new ValidationException("Password must be at least 6 characters");
        }

        User user=new User();
        user.setUsername(userCreateDto.getUsername());
        user.setEmail(userCreateDto.getEmail());
        user.setPassword(userCreateDto.getPassword());
        userRepository.save(user);
    }

    public void login(UserLoginDto userLoginDto) {
        User user=userRepository.findByUsername(userLoginDto.getUsername()).orElseThrow(()->new UserNotFoundException("User must be exist"));
        if (user.getLocked()){
            throw new UserLockedException("User is locked");
        }
        if (!user.getPassword().equals(userLoginDto.getPassword())){
            user.setLoginAttempts(user.getLoginAttempts()+1);
            if (user.getLoginAttempts()>=3){
                user.setLocked(true);
            }
            throw new ValidationException("Wrong password");
        }
        user.setLoginAttempts(0);
        userRepository.save(user);
    }

    public void unlockUser(Long id){
        User user=userRepository.findById(id).orElseThrow(()->new UserNotFoundException("User must be exist"));
        if (!user.getLocked()){
            throw new InvalidOperationException("User is already unlocked");
        }
        user.setLocked(false);
        user.setLoginAttempts(0);
    }
    public ResponseEntity<?> loginv2(String username, String password){
        Optional<User> user = userRepository.getByUsername(username);
        if (user.isPresent() && userRepository.findLogin_attemptsByUsername(username)<3){
            if (Objects.equals(user.get().getPassword(), password)){
                return ResponseEntity.ok().body(responsee.sucseedMessage());
            }else {
                try {
                    throw new InvalidPaswwordException(responsee.passwordMessage());
                }catch (InvalidPaswwordException e){
                    userRepository.increaseLoginAttempt(username);
                    return ResponseEntity.badRequest().body(responsee.passwordMessage());
                }
            }
        }else {
            try {
                throw new UserNotFoundException(responsee.passwordMessage());
            }catch (UserNotFoundException e){
                userRepository.increaseLoginAttempt(username);
                return ResponseEntity.badRequest().body(responsee.userNotFound());
            }
        }
    }
    public boolean unlockAcc(String username){
        userRepository.unLockUser(username);
        userRepository.resetLoginAttempt(username);
        return true;
    }
}
