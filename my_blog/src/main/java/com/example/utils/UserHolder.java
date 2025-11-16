package com.example.utils;

import com.example.model.dto.UserDTO;

public class UserHolder {
    private static ThreadLocal<UserDTO> tl = new ThreadLocal<UserDTO>();

    public static UserDTO getUser() {return tl.get();}

    public static void setUser(UserDTO user) {tl.set(user);}

    public static void removeUser() {tl.remove();}
}
