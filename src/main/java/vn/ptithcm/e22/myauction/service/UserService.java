package vn.ptithcm.e22.myauction.service;

import java.util.List;

import vn.ptithcm.e22.myauction.dto.UserDTO;

public interface UserService {
    void saveUser(UserDTO userDTO);

    List<UserDTO> findAllUsers();
}
