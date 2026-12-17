package com.grocery.inventory.service;

import com.grocery.inventory.dto.UserResponse;
import com.grocery.inventory.exception.BadRequestException;
import com.grocery.inventory.exception.ResourceNotFoundException;
import com.grocery.inventory.model.Role;
import com.grocery.inventory.model.User;
import com.grocery.inventory.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return userRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public void delete(Long id, User actor) {
        if (id.equals(actor.getId())) {
            throw new BadRequestException("You cannot delete your own account");
        }
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (target.getRole() == Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new BadRequestException("Cannot delete the last admin");
        }
        userRepository.delete(target);
    }

    @Transactional
    public UserResponse updateRole(Long id, Role newRole, User actor) {
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (target.getRole() == Role.ADMIN && newRole != Role.ADMIN
                && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new BadRequestException("Cannot demote the last admin");
        }
        target.setRole(newRole);
        return UserResponse.from(userRepository.save(target));
    }
}
