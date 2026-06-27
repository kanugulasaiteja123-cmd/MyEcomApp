package com.ecommerce.User.services;

import com.ecommerce.User.dto.AddressDTO;
import com.ecommerce.User.dto.UserRequest;
import com.ecommerce.User.dto.UserResponse;
import com.ecommerce.User.models.Address;
import com.ecommerce.User.models.User;
import com.ecommerce.User.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class responsible for handling all business logic
 * related to User operations.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    // Repository used to perform CRUD operations on User entity
    private final UserRepository userRepository;

    /**
     * Fetch all users from the database and convert them
     * into response DTOs.
     *
     * @return List of UserResponse objects
     */
    public List<UserResponse> fetchAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create and save a new user.
     *
     * Converts the incoming request DTO into a User entity
     * and persists it to the database.
     *
     * @param userRequest Request object containing user details.
     */
    public void addUser(UserRequest userRequest) {

        User user = new User();

        // Populate entity using request data
        updateUserFromRequest(user, userRequest);

        // Save user (Address is also saved because of CascadeType.ALL)
        userRepository.save(user);
    }

    /**
     * Fetch a user by id.
     *
     * @param id User id
     * @return Optional containing UserResponse if user exists.
     */
    public Optional<UserResponse> fetchUser(String id) {
        return userRepository.findById(String.valueOf(Long.valueOf(id)))
                .map(this::mapToUserResponse);
    }

    /**
     * Update an existing user.
     *
     * Existing entity is fetched first so that Hibernate
     * performs an UPDATE instead of INSERT.
     *
     * @param id User id
     * @param updatedUserRequest Updated user information
     * @return true if updated successfully, false otherwise.
     */
    public boolean updateUser(String id, UserRequest updatedUserRequest) {

        return userRepository.findById(String.valueOf(Long.valueOf(id)))
                .map(existingUser -> {

                    // Update existing entity fields
                    updateUserFromRequest(existingUser, updatedUserRequest);

                    // Save updated entity
                    userRepository.save(existingUser);

                    return true;

                }).orElse(false);
    }

    /**
     * Copies request data into User entity.
     *
     * If an Address already exists, update its fields.
     * Otherwise create a new Address object.
     *
     * @param user User entity
     * @param userRequest Request DTO
     */
    private void updateUserFromRequest(User user, UserRequest userRequest) {

        // Update basic user information
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());

        // Update Address only if present in request
        if (userRequest.getAddress() != null) {

            // Reuse existing Address entity if available
            Address address = user.getAddress();

            // Create new Address only for new users
            if (address == null) {
                address = new Address();
            }

            address.setStreet(userRequest.getAddress().getStreet());
            address.setCity(userRequest.getAddress().getCity());
            address.setState(userRequest.getAddress().getState());
            address.setCountry(userRequest.getAddress().getCountry());
            address.setZipcode(userRequest.getAddress().getZipcode());

            // Associate address with user
            user.setAddress(address);
        }
    }

    /**
     * Converts User entity into UserResponse DTO.
     *
     * This prevents exposing entity objects directly
     * to the API consumers.
     *
     * @param user User entity
     * @return UserResponse DTO
     */
    private UserResponse mapToUserResponse(User user) {

        UserResponse response = new UserResponse();

        response.setId(String.valueOf(user.getId()));
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole());

        // Map Address entity to AddressDTO
        if (user.getAddress() != null) {

            AddressDTO addressDTO = new AddressDTO();

            addressDTO.setStreet(user.getAddress().getStreet());
            addressDTO.setCity(user.getAddress().getCity());
            addressDTO.setState(user.getAddress().getState());
            addressDTO.setCountry(user.getAddress().getCountry());
            addressDTO.setZipcode(user.getAddress().getZipcode());

            response.setAddress(addressDTO);
        }

        return response;
    }
}

