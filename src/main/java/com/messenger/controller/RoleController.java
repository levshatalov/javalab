package com.messenger.controller;

import com.messenger.entity.Role;
import com.messenger.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleRepository roleRepository;

    @GetMapping
    public List<Role> getAll() { return roleRepository.findAll(); }
    @GetMapping("/{id}")
    public Role getById(@PathVariable Long id) { return roleRepository.findById(id).orElse(null); }
    @PostMapping
    public Role create(@RequestBody Role role) { return roleRepository.save(role); }
    @PutMapping("/{id}")
    public Role update(@PathVariable Long id, @RequestBody Role role) { return roleRepository.save(role); }
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { roleRepository.deleteById(id); }
}
