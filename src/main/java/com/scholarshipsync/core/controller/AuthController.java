package com.scholarshipsync.core.controller;
import com.scholarshipsync.core.facade.AuthFacade;
import com.scholarshipsync.core.model.domain.User;
import com.scholarshipsync.core.model.dto.Result;
import com.scholarshipsync.core.model.enums.Role;
/** Handles authentication and the current user session for the Swing views. */
public final class AuthController {
    private final AuthFacade facade;
    public AuthController(AuthFacade facade){this.facade=facade;}
    public User login(Role role,String id,String password){return facade.login(role,id,password);}
    public Result createAccount(User user,String password){return facade.createAccount(user,password);}
    public User getCurrentUser(){return facade.getCurrentUser();}
    public void logout(){facade.logout();}
}
