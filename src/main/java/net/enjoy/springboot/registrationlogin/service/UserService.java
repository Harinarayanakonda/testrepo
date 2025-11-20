package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.dto.UserDto;
import net.enjoy.springboot.registrationlogin.entity.Admin;
import net.enjoy.springboot.registrationlogin.entity.User;
import java.util.List;

public interface UserService {
    void saveUser(UserDto userDto);
    User findUserByEmail(String email);
    User findUserByMobileNo(String mobileNo);
    List<UserDto> findAllUsers();
	Admin findAdminByEmailAndPassword(String email, String password);
}

