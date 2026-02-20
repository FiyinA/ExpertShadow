package com.fiyina.expertshadow.service;

import com.fiyina.expertshadow.DTO.Request.ApplyAsExpertRequest;
import com.fiyina.expertshadow.DTO.Request.RegisterUserRequest;
import com.fiyina.expertshadow.exception.BusinessRuleException;
import com.fiyina.expertshadow.exception.ResourceNotFoundException;
import com.fiyina.expertshadow.model.User;
import com.fiyina.expertshadow.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {
    private UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register (RegisterUserRequest request){
        if (userRepository.existsByEmail(request.getEmail())){
            throw new BusinessRuleException("Email already in use: " + request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setBio(request.getBio());

        return userRepository.save(user);
    }

    public User applyAsExpert(Long userId, ApplyAsExpertRequest request) {
        User user = findById(userId);

        if (user.getVerificationStatus() != User.VerificationStatus.NOT_APPLIED) {
            throw new BusinessRuleException("User has already applied or is already verified");
        }

        user.setProfession(request.getProfession());
        user.setBio(request.getBio());
        user.setVerificationStatus(User.VerificationStatus.PENDING);

        return userRepository.save(user);
    }

    public User approveExpert(Long userId){
        User user = findById(userId);

        if (user.getVerificationStatus() != User.VerificationStatus.PENDING){
            throw new BusinessRuleException("User is not PENDING status");
        }

        user.setVerificationStatus(User.VerificationStatus.VERIFIED);
        return userRepository.save(user);
    }

    // Admin rejects an expert application
    public User rejectExpert(Long userId) {
        User user = findById(userId);

        if (user.getVerificationStatus() != User.VerificationStatus.PENDING) {
            throw new BusinessRuleException("User is not in PENDING status");
        }

        user.setVerificationStatus(User.VerificationStatus.REJECTED);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findById(Long userId){
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found with id:"+ userId));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }
}
