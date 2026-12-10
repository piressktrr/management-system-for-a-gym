package org.pires.springstudy.user.controller.user;


import org.pires.springstudy.user.dto.usuario.UsuarioRequest;
import org.pires.springstudy.user.dto.usuario.UsuarioResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.pires.springstudy.user.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/usuarios")
public class UsuarioController { // logica de crud

    private final UsuarioService usuarioService;
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }


    @PostMapping
    public ResponseEntity<UsuarioResponse> saveUser(@Valid @RequestBody UsuarioRequest usuarioRequest) {

        return new ResponseEntity<>(usuarioService.saveUser(usuarioRequest), HttpStatus.CREATED);
    }


    @GetMapping(params = "email")
    public ResponseEntity<List<UsuarioResponse>> searchUserByEmail(@RequestParam("email") @Valid @Email String identificadorLogin){

        return ResponseEntity.ok(usuarioService.findUsersByEmail(identificadorLogin));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id){
        usuarioService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}
