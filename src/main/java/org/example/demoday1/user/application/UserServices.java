package org.example.demoday1.user.application;

import org.example.demoday1.infrastructure.config.EmailConfig;
import org.example.demoday1.infrastructure.exception.UserBadRequestException;
import org.example.demoday1.infrastructure.exception.UserNotFoundException;
import org.example.demoday1.sharedkernel.service.Response;
import org.example.demoday1.user.application.dto.*;
import org.example.demoday1.user.domain.User;
import org.example.demoday1.user.mapper.UserMapper;
import org.example.demoday1.user.repository.JpaUserRepository;
import org.example.demoday1.infrastructure.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServices {
    private final JpaUserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final EmailConfig emailConfig;
    private final BookingProducerService bookingProducerService;
    Map<String,OtpInfo> otpStorage = new HashMap<>();
    @Autowired
    public UserServices(JpaUserRepository userRepository, JwtTokenProvider jwtTokenProvider, PasswordEncoder passwordEncoder, UserMapper userMapper, EmailConfig emailConfig, BookingProducerService bookingProducerService) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.emailConfig = emailConfig;
        this.bookingProducerService = bookingProducerService;
    }

    // Lấy tất cả user
    @Transactional(readOnly = true)
    public Response<List<UserDTO>> findAll() {
        List<UserDTO> userDTOs = userRepository.findAll()
                .stream()
                .map(userMapper::userToUserDTO)
                .collect(Collectors.toList());
        return Response.success(userDTOs);
    }

    // Đăng ký user mới
    @Transactional
    public Response<UserDTO> register(User user) {
        Optional<User> existing = userRepository.findByEmail(user.getEmail());
        if (existing.isPresent()) {
            throw new UserBadRequestException("User đã tồn tại");
        }

        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User saved = userRepository.save(user);
            UserDTO userDTO = new UserDTO(saved.getUsername(), saved.getPassword(),saved.getRole(),saved.getEmail());
            return Response.created(userDTO);
        } catch (Exception e) {
            throw e;
        }
    }

    @Transactional(readOnly=true)
    public Response<String> login(UserRequest user) {
        return userRepository.findByEmail(user.getEmail())
                .map(found -> {
                    if (!passwordEncoder.matches(user.getPassword(), found.getPassword())) {
                        return Response.<String>badRequest("Mật khẩu không đúng");
                    }

                    String otp = emailConfig.sendOtpEmail(found.getEmail());

                    otpStorage.put(found.getEmail(), new OtpInfo(otp));

                    bookingProducerService.sendAuthEventMessage(
                            new AuthEventMessage("Yêu cầu xác thực OTP", found.getUsername())
                    );

                    return Response.success("OTP đã được gửi vào email. Vui lòng kiểm tra.");
                })
                .orElse(Response.notFound("User không tồn tại"));
    }


    public Response<UserResponse> verifyOtp(String otpInput) {

        // Tìm email tương ứng với OTP
        String email = otpStorage.entrySet().stream()
                .filter(entry -> entry.getValue().getOtp().equals(otpInput))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("OTP Storage: " + otpStorage);
        System.out.println("User nhập OTP: " + otpInput);
        if (email == null) {
            return Response.notFound("OTP không tồn tại");
        }
        OtpInfo otpInfo = otpStorage.get(email);

        // Kiểm tra hết hạn
        if (otpInfo == null || otpInfo.isExpired()) {
            otpStorage.remove(email);
            return Response.notFound("OTP đã hết hạn, vui lòng yêu cầu mã mới");
        }

        // Kiểm tra OTP đúng
        if (!otpInfo.getOtp().equals(otpInput)) {
            return Response.notFound("OTP không đúng");
        }

        // Xoá OTP sau khi xác thực
        otpStorage.remove(email);

        // Lấy user từ email
        User found = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User không tồn tại"));

        // Tạo JWT token
        String token = jwtTokenProvider.createToken(found.getEmail());

        // Tạo DTO trả về
        UserResponse dto = new UserResponse(found.getId(), found.getUsername(), token, found.getRole(), found.getEmail());

        // Gửi Kafka event thông báo đăng nhập thành công
        AuthEventMessage kafkaMsg = new AuthEventMessage("Đăng nhập thành công", found.getUsername());
        bookingProducerService.sendAuthEventMessage(kafkaMsg);

        return Response.success(dto);


    }

    @Transactional
    public Response<UserResponse> tokenToUser(String token) {
        String username = jwtTokenProvider.getUsernameFromToken(token);
        System.out.println("Username : " + username);
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found for token"));
        UserResponse response = new UserResponse(
                user.getId(),
                user.getUsername(),
                token,
                user.getRole(),
                user.getEmail()
        );
        return Response.success(response);
    }

    // Cập nhật thông tin user
    @Transactional
    public Response<UserDTO> updateUser(User user) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String oldUsername = authentication.getName();

            Optional<User> existingOpt = userRepository.findByEmail(oldUsername);
            if (existingOpt.isEmpty()) {
                throw new UserNotFoundException("User không tồn tại");
            }

            User existingUser = existingOpt.get();

            // Cập nhật mật khẩu nếu có
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }

            // Cập nhật username nếu khác
            String newUsername = user.getUsername();
            if (newUsername != null && !newUsername.isEmpty() && !newUsername.equals(oldUsername)) {
                if (userRepository.existsByUsername(newUsername)) {
                    throw new UserBadRequestException("User đã tồn tại");
                }
                existingUser.setUsername(newUsername);
            }

            User updatedUser = userRepository.save(existingUser);
            jwtTokenProvider.createToken(updatedUser.getUsername());
            UserDTO dto = userMapper.userToUserDTO(updatedUser);
            return Response.success(dto); // 200 OK

        } catch (Exception e) {
            return Response.serverError(e.getMessage()); // 500 Internal Server Error
        }
    }
}
