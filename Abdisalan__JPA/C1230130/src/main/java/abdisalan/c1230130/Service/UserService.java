package abdisalan.c1230130.Service;

import abdisalan.c1230130.Dto.UserRequest;
import abdisalan.c1230130.Dto.UserResponse;
import abdisalan.c1230130.Exception.ExistingEmailException;
import abdisalan.c1230130.Exception.UserNotFoundException;
import abdisalan.c1230130.Model.User;
import abdisalan.c1230130.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // ================= CHALLENGE 2: CREATE =================
    public UserResponse createUser(UserRequest request) {
        // Rule 3 & 4: email must not already belong to another user
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ExistingEmailException(
                    "Email '" + request.getEmail() + "' already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setAddress(request.getAddress());

        User saved = userRepository.save(user);
        return mapToResponse(saved); // Rule 5: return UserResponse, not entity
    }

    // ================= CHALLENGE 3: READ =================
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "User with id " + id + " not found"));
        return mapToResponse(user);
    }

    // ================= CHALLENGE 4: UPDATE =================
    public UserResponse updateUser(Long id, UserRequest request) {
        // Rule 3: user must exist
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "User with id " + id + " not found"));

        // Rule 4: prevent taking another user's email (exclude current id)
        if (userRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new ExistingEmailException(
                    "Email '" + request.getEmail() + "' already belongs to another user");
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setAddress(request.getAddress());

        User updated = userRepository.save(user);
        return mapToResponse(updated); // Rule 5: return updated UserResponse
    }

    // ================= CHALLENGE 5: DELETE =================
    public String deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "User with id " + id + " not found"));
        userRepository.delete(user);
        return "User deleted successfully";
    }

    // Helper: Entity -> DTO
    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAddress()
        );
    }
}
