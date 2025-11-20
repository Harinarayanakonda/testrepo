package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.User;
import net.enjoy.springboot.registrationlogin.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ViewProfileService {

    @Autowired
    private UserRepository userRepository;

    @Value("${app.upload.dir:${user.home}}")
    private String uploadDir;

    public User getUserProfile(String email) {
        return userRepository.findByEmail(email);
    }

    public String uploadProfilePicture(User user, MultipartFile file) throws IOException {
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(uploadDir);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());
        
        String imageUrl = "/uploads/" + fileName;
        
        // Remove old profile picture if exists
        if (user.getProfilePicUrl() != null) {
            try {
                Path oldFilePath = Paths.get(uploadDir, 
                    user.getProfilePicUrl().substring("/uploads/".length()));
                Files.deleteIfExists(oldFilePath);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        user.setProfilePicUrl(imageUrl);
        userRepository.save(user);
        
        return imageUrl;
    }

    public void removeProfilePicture(User user) {
        if (user.getProfilePicUrl() != null) {
            try {
                Path filePath = Paths.get(uploadDir, 
                    user.getProfilePicUrl().substring("/uploads/".length()));
                Files.deleteIfExists(filePath);
                user.setProfilePicUrl(null);
                userRepository.save(user);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}