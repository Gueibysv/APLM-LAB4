package com.example.middleware.controller;

import com.example.middleware.model.Cliente;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final Map<Long, Cliente> clientes = new HashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @GetMapping
    public Collection<Cliente> listar() {
        return clientes.values();
    }

    @PostMapping
    public Cliente adicionar(@RequestBody Cliente cliente) {
        long id = idCounter.getAndIncrement();
        cliente.setId(id);
        clientes.put(id, cliente);
        return cliente;
    }

    @GetMapping("/{id}")
    public Cliente obter(@PathVariable Long id) {
        Cliente cliente = clientes.get(id);
        if (cliente == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado");
        }
        return cliente;
    }
}
