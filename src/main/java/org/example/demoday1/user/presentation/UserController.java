package org.example.demoday1.user.presentation;

import jakarta.validation.Valid;
import org.example.demoday1.sharedkernel.service.Response;
import org.example.demoday1.user.application.BookingProducerService;
import org.example.demoday1.user.application.UserServices;
import org.example.demoday1.user.application.dto.*;
import org.example.demoday1.user.domain.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class UserController {

    private final UserServices userServices;

    public UserController(UserServices userServices) {
        this.userServices = userServices;
    }

    @GetMapping
    public ResponseEntity<Response<List<UserDTO>>> findAll() {
        Response<List<UserDTO>> response = userServices.findAll();
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Response<String>> login(@Valid @RequestBody UserRequest user) {
        Response<String> result = userServices.login(user);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<Response<UserResponse>> verifyOtp(
            @RequestBody OtpRequest otp) {

        String otpInput = otp.otp();
        Response<UserResponse> result = userServices.verifyOtp(otpInput);
        return ResponseEntity.ok(result);
    }
    @PostMapping("/sign-in-with-token")
    public ResponseEntity<Response<UserResponse>> signInWithToken(@RequestParam
            String accessToken
    ){
        Response<UserResponse> response = userServices.tokenToUser(accessToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<Response<UserDTO>> register(@Valid @RequestBody User user) {
        Response<UserDTO> result = userServices.register(user);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/update")
    public ResponseEntity<Response<UserDTO>> updateUser(@RequestBody User user) {
        Response<UserDTO> result = userServices.updateUser(user);
        return ResponseEntity.ok(result);
    }
}
